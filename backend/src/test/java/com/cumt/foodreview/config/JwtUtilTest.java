package com.cumt.foodreview.config;

import com.cumt.foodreview.common.UserContext;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    private JwtUtil createJwtUtil() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("unit-test-comment-together-secret-key-1234567890");
        properties.setExpireHours(1);
        return new JwtUtil(properties);
    }

    @Test
    void shouldGenerateAndParseToken() {
        JwtUtil jwtUtil = createJwtUtil();

        String token = jwtUtil.generate(10001L, "USER");
        UserContext.Principal principal = jwtUtil.parse(token);

        assertThat(token).isNotBlank();
        assertThat(principal).isNotNull();
        assertThat(principal.uid()).isEqualTo(10001L);
        assertThat(principal.role()).isEqualTo("USER");
        assertThat(principal.isAdmin()).isFalse();
    }

    @Test
    void shouldRejectTamperedToken() {
        JwtUtil jwtUtil = createJwtUtil();
        String token = jwtUtil.generate(10000L, "ADMIN");

        assertThat(jwtUtil.parse(token + "tampered")).isNull();
        assertThat(jwtUtil.parse("not-a-jwt-token")).isNull();
    }

    @Test
    void shouldRejectShortSecret() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("too-short");

        org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class, () -> new JwtUtil(properties));
    }
}
