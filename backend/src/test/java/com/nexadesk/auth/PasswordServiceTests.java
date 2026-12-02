package com.nexadesk.auth;

import com.nexadesk.auth.service.PasswordService;
import com.nexadesk.config.PasswordConfig;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class PasswordServiceTests {

    private final PasswordService service =
        new PasswordService(
            new PasswordConfig().passwordEncoder(10)
        );

    private static final String PASSWORD =
        "Temporary NexaDesk test passphrase";

    @Test
    void passwordIsHashedAndVerified() {

        String hash = service.encode(PASSWORD);

        assertThat(hash)
            .hasSize(60)
            .isNotEqualTo(PASSWORD);

        assertThat(service.matches(PASSWORD, hash))
            .isTrue();

        assertThat(service.matches("Wrong password", hash))
            .isFalse();
    }

    @Test
    void samePasswordProducesDifferentHashes() {

        String first = service.encode(PASSWORD);
        String second = service.encode(PASSWORD);

        assertThat(first).isNotEqualTo(second);

        assertThat(service.matches(PASSWORD, first))
            .isTrue();

        assertThat(service.matches(PASSWORD, second))
            .isTrue();
    }

    @Test
    void emptyAndShortPasswordsAreRejected() {

        assertThatThrownBy(() -> service.encode(null))
            .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> service.encode(""))
            .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> service.encode("short"))
            .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> service.encode(" ".repeat(20)))
            .isInstanceOf(IllegalArgumentException.class);

        assertThatCode(
            () -> service.validatePassword("a".repeat(15))
        ).doesNotThrowAnyException();
    }

    @Test
    void bcryptByteLimitIsEnforced() {

        String valid = "a".repeat(72);
        String hash = service.encode(valid);

        assertThat(service.matches(valid, hash))
            .isTrue();

        assertThat(service.matches("a".repeat(73), hash))
            .isFalse();

        assertThatThrownBy(
            () -> service.encode("a".repeat(73))
        ).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void unicodePasswordsUseUtf8ByteLimit() {

        assertThatCode(
            () -> service.validatePassword(
                "\u00E9".repeat(36)
            )
        ).doesNotThrowAnyException();

        assertThatThrownBy(
            () -> service.encode("\u00E9".repeat(37))
        ).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void invalidCredentialsAreHandledSafely() {

        assertThat(service.matches(null, "invalid"))
            .isFalse();

        assertThat(service.matches(PASSWORD, null))
            .isFalse();

        assertThat(service.matches(PASSWORD, "invalid"))
            .isFalse();

        String hash = service.encode(PASSWORD);

        assertThat(service.matches(PASSWORD + '\0', hash))
            .isFalse();

        PasswordService upgraded =
            new PasswordService(
                new PasswordConfig().passwordEncoder(12)
            );

        assertThat(upgraded.needsUpgrade(hash))
            .isTrue();
    }

    @Test
    void passwordWhitespaceIsPreserved() {

        String password = " " + PASSWORD + " ";

        String hash = service.encode(password);

        assertThat(service.matches(password, hash))
            .isTrue();

        assertThat(service.matches(password.trim(), hash))
            .isFalse();
    }
}