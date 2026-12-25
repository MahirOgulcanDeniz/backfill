package com.backfill.auth;

import com.backfill.demo.DemoAccount;
import com.backfill.user.Role;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

final class AuthDtos {

    private AuthDtos() {
    }

    record RegisterRequest(
            @NotBlank @Size(max = 100) String fullName,
            @NotBlank @Email @Size(max = 254) String email,
            @NotNull @Size(min = 8, max = 72) String password) {

        /** BCrypt only accepts 72 bytes, and characters such as "ş" take two. */
        @AssertTrue(message = "is too long")
        boolean isPasswordShortEnough() {
            return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
        }
    }

    record LoginRequest(@NotBlank @Size(max = 254) String email, @NotBlank @Size(max = 72) String password) {
    }

    record DemoLoginRequest(@NotNull DemoAccount account) {
    }

    record SessionResponse(String token, Instant expiresAt, String fullName, Role role) {
    }
}
