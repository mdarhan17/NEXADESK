package com.nexadesk.auth;

import com.nexadesk.auth.dto.*;
import com.nexadesk.auth.service.*;
import com.nexadesk.user.entity.RoleName;
import com.nexadesk.user.repository.UserRepository;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.annotation.Rollback;

import java.util.Locale;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "nexadesk.security.registration-enabled=true",
    "nexadesk.security.password.bcrypt-strength=10"
})
@AutoConfigureMockMvc
@Transactional
@Rollback
class RegistrationAuthenticationTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private RegistrationService registration;
    @Autowired private CredentialService credentials;
    @Autowired private PasswordService passwords;
    @Autowired private UserRepository users;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private EntityManager entityManager;

    private static final String PASSWORD =
        "Temporary NexaDesk test passphrase";

    private String newEmail() {
        return UUID.randomUUID() + "@example.invalid";
    }

    private RegisterRequest request(String email) {

        return new RegisterRequest(
            "Test Employee",
            email,
            PASSWORD
        );
    }

    private String registrationJson(
            String email,
            String password) {

        return """
            {
                "fullName": "Test Employee",
                "email": "%s",
                "password": "%s"
            }
            """.formatted(email, password);
    }

    @Test
    void registrationCreatesEmployeeWithHashedPassword()
            throws Exception {

        String email = newEmail();

        mockMvc.perform(
            post("/api/auth/register")
                .contentType("application/json")
                .content(registrationJson(
                    email.toUpperCase(Locale.ROOT),
                    PASSWORD
                ))
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.email").value(email))
        .andExpect(jsonPath("$.role").value("EMPLOYEE"))
        .andExpect(jsonPath("$.password").doesNotExist())
        .andExpect(jsonPath("$.passwordHash").doesNotExist());

        entityManager.clear();

        var user = users.findByEmailIgnoreCase(email)
            .orElseThrow();

        assertThat(user.getRoles())
            .extracting(role -> role.getName())
            .containsExactly(RoleName.EMPLOYEE);

        assertThat(user.getPasswordHash())
            .hasSize(60)
            .isNotEqualTo(PASSWORD);

        assertThat(
            passwords.matches(
                PASSWORD,
                user.getPasswordHash()
            )
        ).isTrue();
    }

    @Test
    void duplicateEmailIsRejected() throws Exception {

        String email = newEmail();

        registration.register(request(email));

        mockMvc.perform(
            post("/api/auth/register")
                .contentType("application/json")
                .content(registrationJson(
                    email.toUpperCase(Locale.ROOT),
                    PASSWORD
                ))
        )
        .andExpect(status().isConflict());
    }

    @Test
    void shortPasswordIsRejected() throws Exception {

        mockMvc.perform(
            post("/api/auth/register")
                .contentType("application/json")
                .content(registrationJson(
                    newEmail(),
                    "short"
                ))
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void registeredUserCanAuthenticate() {

        String email = newEmail();

        registration.register(request(email));

        entityManager.clear();

        var authentication = credentials.authenticate(
            new LoginRequest(
                email.toUpperCase(Locale.ROOT),
                PASSWORD
            )
        );

        assertThat(authentication.isAuthenticated())
            .isTrue();

        assertThat(authentication.getName())
            .isEqualTo(email);

        // Only check application roles.
        // Spring Security can add factor authorities.

        var applicationRoles = authentication
            .getAuthorities()
            .stream()
            .map(GrantedAuthority::getAuthority)
            .filter(value -> value.startsWith("ROLE_"))
            .toList();

        assertThat(applicationRoles)
            .containsExactly("ROLE_EMPLOYEE");

        assertThat(authentication.getCredentials())
            .isNull();
    }

    @Test
    void wrongPasswordAndUnknownEmailAreRejected() {

        String email = newEmail();

        registration.register(request(email));

        assertThatThrownBy(() ->
            credentials.authenticate(
                new LoginRequest(
                    email,
                    "Incorrect test passphrase"
                )
            )
        )
        .isInstanceOf(BadCredentialsException.class)
        .hasMessage("Invalid email or password");

        assertThatThrownBy(() ->
            credentials.authenticate(
                new LoginRequest(newEmail(), PASSWORD)
            )
        )
        .isInstanceOf(BadCredentialsException.class)
        .hasMessage("Invalid email or password");
    }

    @Test
    void disabledUserCannotAuthenticate() {

        var registered =
            registration.register(request(newEmail()));

        jdbc.update(
            "UPDATE users SET active = false WHERE id = ?",
            registered.id()
        );

        entityManager.clear();

        assertThatThrownBy(() ->
            credentials.authenticate(
                new LoginRequest(
                    registered.email(),
                    PASSWORD
                )
            )
        )
        .isInstanceOf(BadCredentialsException.class)
        .hasMessage("Invalid email or password");
    }
}