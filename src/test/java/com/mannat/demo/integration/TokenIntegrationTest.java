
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TokenIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Test 1: Patient successfully books a token
    @Test
    void shouldBookTokenSuccessfully() throws Exception {

        registerUser("reception-token@test.com", "RECEPTIONIST");
        registerUser("patient-token@test.com", "PATIENT");

        String receptionistToken =
                loginAndGetToken("reception-token@test.com");

        String patientToken =
                loginAndGetToken("patient-token@test.com");

        Long clinicId = createClinic(receptionistToken);

        mockMvc.perform(
                        post("/api/v1/tokens/clinics/" + clinicId + "/book")
                                .header("Authorization", "Bearer " + patientToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "travelTimeMinutes": 25
                                        }
                                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tokenNumber").value(1))
                .andExpect(jsonPath("$.status").value("WAITING"));
    }

    // Test 2: Complete patient queue workflow
    @Test
    void shouldManagePatientQueueSuccessfully() throws Exception {

        registerUser("queue-reception@test.com", "RECEPTIONIST");
        registerUser("queue-patient@test.com", "PATIENT");

        String receptionistToken =
                loginAndGetToken("queue-reception@test.com");

        String patientToken =
                loginAndGetToken("queue-patient@test.com");

        Long clinicId = createClinic(receptionistToken);

        // Patient books token
        MvcResult bookingResult = mockMvc.perform(
                        post("/api/v1/tokens/clinics/" + clinicId + "/book")
                                .header("Authorization", "Bearer " + patientToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "travelTimeMinutes": 25
                                        }
                                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("WAITING"))
                .andReturn();

        JsonNode bookingResponse = objectMapper.readTree(
                bookingResult.getResponse().getContentAsString());

        Long tokenId = bookingResponse.get("id").asLong();

        // Receptionist calls next patient
        mockMvc.perform(
                        post("/api/v1/tokens/clinics/" + clinicId + "/call-next")
                                .header("Authorization", "Bearer " + receptionistToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CALLED"));

        // Patient checks token status
        mockMvc.perform(
                        get("/api/v1/tokens/clinics/" + clinicId + "/my-status")
                                .header("Authorization", "Bearer " + patientToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CALLED"))
                .andExpect(jsonPath("$.currentlyServing").value(1));

        // Receptionist marks token as DONE
        mockMvc.perform(
                        put("/api/v1/tokens/" + tokenId + "/done")
                                .header("Authorization", "Bearer " + receptionistToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));
    }

    // Test 3: Receptionist successfully skips a patient
    @Test
    void shouldSkipPatientTokenSuccessfully() throws Exception {

        registerUser("skip-reception@test.com", "RECEPTIONIST");
        registerUser("skip-patient@test.com", "PATIENT");

        String receptionistToken =
                loginAndGetToken("skip-reception@test.com");

        String patientToken =
                loginAndGetToken("skip-patient@test.com");

        Long clinicId = createClinic(receptionistToken);

        // Patient books token
        MvcResult bookingResult = mockMvc.perform(
                        post("/api/v1/tokens/clinics/" + clinicId + "/book")
                                .header("Authorization", "Bearer " + patientToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "travelTimeMinutes": 25
                                        }
                                        """))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode booking = objectMapper.readTree(
                bookingResult.getResponse().getContentAsString());

        Long tokenId = booking.get("id").asLong();

        // Receptionist skips token
        mockMvc.perform(
                        put("/api/v1/tokens/" + tokenId + "/skip")
                                .header("Authorization", "Bearer " + receptionistToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SKIPPED"));
    }

    // Test 4: Same patient cannot book twice on the same day
    @Test
    void shouldRejectDuplicateTokenBooking() throws Exception {

        registerUser("duplicate-reception@test.com", "RECEPTIONIST");
        registerUser("duplicate-patient@test.com", "PATIENT");

        String receptionistToken =
                loginAndGetToken("duplicate-reception@test.com");

        String patientToken =
                loginAndGetToken("duplicate-patient@test.com");

        Long clinicId = createClinic(receptionistToken);

        // First booking should succeed
        mockMvc.perform(
                        post("/api/v1/tokens/clinics/" + clinicId + "/book")
                                .header("Authorization", "Bearer " + patientToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "travelTimeMinutes": 25
                                        }
                                        """))
                .andExpect(status().isCreated());

        // Second booking should fail with 409 Conflict
        mockMvc.perform(
                        post("/api/v1/tokens/clinics/" + clinicId + "/book")
                                .header("Authorization", "Bearer " + patientToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "travelTimeMinutes": 25
                                        }
                                        """))
                .andExpect(status().isConflict());
    }

    // Helper: Register a user
    private void registerUser(String email, String role)
            throws Exception {

        String json = """
                {
                    "name": "Integration User",
                    "email": "%s",
                    "password": "Password123",
                    "role": "%s"
                }
                """.formatted(email, role);

        mockMvc.perform(
                        post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                .andExpect(status().isCreated());
    }

    // Helper: Login and get JWT token
    private String loginAndGetToken(String email)
            throws Exception {

        String json = """
                {
                    "email": "%s",
                    "password": "Password123"
                }
                """.formatted(email);

        MvcResult result = mockMvc.perform(
                        post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode response = objectMapper.readTree(
                result.getResponse().getContentAsString());

        return response.get("token").asText();
    }

    // Helper: Create a clinic for a receptionist
    private Long createClinic(String receptionistToken)
            throws Exception {

        String clinicJson = """
                {
                    "name": "Integration Test Clinic",
                    "doctorName": "Dr. Sharma",
                    "avgConsultTime": 10
                }
                """;

        MvcResult result = mockMvc.perform(
                        post("/api/v1/clinics")
                                .header("Authorization", "Bearer " + receptionistToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(clinicJson))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode response = objectMapper.readTree(
                result.getResponse().getContentAsString());

        return response.get("id").asLong();
    }
}
