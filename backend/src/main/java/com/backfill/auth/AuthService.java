package com.backfill.auth;

import com.backfill.auth.AuthDtos.LoginRequest;
import com.backfill.auth.AuthDtos.RegisterRequest;
import com.backfill.auth.AuthDtos.SessionResponse;
import com.backfill.auth.TokenService.Token;
import com.backfill.common.ApiException;
import com.backfill.common.ErrorCode;
import com.backfill.config.BackfillProperties;
import com.backfill.demo.DemoAccount;
import com.backfill.user.Role;
import com.backfill.user.User;
import com.backfill.user.UserRepository;
import java.time.Clock;
import java.util.Locale;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokens;
    private final BackfillProperties properties;
    private final Clock clock;
    private final String dummyHash;

    AuthService(UserRepository users, PasswordEncoder passwordEncoder, TokenService tokens,
            BackfillProperties properties, Clock clock) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokens = tokens;
        this.properties = properties;
        this.clock = clock;
        this.dummyHash = passwordEncoder.encode("no such user");
    }

    SessionResponse register(RegisterRequest request) {
        if (properties.demoMode()) {
            throw new ApiException(ErrorCode.REGISTRATION_DISABLED, "Registration is disabled in the demo");
        }
        String email = normalize(request.email());
        if (users.existsByEmail(email)) {
            throw new ApiException(ErrorCode.EMAIL_TAKEN, "This email address is already registered");
        }
        User user = users.save(new User(email, passwordEncoder.encode(request.password()),
                request.fullName().strip(), Role.PATIENT, clock.instant()));
        return sessionFor(user);
    }

    SessionResponse login(LoginRequest request) {
        Optional<User> user = users.findByEmail(normalize(request.email()));
        // Always verify a hash, so response times do not reveal which addresses are registered.
        boolean matches = passwordEncoder.matches(
                request.password(), user.map(User::getPasswordHash).orElse(dummyHash));
        if (user.isEmpty() || !matches) {
            throw new ApiException(ErrorCode.INVALID_CREDENTIALS, "Wrong email address or password");
        }
        return sessionFor(user.get());
    }

    SessionResponse enterDemo(DemoAccount account) {
        if (!properties.demoMode()) {
            throw ApiException.notFound("Demo account");
        }
        return sessionFor(users.findByEmail(account.email())
                .orElseThrow(() -> ApiException.notFound("Demo account")));
    }

    private SessionResponse sessionFor(User user) {
        Token token = tokens.issueFor(user);
        return new SessionResponse(token.value(), token.expiresAt(), user.getFullName(), user.getRole());
    }

    private static String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
