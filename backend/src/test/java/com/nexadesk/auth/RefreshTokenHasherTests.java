package com.nexadesk.auth;

import com.nexadesk.auth.security.RefreshTokenHasher;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RefreshTokenHasherTests {

    @Test
    void generatesRandomTokensAndStableHashes() {

        String first = RefreshTokenHasher.generate();
        String second = RefreshTokenHasher.generate();

        assertThat(first).hasSize(43);
        assertThat(first).isNotEqualTo(second);

        String hash = RefreshTokenHasher.hash(first);

        assertThat(hash)
            .matches("[0-9a-f]{64}");

        assertThat(hash).isNotEqualTo(first);

        assertThat(RefreshTokenHasher.hash(first))
            .isEqualTo(hash);

        assertThat(RefreshTokenHasher.hash("abc"))
            .isEqualTo(
                "ba7816bf8f01cfea414140de5dae2223" +
                "b00361a396177a9cb410ff61f20015ad"
            );
    }
}