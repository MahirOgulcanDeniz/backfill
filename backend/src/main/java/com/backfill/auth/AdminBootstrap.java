package com.backfill.auth;

import com.backfill.config.BackfillProperties;
import com.backfill.user.Role;
import com.backfill.user.User;
import com.backfill.user.UserRepository;
import java.time.Clock;
import java.util.Locale;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/** Registration only creates patients, so the first administrator comes from the environment. */
@Component
class AdminBootstrap implements ApplicationRunner {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final BackfillProperties properties;
    private final Clock clock;

    AdminBootstrap(UserRepository users, PasswordEncoder passwordEncoder, BackfillProperties properties,
            Clock clock) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    public void run(ApplicationArguments args) {
        boolean configured = StringUtils.hasText(properties.adminEmail())
                && StringUtils.hasText(properties.adminPassword());
        if (configured && !properties.demoMode() && !users.existsByRole(Role.ADMIN)) {
            users.save(new User(properties.adminEmail().strip().toLowerCase(Locale.ROOT),
                    passwordEncoder.encode(properties.adminPassword()), "Admin", Role.ADMIN, clock.instant()));
        }
    }
}
