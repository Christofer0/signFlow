package com.brillian.signflow.controller;


import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.brillian.signflow.model.enums.RequestStatus;
import com.brillian.signflow.security.UserPrincipal;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/debug")
@RequiredArgsConstructor
public class DebugController {
    
    @GetMapping("/me/userPrincipal")
    public ResponseEntity<?> debugCurrentUser(
        @AuthenticationPrincipal UserPrincipal currentUser) {

    return ResponseEntity.ok(currentUser);
}

    
    // @GetMapping("/me/auth")
    //     public ResponseEntity<?> debugAuth(
    //         Authentication auth) {

    //     return ResponseEntity.ok(auth);
    // }

    @GetMapping("/me/auth")
    public ResponseEntity<?> debugAuth(Authentication auth) {

        Map<String, Object> response = new HashMap<>();

        response.put("name", auth.getName());
        response.put("authorities", auth.getAuthorities());
        response.put("principal", auth.getPrincipal());
        response.put("details", auth.getDetails());
        response.put("authenticated", auth.isAuthenticated());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/reqstatus")
    public String debug(@RequestParam RequestStatus status){
        return status.name().toString();
    }



}
