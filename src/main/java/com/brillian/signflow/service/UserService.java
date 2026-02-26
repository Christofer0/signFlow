package com.brillian.signflow.service;

import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.brillian.signflow.dto.request.AssignRoleRequest;
import com.brillian.signflow.dto.request.ChangePasswordRequest;
import com.brillian.signflow.dto.request.RemoveRoleRequest;
import com.brillian.signflow.dto.response.UserProfileResponse;
import com.brillian.signflow.dto.response.UserResponse;
import com.brillian.signflow.exception.BadRequestException;
import com.brillian.signflow.exception.ResourceNotFoundException;
import com.brillian.signflow.model.entities.Lecturer;
import com.brillian.signflow.model.entities.Role;
import com.brillian.signflow.model.entities.Student;
import com.brillian.signflow.model.entities.User;
import com.brillian.signflow.repo.LecturerRepository;
import com.brillian.signflow.repo.RoleRepository;
import com.brillian.signflow.repo.StudentRepository;
import com.brillian.signflow.repo.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@SuppressWarnings("null")
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StudentRepository studentRepository;
    private final LecturerRepository lecturerRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public UserResponse getUserById(UUID userId){
        User user = userRepository.findByIdWithRoles(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id",userId));
                    
        return mapToUserResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserByNomorInduk(String nomorInduk){
        User user = userRepository.findByNomorIndukWithRoles(nomorInduk)
            .orElseThrow(() -> new ResourceNotFoundException("User","nomor induk", nomorInduk));

        return mapToUserResponse(user);
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(Pageable pageable){
        return userRepository.findAll(pageable)
                .map(this::mapToUserResponse);
    }

    @Transactional
    public UserResponse assignRole(AssignRoleRequest request){
        log.info("Assigning role {} to user {}", request.getRoleName(), request.getUserId());

        User user = userRepository.findByIdWithRoles(request.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getUserId()));

        Role role = roleRepository.findByName(request.getRoleName())
            .orElseThrow(() -> new ResourceNotFoundException("role", "name",request.getRoleName()));

        // Check if user already has this role
        if(user.getRoles().contains(role)){
            throw new BadRequestException("User already has role: "+request.getRoleName());
        }

        user.getRoles().add(role);
        User savedUser = userRepository.save(user);

        log.info("Role {} assigned to user {}", request.getRoleName(), request.getUserId());

        return mapToUserResponse(savedUser);    
    }

    @Transactional
    public UserResponse removeRole(RemoveRoleRequest request){
        log.info("Assigning role {} to user {}", request.getRoleName(), request.getUserId());

        User user = userRepository.findByIdWithRoles(request.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getUserId()));

        Role role = roleRepository.findByName(request.getRoleName())
            .orElseThrow(() -> new ResourceNotFoundException("role", "name",request.getRoleName()));

        // if dont have the roles
        if(!user.getRoles().contains(role)){
            throw new BadRequestException("User doesn't has role: "+request.getRoleName());
        }

        // if last role = cegah
        if(user.getRoles().size() == 1){
            throw new BadRequestException("Cannot remove the last role from user");
        }

        user.getRoles().remove(role);
        User savedUser = userRepository.save(user);

        log.info("Role {} removed from user {}", request.getRoleName(), request.getUserId());

        return mapToUserResponse(savedUser);

    }

    @Transactional
    public void changePassword(UUID userId, ChangePasswordRequest request){

        // cek new pass and confirm pass
        if(request.getNewPassword() != request.getConfirmPassword()){
            throw new BadRequestException("New pass & Confirm pass is not same!");
        }

        // is user exists
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("user","id", userId));

        // if currentPass right
        if(!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())){
            throw new BadRequestException("Current pass is incorrect!");
        }

        if(passwordEncoder.matches(request.getNewPassword(), user.getPassword())){
            throw new BadRequestException("new pass must be different from current!");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        log.info("password change succesfully for user {}", userId);
    }
    
    @Transactional
    public void deactivateUser(UUID userId) {
        log.info("Deactivating user {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setIsActive(false);
        userRepository.save(user);

        log.info("User {} deactivated", userId);
    }

    @Transactional
    public void activateUser(UUID userId) {
        log.info("Activating user {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setIsActive(true);
        userRepository.save(user);

        log.info("User {} activated", userId);
    }

    private UserResponse mapToUserResponse(User user) {
        UserProfileResponse profile = getUserProfile(user);

        return UserResponse.builder()
                .id(user.getId())
                .nomorInduk(user.getNomorInduk())
                .email(user.getEmail())
                .isActive(user.getIsActive())
                .lastLogin(user.getLastLogin())
                .roles(user.getRoles().stream()
                        .map(role -> role.getName().name())
                        .collect(Collectors.toSet()))
                .createdAt(user.getCreatedAt())
                .profile(profile)
                .build();
    }

    private UserProfileResponse getUserProfile(User user) {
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

        if (lecturerRepository.existsByUserId(user.getId())) {
            Lecturer lecturer = lecturerRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Lecturer profile not found"));

            return UserProfileResponse.builder()
                    .name(lecturer.getName())
                    .userType("LECTURER")
                    .phone(lecturer.getPhone())
                    .build();
        }

        return UserProfileResponse.builder()
                .name(user.getEmail())
                .userType("ADMIN")
                .build();
    }

}
