package com.brillian.signflow.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.brillian.signflow.dto.response.NotificationResponse;
import com.brillian.signflow.exception.ResourceNotFoundException;
import com.brillian.signflow.mapper.NotificationMapper;
import com.brillian.signflow.model.entities.Lecturer;
import com.brillian.signflow.model.entities.Notification;
import com.brillian.signflow.model.entities.Request;
import com.brillian.signflow.model.entities.Student;
import com.brillian.signflow.model.entities.User;
import com.brillian.signflow.model.enums.LogAction;
import com.brillian.signflow.model.enums.NotificationType;
import com.brillian.signflow.repo.NotificationRepository;
import com.brillian.signflow.repo.UserRepository;
import com.brillian.signflow.security.UserPrincipal;
import com.brillian.signflow.websocket.NotificationWebSocketHandler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {
    
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
     private final NotificationWebSocketHandler webSocketHandler;

    public NotificationResponse createNotificationForLecturer(
        Request request, 
        Lecturer lecturer,
        LogAction action
    ) {
        String title;
        String message;
        NotificationType type;

        switch (action) {
            case SUBMITTED:
                title = "New Request Submitted";
                message = "Request #" + request.getRequestNumber() +
                        " from " + request.getStudent().getName() +
                        " needs your approval";
                type = NotificationType.ACTION;
                break;

            case REJECTED:
                title = "Request Rejected";
                message = "Request #" + request.getRequestNumber() +
                        " has been rejected";
                type = NotificationType.DANGER;
                break;

            default:
                title = "Request Update";
                message = "There is an update on request #" + request.getRequestNumber();
                type = NotificationType.INFO;
        }

        Notification notif = Notification.builder()
            .user(lecturer.getUser())
            .request(request)
            .title(title)
            .message(message)
            .type(type)
            .isRead(false)
            .build();

        Notification response = notificationRepository.save(notif);
        return notificationMapper.toResponse(response);
        // return mapToResponseNotif(notificationRepository.save(notif));
    }

    public NotificationResponse createNotificationForStudent(
        Request request, 
        Student student,
        LogAction action,
        String reason
    ) {
        String title;
        String message;
        NotificationType type;

        switch (action) {
            case APPROVED:
                title = "Request Approved";
                message = "Your request #" + request.getRequestNumber() +
                        " has been approved successfully";
                type = NotificationType.INFO;
                break;

            case REJECTED:
                title = "Request Rejected";
                message = "Your request #" + request.getRequestNumber() +
                        " was rejected. Reason: " + reason;
                type = NotificationType.DANGER;
                break;

            default:
                title = "Request Update";
                message = "There is an update on your request #" + request.getRequestNumber();
                type = NotificationType.INFO;
        }

        Notification notif = Notification.builder()
            .user(student.getUser())
            .request(request)
            .title(title)
            .message(message)
            .type(type)
            .isRead(false)
            .build();
        
        Notification response = notificationRepository.save(notif);
        return notificationMapper.toResponse(response);
        // return mapToResponseNotif(notificationRepository.save(notif));
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getMyRequest(UserPrincipal currentUser, Pageable pageable){
        log.info("lets get my documents!!");

        UUID userId = currentUser.getId(); 
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User tidak ditemukan");
        }
        
        Page<Notification> notifications = notificationRepository.findByUserId(userId, pageable);
        if (notifications.isEmpty()) {
            log.info("User {} belum memiliki notifikasi", userId);
        }
            
        return notificationMapper.toPageResponse(notifications);    
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getUnreadNotification(UserPrincipal currentUser, Pageable pageable){
        log.info("lets get my documents!!");

        UUID userId = currentUser.getId(); 
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User tidak ditemukan");
        }
        
        Page<Notification> notifications = notificationRepository.findUnreadByUserId(userId, pageable);
        if (notifications.isEmpty()) {
            log.info("User {} belum memiliki notifikasi", userId);
        }
            
        return notificationMapper.toPageResponse(notifications);    
    }
    
    @Transactional(readOnly = true)
    public Long getCountUnread(UserPrincipal currentUser){
        log.info("lets get my documents!!");

        UUID userId = currentUser.getId(); 
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User tidak ditemukan");
        }
        
        return notificationRepository.countUnreadByUserId(userId);
        
    }

    @Transactional 
    public NotificationResponse markAsSingleRead(UUID notificationId, UserPrincipal currentUser) {
        
        UUID userId = currentUser.getId();

        if(!userRepository.existsById(userId)){
            throw new ResourceNotFoundException("User tidak ditemukan");
        }

        
        // Ini mencegah user A menandai "read" notifikasi milik user B
        if (!notificationRepository.existsById(notificationId)) {
            throw new ResourceNotFoundException("Notifikasi tidak ditemukan");
        }

        // 2. Jalankan query UPDATE (void)
        notificationRepository.markAsRead(notificationId);

        // 3. Ambil data yang sudah terupdate untuk dikembalikan ke frontend
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Gagal mengambil data setelah update"));

        return notificationMapper.toResponse(notification);
    }
    
    @Transactional
    public void markAllRead(UserPrincipal currentUser) {
        
        UUID userId = currentUser.getId();

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User tidak ditemukan");
        }

        notificationRepository.markAllAsReadByUserId(userId);
        
    }

    @Transactional
    public void deleteNotification(UUID notificationId, UserPrincipal currentUser) {
        UUID userId = currentUser.getId();

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User tidak ditemukan");
        }

        // Cara 1: Langsung delete dengan query (paling efisien)
        int deletedCount = notificationRepository.deleteByIdAndUserId(notificationId, userId);

        if (deletedCount == 0) {
            // Bisa karena: id tidak ada, atau bukan milik user ini
            throw new ResourceNotFoundException(
                "Notifikasi tidak ditemukan atau Anda tidak memiliki hak akses"
            );
        }

        log.info("Notifikasi dihapus: id={}, user={}", notificationId, userId);
    }

     // ========================================
    // CREATE NOTIFICATION (Used by other services)
    // ========================================

    /**
     * Create notification and send via WebSocket
     */
    @Transactional
    public void createNotification(
            User user,
            Request request,
            String title,
            String message,
            NotificationType type) {
        
        // 1. Save to database
        Notification notification = Notification.builder()
                .user(user)
                .request(request)
                .title(title)
                .message(message)
                .type(type)
                .isRead(false)
                .build();

        Notification saved = notificationRepository.save(notification);
        
        log.info("Notification created for user {}: {}", user.getId(), title);

        // 2. Send via WebSocket (if user is online)
        NotificationResponse response = mapToResponse(saved);
        webSocketHandler.sendNotificationToUser(user.getId(), response);
    }

    /**
     * Create notification for lecturer (helper method)
     */
    @Transactional
    public void notifyLecturer(User lecturerUser, Request request, String message) {
        createNotification(
            lecturerUser,
            request,
            "New Request for Approval",
            message,
            NotificationType.ACTION
        );
    }

    /**
     * Create notification for student (helper method)
     */
    @Transactional
    public void notifyStudent(User studentUser, Request request, String message, NotificationType type) {
        createNotification(
            studentUser,
            request,
            getNotificationTitle(type),
            message,
            type
        );
    }

    // ========================================
    // HELPER METHODS
    // ========================================

    private String getNotificationTitle(NotificationType type) {
        return switch (type) {
            case SUCCESS -> "Request Approved";
            case DANGER -> "Request Rejected";
            case WARNING -> "Request Escalated";
            case ACTION -> "Action Required";
            default -> "Notification";
        };
    }

    private NotificationResponse mapToResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .type(notification.getType())
                .isRead(notification.getIsRead())
                .requestId(notification.getRequest() != null ? notification.getRequest().getId() : null)
                .requestNumber(notification.getRequest() != null ? notification.getRequest().getRequestNumber() : null)
                .createdAt(notification.getCreatedAt())
                .readAt(notification.getReadAt())
                .build();
    }
    

}