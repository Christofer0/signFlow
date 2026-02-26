package com.brillian.signflow.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.brillian.signflow.dto.response.ApiResponse;
import com.brillian.signflow.dto.response.NotificationResponse;
import com.brillian.signflow.dto.response.PageResponse;
import com.brillian.signflow.security.UserPrincipal;
import com.brillian.signflow.service.NotificationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    
    private final NotificationService notificationService;

    /**
        * get my request
        * GET /api/notifications/me
    **/
   @GetMapping("/me")
   public ResponseEntity<ApiResponse<PageResponse<NotificationResponse>>> getMyRequest(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

                log.info("POST /api/getRequest by me ");
                
                Pageable pageable = PageRequest.of(page, size);
                Page<NotificationResponse> response = notificationService.getMyRequest(user,pageable);

                return ResponseEntity.ok(
                    ApiResponse.success("get My Notifications",PageResponse.from(response))
                );
    }
    /**
        * get my notifications
        * GET /api/notifications/unread
    **/
   @GetMapping("/unread")
   public ResponseEntity<ApiResponse<PageResponse<NotificationResponse>>> getUnread(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

                log.info("POST /api/getRequest by me ");
                
                Pageable pageable = PageRequest.of(page, size);
                Page<NotificationResponse> response = notificationService.getUnreadNotification(user,pageable);

                return ResponseEntity.ok(
                    ApiResponse.success("get My Unread Notifications",PageResponse.from(response))
                );
    }
    /**
        * get my notifications
        * GET /api/notifications/count
    **/
   @GetMapping("/count")
   public ResponseEntity<ApiResponse<Long>> getCountUnread(
            @AuthenticationPrincipal UserPrincipal user) {

                log.info("POST /api/getRequest by me ");
                
                
                Long count = notificationService.getCountUnread(user);

                return ResponseEntity.ok(
                    ApiResponse.success("get My Unread Notifications",count)
                );
    }
    
    /**
        * put my notifications
        * PUT /api/notifications/{id}/read
    **/
   @PutMapping("/{notificationId}/read") 
    public ResponseEntity<ApiResponse<NotificationResponse>> markAsSingleRead(
            @PathVariable UUID notificationId,
            @AuthenticationPrincipal UserPrincipal user) {
        
        log.info("PUT /api/notifications/{}/read by user: {}", notificationId, user.getId());
        
        // Memanggil service untuk update dan mendapatkan data terbaru
        NotificationResponse response = notificationService.markAsSingleRead(notificationId, user);
        
        return ResponseEntity.ok(
            ApiResponse.success("Notification marked as read successfully", response)
        );
    }
    /**
        * put my notifications
        * PUT /api/notifications/mark-all-read
    **/
   @PutMapping("/mark-all-read")
    public ResponseEntity<ApiResponse<Void>> markAllRead(
            @AuthenticationPrincipal UserPrincipal user) {
        
        log.info("Mark all as read → user: {}", user.getId());
        
        notificationService.markAllRead(user);
        
        return ResponseEntity.ok(
            ApiResponse.success("Semua notifikasi berhasil ditandai telah dibaca", null)
        );
    }

    /**
        * put my notifications
        * DELETE /api/notifications/{}
    **/
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteNotification(
            @PathVariable("id") UUID id,
            @AuthenticationPrincipal UserPrincipal user) {

        log.info("DELETE notification → id: {}, user: {}", id, user.getId());

        notificationService.deleteNotification(id, user);

        return ResponseEntity.ok(
            ApiResponse.success("Notifikasi berhasil dihapus", null)
        );

        // Alternatif lebih RESTful (tanpa body):
        // return ResponseEntity.noContent().build();
    }
}
