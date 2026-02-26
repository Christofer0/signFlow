package com.brillian.signflow.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.brillian.signflow.dto.request.update.UpdateLecturerProfileRequest;
import com.brillian.signflow.dto.response.LecturerResponse;
import com.brillian.signflow.dto.response.UploadSignatureReponse;
import com.brillian.signflow.dto.response.view.LecturerDashboardResponse;
import com.brillian.signflow.exception.BadRequestException;
import com.brillian.signflow.exception.FileStorageException;
import com.brillian.signflow.exception.ResourceNotFoundException;
import com.brillian.signflow.mapper.LecturerMapper;
import com.brillian.signflow.mapper.view.LecturerDashboardMapper;
import com.brillian.signflow.model.entities.Lecturer;
import com.brillian.signflow.repo.LecturerRepository;
import com.brillian.signflow.repo.view.LecturerDashboardRepository;
import com.brillian.signflow.security.UserPrincipal;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@SuppressWarnings("null")
@Slf4j
@Service
@RequiredArgsConstructor
public class LecturerService {
    
    private final LecturerRepository lecturerRepository;
    private final LecturerDashboardRepository lecturerDashboardRepository;
    private final LecturerMapper lecturerMapper;
    private final LecturerDashboardMapper lecturerDashboardMapper;

        @Value("${file.upload.dir}")
        private String uploadDir;

    @Transactional(readOnly = true)
    public LecturerResponse getLecturerById(UUID lecturerId){
        Lecturer lecturer = lecturerRepository.findByIdWithDetails(lecturerId)
            .orElseThrow(() -> new ResourceNotFoundException("Leturer","id",lecturerId));

        return lecturerMapper.toResponse(lecturer);
    }

    @Transactional(readOnly = true)
    public LecturerResponse getLecturerByNomorInduk(String nomorInduk){
        Lecturer lecturer = lecturerRepository.findByUserNomorInduk(nomorInduk)
            .orElseThrow(() -> new ResourceNotFoundException("lecturer","nomorInduk",nomorInduk));

        return lecturerMapper.toResponse(lecturer);
    }

    @Transactional(readOnly = true)
    public LecturerResponse getLecturerByUserId(UUID userId){
        Lecturer lecturer = lecturerRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("lecturer", "userId", userId));

