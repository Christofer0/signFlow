package com.brillian.signflow.service;

import com.brillian.signflow.dto.request.LoginRequest;
import com.brillian.signflow.dto.request.RegisterLecturerRequest;
import com.brillian.signflow.dto.request.RegisterStudentRequest;
import com.brillian.signflow.dto.response.AuthResponse;
import com.brillian.signflow.dto.response.UserProfileResponse;
import com.brillian.signflow.exception.AlreadyExistsException;
import com.brillian.signflow.exception.ResourceNotFoundException;
import com.brillian.signflow.model.entities.*;
import com.brillian.signflow.model.enums.RoleName;
import com.brillian.signflow.repo.*;
import com.brillian.signflow.security.JwtTokenProvider;
import com.brillian.signflow.security.UserPrincipal;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@SuppressWarnings("null")
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StudentRepository studentRepository;
    private final LecturerRepository lecturerRepository;
    private final StudyProgramRepository studyProgramRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public AuthResponse registerStudent(RegisterStudentRequest request) {
        log.info("Registering new student with nomor induk: {}", request.getNomorInduk());

        // Validate nomor induk and email
        if (userRepository.existsByNomorInduk(request.getNomorInduk())) {
            throw new AlreadyExistsException("User", "nomor induk", request.getNomorInduk());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AlreadyExistsException("User", "email", request.getEmail());
        }

        // Validate study program exists
        StudyProgram studyProgram = studyProgramRepository.findByIdWithFaculty(request.getStudyProgramId())
                .orElseThrow(() -> new ResourceNotFoundException("Study Program", "id", request.getStudyProgramId()));

        // Get STUDENT role
        Role studentRole = roleRepository.findByName(RoleName.STUDENT)
                .orElseThrow(() -> new ResourceNotFoundException("Role STUDENT not found in database"));

        // Create User
        User user = User.builder()
                .nomorInduk(request.getNomorInduk())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .isActive(true)
                .roles(new HashSet<>())
                .build();
        user.getRoles().add(studentRole);

        User savedUser = userRepository.save(user);

        // Create Student Profile
        Student student = Student.builder()
                .user(savedUser)
                .name(request.getName())
                .studyProgram(studyProgram)
                .batchYear(request.getBatchYear())
                .phone(request.getPhone())
                .address(request.getAddress())
                .isActive(true)
                .build();

        studentRepository.save(student);

        log.info("Student registered successfully: {}", request.getNomorInduk());

        // Auto login after registration
        return login(LoginRequest.builder()
                .nomorInduk(request.getNomorInduk())
                .password(request.getPassword())
                .build());
    }

    @Transactional
    public AuthResponse registerLecturer(RegisterLecturerRequest request) {
        log.info("Registering new lecturer with nomor induk: {}", request.getNomorInduk());

        // 1. Validasi duplikasi
        if (userRepository.existsByNomorInduk(request.getNomorInduk())) {
                throw new AlreadyExistsException("User", "nomor induk", request.getNomorInduk());
        }

        if (userRepository.existsByEmail(request.getEmail())) {
                throw new AlreadyExistsException("User", "email", request.getEmail());
        }

        // 2. Ambil role LECTURER
        Role lecturerRole = roleRepository.findByName(RoleName.LECTURER)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Role LECTURER not found in database")
                );

        // 3. Set roles
        Set<Role> roles = new HashSet<>();
        roles.add(lecturerRole);

        // Jika user pertama, tambahkan role ADMIN
        if (userRepository.count() == 0) {
                Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Role ADMIN not found in database")
                        );
                roles.add(adminRole);
                log.info("First user detected, assigning ADMIN role");
        }

        // 4. Create User
        User user = User.builder()
                .nomorInduk(request.getNomorInduk())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .isActive(true)
                .roles(roles)
                .build();

        User savedUser = userRepository.save(user);

        // 5. Create Lecturer Profile
        Lecturer lecturer = Lecturer.builder()
                .user(savedUser)
                .name(request.getName())
                .phone(request.getPhone())
                .isActive(true)
                .build();

        lecturerRepository.save(lecturer);

        log.info("Lecturer registered successfully: {}", request.getNomorInduk());

        return AuthResponse.builder()
        .nomorInduk(request.getNomorInduk())
        .build();
        }


    @Transactional
    public AuthResponse login(LoginRequest request) {
        log.info("User attempting to login: {}", request.getNomorInduk());

        // Authenticate
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getNomorInduk(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Generate JWT Token
        String token = tokenProvider.generateToken(authentication);

        // Get user details
        User user = userRepository.findByNomorIndukWithRoles(request.getNomorInduk())
                .orElseThrow(() -> new ResourceNotFoundException("User", "nomor induk", request.getNomorInduk()));

        // Update last login
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        // Generate refresh token
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        // Get roles
        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        // Get profile based on role
        UserProfileResponse profile = getUserProfile(user);

        log.info("User logged in successfully: {}", request.getNomorInduk());

        return AuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .nomorInduk(user.getNomorInduk())
                .email(user.getEmail())
                .roles(roles)
                .profile(profile)
                .refreshToken(refreshToken.getToken()) // NEW: Add refresh token
                .build();
        }

        // public Lecturer getCurrentLecturer() {

        // Authentication authentication =
        //         SecurityContextHolder.getContext().getAuthentication();

        //         if (authentication == null || !authentication.isAuthenticated()) {
        //         throw new RuntimeException("User not authenticated");
        //         }

        //         // Biasanya username atau email disimpan di JWT subject
        //         String username = authentication.get

        //         return lecturerRepository.find(username)
        //                 .orElseThrow(() ->
        //                         new RuntimeException("Lecturer not found"));
        // }


    private UserProfileResponse getUserProfile(User user) {
        // Check if student
        if (studentRepository.existsByUserId(user.getId())) {
            Student student = studentRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

            return UserProfileResponse.builder()
                    .name(student.getName())
                    .userType("STUDENT")
                    .studyProgramName(student.getStudyProgram().getName())
                    .studyProgramCode(student.getStudyProgram().getCode())
                    .facultyName(student.getStudyProgram().getFaculty().getName())
                    .batchYear(student.getBatchYear())
                    .phone(student.getPhone())
                    .address(student.getAddress())
                    .build();
        }

        // Check if lecturer
        if (lecturerRepository.existsByUserId(user.getId())) {
            Lecturer lecturer = lecturerRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Lecturer profile not found"));

            return UserProfileResponse.builder()
                    .name(lecturer.getName())
                    .userType("LECTURER")
                    .phone(lecturer.getPhone())
                    .build();
        }

        // Admin or other role
        return UserProfileResponse.builder()
                .name(user.getEmail())
                .userType("ADMIN")
                .build();
    }

    // NEW: Refresh token endpoint
    @Transactional
    public AuthResponse refreshToken(String refreshTokenStr) {
        log.info("Attempting to refresh token");

        // Verify refresh token
        RefreshToken refreshToken = refreshTokenService.verifyRefreshToken(refreshTokenStr);
        User user = refreshToken.getUser();

        // Generate new access token
        UserPrincipal userPrincipal = UserPrincipal.create(user);
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userPrincipal, null, userPrincipal.getAuthorities()
        );
        String newAccessToken = tokenProvider.generateToken(authentication);

        // Rotate refresh token (security best practice)
        refreshTokenService.revokeToken(refreshTokenStr);
        RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user);

        // Get roles
        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        // Get profile
        UserProfileResponse profile = getUserProfile(user);

        log.info("Token refreshed successfully for user: {}", user.getNomorInduk());

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .tokenType("Bearer")
                .userId(user.getId())
                .nomorInduk(user.getNomorInduk())
                .email(user.getEmail())
                .roles(roles)
                .profile(profile)
                .refreshToken(newRefreshToken.getToken())
                .build();
    }
}