package com.brillian.signflow.security;


import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.brillian.signflow.model.entities.User;
import com.brillian.signflow.repo.UserRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String nomorInduk) throws UsernameNotFoundException {
        User user = userRepository.findByNomorIndukWithRoles(nomorInduk)
                .orElseThrow(() -> 
                    new UsernameNotFoundException("User not found with nomor_induk: " + nomorInduk)
                );

        return UserPrincipal.create(user);
    }

    @Transactional
    public UserDetails loadUserById(String id) {
        User user = userRepository.findByIdWithRoles(UUID.fromString(id))
                .orElseThrow(() -> 
                    new UsernameNotFoundException("User not found with id: " + id)
                );

        return UserPrincipal.create(user);
    }
}