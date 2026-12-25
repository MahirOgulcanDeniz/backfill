package com.backfill.auth;

import com.backfill.auth.AuthDtos.DemoLoginRequest;
import com.backfill.auth.AuthDtos.LoginRequest;
import com.backfill.auth.AuthDtos.RegisterRequest;
import com.backfill.auth.AuthDtos.SessionResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@SecurityRequirements
class AuthController {

    private final AuthService auth;

    AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    SessionResponse register(@Valid @RequestBody RegisterRequest request) {
        return auth.register(request);
    }

    @PostMapping("/login")
    SessionResponse login(@Valid @RequestBody LoginRequest request) {
        return auth.login(request);
    }

    @PostMapping("/demo")
    SessionResponse enterDemo(@Valid @RequestBody DemoLoginRequest request) {
        return auth.enterDemo(request.account());
    }
}
