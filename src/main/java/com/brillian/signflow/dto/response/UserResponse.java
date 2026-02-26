package com.brillian.signflow.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserResponse {
    
    private UUID id;
    private String nomorInduk;
    private String email;
    private Boolean isActive;
    private LocalDateTime lastLogin;
    private Set<String> roles;
    private LocalDateTime createdAt;
    
    // Profile info
    private UserProfileResponse profile;
}
