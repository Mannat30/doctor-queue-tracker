
package com.mannat.demo.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ClinicIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateClinicSuccessfully() throws Exception {

        // 1. Register receptionist
        String registerJson = """
            {
                "name": "Test Receptionist",
                "email": "clinic-reception@test.com",
                "password": "Password123",
                "role": "RECEPTIONIST"
            }
            """;

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated());

        // 2. Login receptionist
        String loginJson = """
            {
                "email": "clinic-reception@test.com",
                "password": "Password123"
            }
            """;

        MvcResult loginResult = mockMvc.perform(
                        post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginJson))
                .andExpect(status().isOk())
                .andReturn();

        // 3. Extract JWT token
        String response = loginResult.getResponse().getContentAsString();

        JsonNode jsonNode = objectMapper.readTree(response);

        String jwtToken = jsonNode.get("token").asText();

        // 4. Create clinic using receptionist JWT
        String clinicJson = """
            {
                "name": "Integration Test Clinic",
                "doctorName": "Dr. Sharma",
                "avgConsultTime": 10
            }
            """;

        mockMvc.perform(post("/api/v1/clinics")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(clinicJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name")
                        .value("Integration Test Clinic"));
    }

    @Test
    void shouldNotAllowPatientToCreateClinic() throws Exception {

        // 1. Register patient
        String registerJson = """
        {
            "name": "Security Patient",
            "email": "security-patient@test.com",
            "password": "Password123",
            "role": "PATIENT"
        }
        """;

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated());

        // 2. Login patient
        String loginJson = """
        {
            "email": "security-patient@test.com",
            "password": "Password123"
        }
        """;

        MvcResult loginResult = mockMvc.perform(
                        post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginJson))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode response = objectMapper.readTree(
                loginResult.getResponse().getContentAsString());

        String patientToken = response.get("token").asText();

        // 3. Patient tries to create clinic
        String clinicJson = """
        {
            "name": "Unauthorized Clinic",
            "doctorName": "Dr. Sharma",
            "avgConsultTime": 10
        }
        """;

        mockMvc.perform(post("/api/v1/clinics")
                        .header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(clinicJson))
                .andExpect(status().isForbidden());
    }

}
