package com.backfill.auth;

import com.backfill.user.User;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** Signs requests with real tokens, so tests go through the same decoding as production. */
@TestComponent
public class TestTokens {

    private final TokenService tokens;

    TestTokens(TokenService tokens) {
        this.tokens = tokens;
    }

    public RequestPostProcessor as(User user) {
        String token = tokens.issueFor(user).value();
        return request -> {
            request.addHeader("Authorization", "Bearer " + token);
            return request;
        };
    }
}
