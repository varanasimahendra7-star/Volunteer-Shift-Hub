package edu.sst.volunteershifthub;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class VolunteerShiftHubApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private VolunteerShiftRepository shiftRepository;

    @Autowired
    private OrganizerProfileRepository profileRepository;

    @BeforeEach
    void setUp() {
        shiftRepository.deleteAll();
        profileRepository.deleteAll();
    }

    @Test
    void sampleWalkthroughAndReadEndpointsWork() throws Exception {
        long profileId = postProfile(
                "River Cleanup Collective",
                "river-team@example.test",
                "Organizes riverside cleanups",
                "[\"environment\"]"
        );

        long shiftId = postShift(
                "Riverside sorting shift",
                "Saturday 09:00 at the east entrance",
                "[\"cleanup\"]",
                profileId
        );

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) profileId)));

        mockMvc.perform(get("/api/profiles/{id}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organizationName", is("River Cleanup Collective")));

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) shiftId)));

        mockMvc.perform(get("/api/listings/{id}", shiftId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Riverside sorting shift")))
                .andExpect(jsonPath("$.organizerId", is((int) profileId)));

        mockMvc.perform(get("/api/profiles/search").param("tag", "EnViRoNmEnT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) profileId)));

        mockMvc.perform(get("/api/listings/search").param("tag", "ClEaNuP"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) shiftId)));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) shiftId)))
                .andExpect(jsonPath("$[0].organizerId", is((int) profileId)));
    }

    @Test
    void putAndPatchKeepIdAndPreserveNullOrOmittedFields() throws Exception {
        long profileId = postProfile(
                "City Gardeners",
                "team@citygardeners.test",
                "Community garden upkeep",
                "[\"gardening\", \"parks\"]"
        );

        mockMvc.perform(put("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "organizationName": "City Gardeners Network",
                                  "email": "TEAM@citygardeners.test",
                                  "mission": "Neighborhood green spaces",
                                  "causes": ["environment", "gardening"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) profileId)))
                .andExpect(jsonPath("$.organizationName", is("City Gardeners Network")))
                .andExpect(jsonPath("$.causes", containsInAnyOrder("environment", "gardening")));

        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "mission": "Weekend community planting"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) profileId)))
                .andExpect(jsonPath("$.organizationName", is("City Gardeners Network")))
                .andExpect(jsonPath("$.email", is("TEAM@citygardeners.test")))
                .andExpect(jsonPath("$.mission", is("Weekend community planting")));

        // Explicit null keeps the existing value unchanged
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "mission": null
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mission", is("Weekend community planting")));

        long shiftId = postShift(
                "Compost bin setup",
                "Sunday 10:00 near tool shed",
                "[\"gardening\", \"compost\"]",
                profileId
        );

        mockMvc.perform(put("/api/listings/{id}", shiftId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Compost and mulch setup",
                                  "description": "Sunday 10:30 near tool shed",
                                  "causeTags": ["gardening", "soil"],
                                  "organizerId": %d
                                }
                                """.formatted(profileId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) shiftId)))
                .andExpect(jsonPath("$.title", is("Compost and mulch setup")))
                .andExpect(jsonPath("$.causeTags", containsInAnyOrder("gardening", "soil")));

        mockMvc.perform(patch("/api/listings/{id}", shiftId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Morning compost setup"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) shiftId)))
                .andExpect(jsonPath("$.title", is("Morning compost setup")))
                .andExpect(jsonPath("$.description", is("Sunday 10:30 near tool shed")))
                .andExpect(jsonPath("$.causeTags", containsInAnyOrder("gardening", "soil")))
                .andExpect(jsonPath("$.organizerId", is((int) profileId)));
    }

    @Test
    void validationConflictAndNotFoundResponses() throws Exception {
        long profileId = postProfile(
                "River Cleanup Collective",
                "river-team@example.test",
                "Organizes riverside cleanups",
                "[\"environment\"]"
        );

        // No-match tag search and empty owner list return []
        mockMvc.perform(get("/api/profiles/search").param("tag", "unknown"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Duplicate email -> 409
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "organizationName": "Duplicate Org",
                                  "email": "RIVER-TEAM@example.test",
                                  "mission": "Cleanup",
                                  "causes": ["water"]
                                }
                                """))
                .andExpect(status().isConflict());

        // Missing record or owner -> 404
        mockMvc.perform(get("/api/profiles/999"))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/listings/999"))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/listings/by-owner/999"))
                .andExpect(status().isNotFound());

        // Invalid input on POST and blank value on PATCH -> 400
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "organizationName": "",
                                  "email": "bad-email",
                                  "mission": "Test",
                                  "causes": []
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "mission": "   "
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    private long postProfile(String name, String email, String mission, String causesJson) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "organizationName": "%s",
                                  "email": "%s",
                                  "mission": "%s",
                                  "causes": %s
                                }
                                """.formatted(name, email, mission, causesJson)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("id").asLong();
    }

    private long postShift(String title, String description, String tagsJson, long organizerId) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "%s",
                                  "description": "%s",
                                  "causeTags": %s,
                                  "organizerId": %d
                                }
                                """.formatted(title, description, tagsJson, organizerId)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("id").asLong();
    }
}
