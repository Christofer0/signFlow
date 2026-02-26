package com.brillian.signflow.repo;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.brillian.signflow.model.entities.Role;
import com.brillian.signflow.model.enums.RoleName;

public interface RoleRepository extends JpaRepository<Role,UUID>{
    
    // Find role by name
    Optional<Role> findByName(RoleName name);

    // Check if role exists
    boolean existsByName(RoleName name);
}
