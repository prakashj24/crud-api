package com.learning.crudapi.user.dto;

import com.learning.crudapi.user.Role;
import com.learning.crudapi.user.User;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

/**
 * Outbound view of a user. Deliberately omits the password hash so it can never
 * be serialized to a client.
 */
@Schema(description = "Public representation of a user")
public record UserResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Ada Lovelace") String name,
        @Schema(example = "ada@example.com") String email,
        @Schema(example = "USER") Role role,
        Instant createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getCreatedAt());
    }
}
