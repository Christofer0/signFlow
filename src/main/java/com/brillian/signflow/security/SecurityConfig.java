package com.brillian.signflow.security;


import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)  // ⚠️ WAJIB!
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint unauthorizedHandler;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(unauthorizedHandler)
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth
                // ========================================
                // PUBLIC ENDPOINTS (No Authentication)
                // ========================================
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/api/study-programs/**").permitAll()
                .requestMatchers("/api/workflow-templates/**").permitAll()
                .requestMatchers("/api/documents/**").permitAll()
                .requestMatchers("/ws/**").permitAll()
                .requestMatchers("/api/v1/documents/verify/**").permitAll()

                
                // ========================================
                // ADMIN ONLY ENDPOINTS
                // ========================================
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/users/**").hasAnyRole("ADMIN", "STUDENT", "LECTURER") // users/me boleh semua
                .requestMatchers(HttpMethod.POST, "/api/users/assign-role").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/users/remove-role").hasRole("ADMIN")
                
                // ========================================
                // FACULTY & STUDY PROGRAM (ADMIN ONLY for CREATE/UPDATE/DELETE)
                // ========================================
                .requestMatchers(HttpMethod.POST, "/api/faculties/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/faculties/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/faculties/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/faculties/**").authenticated()
                
                .requestMatchers(HttpMethod.POST, "/api/study-programs/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/study-programs/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/study-programs/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/study-programs/**").authenticated()
                
                // ========================================
                // LECTURER ENDPOINTS
                // ========================================
                .requestMatchers("/api/lecturers/**").hasAnyRole("LECTURER", "ADMIN", "STUDENT")
                
                // ========================================
                // STUDENT ENDPOINTS
                // ========================================
                .requestMatchers("/api/students/**").hasAnyRole("STUDENT", "ADMIN", "LECTURER")
                
                // ========================================
                // ALL OTHER REQUESTS REQUIRE AUTHENTICATION
                // ========================================
                .anyRequest().authenticated()
            );

        http.authenticationProvider(authenticationProvider());
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}