package com.brillian.signflow.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String accessToken;
    
    @Builder.Default
    private String tokenType = "Bearer";
    
    private UUID userId;
    private String nomorInduk;
    private String email;
    private Set<String> roles;
    private UserProfileResponse profile;
    private String message;
    
    // NEW: Refresh token support (backward compatible - optional field)
    private String refreshToken;
}
