package com.brillian.signflow.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

import com.brillian.signflow.model.enums.RoleName;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RemoveRoleRequest {

    @NotNull(message = "User ID is required")
    private UUID userId;

    @NotNull(message = "Role name is required")
    private RoleName roleName;
}
