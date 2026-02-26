package com.brillian.signflow.service.signature;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

// import com.brillian.signflow.model.entities.Document;
import com.brillian.signflow.model.entities.Lecturer;
import com.brillian.signflow.model.entities.Request;
import com.brillian.signflow.model.entities.SignedDocument;
import com.brillian.signflow.model.entities.Signature; // ✅ PAKAI ENTITY INI
import com.brillian.signflow.repo.SignedDocumentRepository;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.LineSeparator;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.VerticalAlignment;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
@Service
@Slf4j
@RequiredArgsConstructor
public class PdfSignatureService {

    private final QRCodeService qrCodeService;
    private final SignatureHashService signatureHashService;
    private final SignedDocumentRepository signedDocumentRepository;

    @Value("${file.base.url}")
    private String baseUrl;

    @Value("${file.upload.dir}")
    private String uploadDir;

    /**
     * Generate PDF dengan tanda tangan semua dosen yang menyetujui.
     * Dipanggil saat final approval.
     */
    public SignedDocument generateSignedDocument(Request request,
                                                  List<Signature> signatures) throws Exception {
        // 1. Generate verification token
        String verificationToken = signatureHashService.generateVerificationToken(
                request.getId(), request.getCompletedAt());

        String verificationUrl = baseUrl + "/api/v1/documents/verify/" + verificationToken;

        // 2. Generate QR code
        byte[] qrBytes = qrCodeService.generateQRCode(verificationUrl, 150, 150);

        // 3. Build PDF
        byte[] pdfBytes = buildPdf(request, signatures, qrBytes, verificationToken);

        // 4. Simpan file
        String relativePath = saveFile(pdfBytes, request.getId());

        // 5. Hash dokumen
        String documentHash = signatureHashService.hashFile(pdfBytes);

        // 6. Simpan ke DB
        SignedDocument signedDocument = SignedDocument.builder()
                .request(request)
                .filePath(relativePath)
                .verificationToken(verificationToken)
                .documentHash(documentHash)
                .generatedAt(LocalDateTime.now())
                .build();

        return signedDocumentRepository.save(signedDocument);
    }

    private byte[] buildPdf(Request request, List<Signature> signatures,
                             byte[] qrBytes, String verificationToken) throws Exception {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document doc = new Document(pdf, PageSize.A4);
        doc.setMargins(60, 60, 60, 60);

        PdfFont fontBold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
        PdfFont fontRegular = PdfFontFactory.createFont(StandardFonts.HELVETICA);

        // ── HEADER ──
        doc.add(new Paragraph("SURAT KETERANGAN PERSETUJUAN")
                .setFont(fontBold)
                .setFontSize(16)
                .setTextAlignment(TextAlignment.CENTER));

        doc.add(new Paragraph(request.getRequestType().getName().toUpperCase())
                .setFont(fontBold)
                .setFontSize(13)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20));

        // ── INFO DOKUMEN ──
        Table infoTable = new Table(new float[]{2, 0.1f, 4}).useAllAvailableWidth();
        addInfoRow(infoTable, "No. Dokumen", request.getId().toString().toUpperCase(), fontRegular, fontBold);
        addInfoRow(infoTable, "Nama Mahasiswa", request.getStudent().getName(), fontRegular, fontBold);
        addInfoRow(infoTable, "NIM", request.getStudent().getUser().getNomorInduk(), fontRegular, fontBold);
        addInfoRow(infoTable, "Program Studi", request.getStudent().getStudyProgram().getName(), fontRegular, fontBold);
        addInfoRow(infoTable, "Jenis Permohonan", request.getRequestType().getName(), fontRegular, fontBold);
        addInfoRow(infoTable, "Tanggal Disetujui",
                request.getCompletedAt().format(DateTimeFormatter.ofPattern("dd MMMM yyyy, HH:mm")),
                fontRegular, fontBold);
        doc.add(infoTable.setMarginBottom(25));

        // ── KETERANGAN ──
        doc.add(new Paragraph(
                "Dengan ini dinyatakan bahwa permohonan di atas telah disetujui oleh pejabat yang berwenang "
                + "secara bertahap sesuai alur persetujuan yang berlaku.")
                .setFont(fontRegular)
                .setFontSize(10)
                .setTextAlignment(TextAlignment.JUSTIFIED)
                .setMarginBottom(25));

        // ── TANDA TANGAN DOSEN ──
        doc.add(new Paragraph("Disetujui Oleh:")
                .setFont(fontBold)
                .setFontSize(11)
                .setMarginBottom(10));

        // Sort by level descending (level tertinggi = pertama approve)
        signatures.sort(Comparator.comparingInt(Signature::getLevel).reversed());

        // Render signature images dalam table (max 3 per baris)
        addSignatureSection(doc, signatures, fontBold, fontRegular);

        // ── VERIFICATION SECTION ──
        addVerificationSection(doc, qrBytes, verificationToken, fontRegular, fontBold);