        return lecturerMapper.toResponse(lecturer);
    }

    @Transactional(readOnly = true)
    public Page<LecturerResponse> getAllLecturers(Pageable pageable){
        return lecturerRepository.findAll(pageable)
            .map(lecturerMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<LecturerResponse> getActiveLecturers(Pageable pageable){
        return lecturerRepository.findAllActive(pageable)
        .map(lecturerMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<LecturerResponse>searchLecturers(String keyword, Pageable pageable){
        return lecturerRepository.searchLecturers(keyword, pageable)
            .map(lecturerMapper::toResponse);
    }

    @Transactional
    public LecturerResponse updateProfile(UUID lecturerId, UpdateLecturerProfileRequest request){
        log.info("Updating profile for lecturer {}", lecturerId);

        Lecturer lecturer = lecturerRepository.findById(lecturerId)
        .orElseThrow(() -> new ResourceNotFoundException("Lecturer","Id", lecturerId));

        if(request.getPhone() != null){
            lecturer.setPhone(request.getPhone());
        }

        Lecturer updateStatus = lecturerRepository.save(lecturer);

        log.info("Profile update for lecturer {} succefully", lecturerId);

        return lecturerMapper.toResponse(updateStatus);
    }

    @Transactional
    public UploadSignatureReponse uploadSignature(UserPrincipal currentUser, MultipartFile file ) {
        log.info("Upload signature lecturer {}", currentUser.getId());

        if (file.isEmpty())
            throw new BadRequestException("File kosong");

        if (!file.getContentType().startsWith("image/"))
            throw new BadRequestException("File harus gambar");

        if (file.getSize() > 2 * 1024 * 1024)
            throw new BadRequestException("Max size 2MB");

        // Cek extension (case-insensitive)
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || 
            !originalFilename.toLowerCase().endsWith(".png")) {
            throw new BadRequestException("File harus format .png");
        }

        Lecturer lecturer = lecturerRepository.findByUserId(currentUser.getId())
            .orElseThrow(() -> new ResourceNotFoundException("dosen tidak ditemukan"));

        String fileName = currentUser.getId() + ".png";

        Path path = Paths.get(uploadDir + "/signatures/" + fileName);

        try {
            Files.createDirectories(path.getParent());
            Files.write(path, file.getBytes());
        } catch (IOException e) {
            log.error("Gagal menyimpan file signature", e);
            throw new FileStorageException("Gagal menyimpan file signature");
        }

        lecturer.setSignatureImagePath(path.toString());
        lecturer.setSignatureUpdatedAt(LocalDateTime.now());
        
        // 🔹 RETURN DTO RESPONSE
        return UploadSignatureReponse.builder()
                .signatureImageUrl("/uploads/signatures/" + fileName)
                .updatedAt(lecturer.getSignatureUpdatedAt())
                .build();
    }

    @Transactional
    public UploadSignatureReponse getSignature(UserPrincipal currentUser) {
        log.info("get signature lecturer {}", currentUser.getId());

        Lecturer lecturer = lecturerRepository.findByUserId(currentUser.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Anda bukan dosen"));

        String signaturePath = lecturer.getSignatureImagePath();

        if(signaturePath == null){
            throw new ResourceNotFoundException("Anda belum upload TTD");
        }

        String fileName = Paths.get(signaturePath).getFileName().toString();
        String publicUrl = "/uploads/signatures/"+fileName;

        return UploadSignatureReponse.builder()
            .signatureImageUrl(publicUrl)
            .updatedAt(lecturer.getSignatureUpdatedAt())
            .build();

    }

    @Transactional 
    public UploadSignatureReponse updateSignature(MultipartFile file,UserPrincipal currentUser) {
        log.info("get signature lecturer {}", currentUser.getId());

        if (file.isEmpty())
            throw new BadRequestException("File kosong");

        if (!file.getContentType().startsWith("image/"))
            throw new BadRequestException("File harus gambar");

        if (file.getSize() > 2 * 1024 * 1024)
            throw new BadRequestException("Max size 2MB");

        // Cek extension (case-insensitive)
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || 
            !originalFilename.toLowerCase().endsWith(".png")) {
            throw new BadRequestException("File harus format .png");
        }

        Lecturer lecturer = lecturerRepository.findByUserId(currentUser.getId())
            .orElseThrow(() -> new ResourceNotFoundException("dosen tidak ditemukan"));

        // 3️⃣ Hapus file lama
        String oldPath = lecturer.getSignatureImagePath();
        if (oldPath != null) {
            try {
                Files.deleteIfExists(Paths.get(oldPath));
            } catch (IOException e) {
                log.warn("Gagal hapus file lama {}", oldPath);
            }
        }

        // 4️⃣ Simpan file baru
        try {

            String fileName = currentUser.getId() + ".png";

            Path uploadPath = Paths.get(uploadDir, "signatures");
            Files.createDirectories(uploadPath);

            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // 5️⃣ Update DB
            lecturer.setSignatureImagePath(filePath.toString());
            lecturer.setSignatureUpdatedAt(LocalDateTime.now());

            // 6️⃣ Return DTO
            return UploadSignatureReponse.builder()
                    .signatureImageUrl("/uploads/signatures/" + fileName)
                    .updatedAt(lecturer.getSignatureUpdatedAt())
                    .build();

        } catch (IOException e) {
            log.error("Gagal update signature", e);
            throw new FileStorageException("Gagal menyimpan file");
        }
        
    }

    @Transactional(readOnly = true)
        public LecturerDashboardResponse getMyDashboard(UserPrincipal currentUser){
            Lecturer lecturer = lecturerRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Lecturer not found"));
            UUID lecturerId = lecturer.getId();
            
            return lecturerDashboardRepository.findById(lecturerId)
            .map(lecturerDashboardMapper::toResponse)
            .orElseThrow(() -> new RuntimeException("Data not found"));
        }
    
    @Transactional(readOnly = true)
        public LecturerDashboardResponse getDashboardById(UUID lecturerId){
            Lecturer lecturer = lecturerRepository.findById(lecturerId)
                .orElseThrow(() -> new ResourceNotFoundException("Lecturer not found"));
            
            return lecturerDashboardRepository.findById(lecturerId)
            .map(lecturerDashboardMapper::toResponse)
            .orElseThrow(() -> new RuntimeException("Data not found"));
        }


    
       

}

// POST /api/auth/register/lecturer        → buat akun
// POST /api/lecturers/me/signature        → upload TTD
// PUT  /api/lecturers/me/signature        → update TTD
// GET  /api/lecturers/me/signature        → lihat TTD
// DELETE /api/lecturers/me/signature      → hapus TTD (opsional)
