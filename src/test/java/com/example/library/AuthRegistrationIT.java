package com.example.library;

import com.example.library.repo.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@Rollback
public class AuthRegistrationIT {

    @Autowired MockMvc mvc;
    @Autowired UserRepository userRepository;

    @Test
    void register_success_persists_user() throws Exception {
        String payload = """
                {"username":"alice","email":"Alice@Example.com","password":"password123"}
                """;

        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk());

        var u = userRepository.findByUsername("alice").orElseThrow();
        assertThat(u.getEmail()).isEqualTo("alice@example.com");
        assertThat(u.getPasswordHash()).isNotBlank();
        assertThat(u.getPasswordHash()).doesNotContain("password123");
    }

    @Test
    void register_duplicate_username_returns_400() throws Exception {
        String p1 = """
                {"username":"bob","email":"bob1@example.com","password":"password123"}
                """;
        String p2 = """
                {"username":"bob","email":"bob2@example.com","password":"password123"}
                """;

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(p1))
                .andExpect(status().isOk());

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(p2))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_invalid_email_returns_400() throws Exception {
        String payload = """
                {"username":"cathy","email":"not-an-email","password":"password123"}
                """;

        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest());
    }
}