        doc.close();
        return baos.toByteArray();
    }

    private void addSignatureSection(Document doc, List<Signature> signatures,
                                      PdfFont fontBold, PdfFont fontRegular) throws Exception {
        int cols = Math.min(signatures.size(), 3);
        float[] colWidths = new float[cols];
        Arrays.fill(colWidths, 1f);
        Table sigTable = new Table(colWidths).useAllAvailableWidth();

        for (Signature sig : signatures) {
            Cell cell = new Cell().setBorder(Border.NO_BORDER)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setPadding(10);

            Lecturer lecturer = sig.getLecturer();

            // Nama level
            cell.add(new Paragraph(getLevelLabel(sig.getLevel()))
                    .setFont(fontRegular).setFontSize(9).setMarginBottom(5));

            // Gambar tanda tangan (jika ada)
            if (lecturer.getSignatureImagePath() != null && !lecturer.getSignatureImagePath().isBlank()) {
                try {
                    String absolutePath = uploadDir + "/" + lecturer.getSignatureImagePath();
                    // handle jika path sudah absolute
                    if (lecturer.getSignatureImagePath().startsWith("/")
                            || lecturer.getSignatureImagePath().startsWith("uploads/")) {
                        absolutePath = lecturer.getSignatureImagePath().startsWith("uploads/")
                                ? uploadDir.replace("uploads", "") + lecturer.getSignatureImagePath()
                                : lecturer.getSignatureImagePath();
                    }
                    ImageData imgData = ImageDataFactory.create(absolutePath);
                    Image sigImg = new Image(imgData)
                            .setWidth(120).setHeight(60)
                            .setHorizontalAlignment(HorizontalAlignment.CENTER);
                    cell.add(sigImg);
                } catch (Exception e) {
                    log.warn("Signature image not found for lecturer: {}", lecturer.getId());
                    // Kotak kosong sebagai placeholder
                    cell.add(new Paragraph("\n\n").setHeight(60));
                }
            } else {
                cell.add(new Paragraph("\n\n").setHeight(60));
            }

            // Nama & NIP
            cell.add(new Paragraph(lecturer.getUser().getLecturer().getName())
                    .setFont(fontBold).setFontSize(10).setMarginTop(5));
            cell.add(new Paragraph("NIP: " + lecturer.getUser().getNomorInduk())
                    .setFont(fontRegular).setFontSize(9));

            // Waktu tanda tangan
            if (sig.getSignedAt() != null) {
                cell.add(new Paragraph(sig.getSignedAt()
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                        .setFont(fontRegular).setFontSize(8).setFontColor(ColorConstants.GRAY));
            }

            sigTable.addCell(cell);
        }

        // Isi sisa cell jika kurang dari cols
        int remainder = cols - (signatures.size() % cols);
        if (remainder < cols) {
            for (int i = 0; i < remainder; i++) {
                sigTable.addCell(new Cell().setBorder(Border.NO_BORDER));
            }
        }

        doc.add(sigTable.setMarginBottom(30));
    }

    private void addVerificationSection(Document doc, byte[] qrBytes,
                                         String verificationToken,
                                         PdfFont fontRegular, PdfFont fontBold) throws Exception {
        // Garis pemisah
        doc.add(new LineSeparator(new SolidLine()).setMarginBottom(15));

        Table verifTable = new Table(new float[]{1, 3}).useAllAvailableWidth();
        verifTable.setBorder(Border.NO_BORDER);

        // QR Code
        ImageData qrImageData = ImageDataFactory.create(qrBytes);
        Image qrImage = new Image(qrImageData).setWidth(100).setHeight(100);
        Cell qrCell = new Cell().setBorder(Border.NO_BORDER)
                .setVerticalAlignment(VerticalAlignment.MIDDLE)
                .add(qrImage);

        // Teks verifikasi
        Cell textCell = new Cell().setBorder(Border.NO_BORDER)
                .setVerticalAlignment(VerticalAlignment.MIDDLE)
                .setPaddingLeft(15);
        textCell.add(new Paragraph("VERIFIKASI DOKUMEN")
                .setFont(fontBold).setFontSize(10));
        textCell.add(new Paragraph(
                "Scan QR Code atau kunjungi link berikut untuk memverifikasi keaslian dokumen ini:")
                .setFont(fontRegular).setFontSize(9).setMarginBottom(5));
        textCell.add(new Paragraph(baseUrl + "api/v1/documents/verify/" + verificationToken)
                .setFont(fontRegular).setFontSize(8)
                .setFontColor(new DeviceRgb(0, 102, 204)));
        textCell.add(new Paragraph("Token: " + verificationToken.substring(0, 16) + "...")
                .setFont(fontRegular).setFontSize(8)
                .setFontColor(ColorConstants.GRAY));
        textCell.add(new Paragraph(
                "⚠ Dokumen ini diterbitkan secara digital dan sah tanpa tanda tangan basah.")
                .setFont(fontRegular).setFontSize(8)
                .setFontColor(ColorConstants.GRAY).setMarginTop(5));

        verifTable.addCell(qrCell);
        verifTable.addCell(textCell);
        doc.add(verifTable);
    }

    private void addInfoRow(Table table, String label, String value,
                             PdfFont fontRegular, PdfFont fontBold) {
        table.addCell(new Cell().setBorder(Border.NO_BORDER)
                .add(new Paragraph(label).setFont(fontRegular).setFontSize(10)));
        table.addCell(new Cell().setBorder(Border.NO_BORDER)
                .add(new Paragraph(":").setFont(fontRegular).setFontSize(10)));
        table.addCell(new Cell().setBorder(Border.NO_BORDER)
                .add(new Paragraph(value).setFont(fontBold).setFontSize(10)));
    }

    private String getLevelLabel(Integer level) {
        return switch (level) {
            case 1 -> "Pembimbing Akademik";
            case 2 -> "Ketua Program Studi";
            case 3 -> "Dekan";
            default -> "Pejabat Level " + level;
        };
    }

    private String saveFile(byte[] pdfBytes, UUID requestId) throws IOException {
        String dir = uploadDir + "/signed-documents";
        Files.createDirectories(Paths.get(dir));
        String filename = requestId.toString() + ".pdf";
        Path path = Paths.get(dir, filename);
        Files.write(path, pdfBytes);
        return "uploads/signed-documents/" + filename;
    }
}
