
package com.mannat.demo.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mannat.demo.dto.RegisterRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldRegisterPatientSuccessfully() throws Exception {

        RegisterRequest request = new RegisterRequest();

        request.setName("Test Patient");
        request.setEmail("integration@test.com");
        request.setPassword("Password123");
        request.setRole("PATIENT");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))

                .andExpect(status().isCreated());
    }

    @Test
    void shouldLoginSuccessfullyAndGenerateJwt() throws Exception {

        // Step 1: Register a patient
        String registerJson = """
        {
            "name": "Login Patient",
            "email": "login-integration@test.com",
            "password": "Password123",
            "role": "PATIENT"
        }
        """;

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated());

        // Step 2: Login with registered credentials
        String loginJson = """
        {
            "email": "login-integration@test.com",
            "password": "Password123"
        }
        """;

        // Step 3: Verify login response
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.email")
                        .value("login-integration@test.com"))
                .andExpect(jsonPath("$.role")
                        .value("PATIENT"));
    }

}
