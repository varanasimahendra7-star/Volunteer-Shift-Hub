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
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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

    @MockitoSpyBean
    private OrganizerProfileRepository profileRepository;

    @BeforeEach
    void setUp() {
        shiftRepository.deleteAll();
        profileRepository.deleteAll();
    }

    @Test
    void lab02WalkthroughAndPaginationWork() throws Exception {
        long p1 = postProfile(
                "  River Cleanup Collective  ",
                "river-team@example.test",
                "  Organizes riverside cleanups  ",
                "[\"environment\", \"cleanup\"]"
        );
        long p2 = postProfile(
                "Green Trail Crew",
                "trails@example.test",
                "Maintains park walking trails",
                "[\"environment\"]"
        );
        long p3 = postProfile(
                "Harbor Watch",
                "harbor@example.test",
                "Monitors harbor shoreline",
                "[\"water\"]"
        );

        long s1 = postShift(
                "Riverside sorting shift",
                "Saturday 09:00 at the east entrance",
                "[\"cleanup\", \"sorting\"]",
                p1
        );
        long s2 = postShift(
                "Afternoon bank sweep",
                "Saturday 14:00 at the south bridge",
                "[\"cleanup\"]",
                p1
        );
        long s3 = postShift(
                "Trail clearing shift",
                "Sunday 08:30 at the north gate",
                "[\"trails\"]",
                p2
        );

        // Single-record reads keep original DTO shapes
        mockMvc.perform(get("/api/profiles/{id}", p1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) p1)))
                .andExpect(jsonPath("$.organizationName", is("River Cleanup Collective")));

        mockMvc.perform(get("/api/listings/{id}", s1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) s1)))
                .andExpect(jsonPath("$.organizerId", is((int) p1)));

        // Paginated GET /api/profiles sorted by ID ascending
        mockMvc.perform(get("/api/profiles").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].id", is((int) p1)))
                .andExpect(jsonPath("$.content[1].id", is((int) p2)))
                .andExpect(jsonPath("$.page", is(0)))
                .andExpect(jsonPath("$.size", is(2)))
                .andExpect(jsonPath("$.totalElements", is(3)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(false)));

        mockMvc.perform(get("/api/profiles").param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id", is((int) p3)))
                .andExpect(jsonPath("$.first", is(false)))
                .andExpect(jsonPath("$.last", is(true)));

        // Out-of-range page returns 200 with empty content and accurate totals
        mockMvc.perform(get("/api/profiles").param("page", "5").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements", is(3)))
                .andExpect(jsonPath("$.totalPages", is(2)));

        // Paginated profile tag search (trimmed mixed-case)
        mockMvc.perform(get("/api/profiles/search").param("tag", "  EnViRoNmEnT  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements", is(2)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(true)));

        // Paginated GET /api/listings
        mockMvc.perform(get("/api/listings").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].id", is((int) s1)))
                .andExpect(jsonPath("$.content[1].id", is((int) s2)))
                .andExpect(jsonPath("$.totalElements", is(3)))
                .andExpect(jsonPath("$.totalPages", is(2)));

        // Paginated shift tag search for cleanup
        mockMvc.perform(get("/api/listings/search").param("tag", "ClEaNuP").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id", is((int) s1)))
                .andExpect(jsonPath("$.totalElements", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(false)));

        // Paginated by-owner lookup
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", p1).param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].id", is((int) s1)))
                .andExpect(jsonPath("$.content[1].id", is((int) s2)))
                .andExpect(jsonPath("$.totalElements", is(2)));

        // No-match tag search returns 0 totalPages and first=true, last=true
        mockMvc.perform(get("/api/listings/search").param("tag", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements", is(0)))
                .andExpect(jsonPath("$.totalPages", is(0)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(true)));
    }

    @Test
    void putAndPatchRulesAndExplicitNullRejectionWork() throws Exception {
        long profileId = postProfile(
                "City Gardeners",
                "team@citygardeners.test",
                "Community garden upkeep",
                "[\"gardening\", \"parks\"]"
        );

        // Empty PATCH is a valid no-op
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organizationName", is("City Gardeners")))
                .andExpect(jsonPath("$.causes", containsInAnyOrder("gardening", "parks")));

        // Explicit null in PATCH is rejected with 400 and leaves stored data unchanged
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "mission": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.path", is("/api/profiles/" + profileId)))
                .andExpect(jsonPath("$.errors.mission").exists());

        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "causes": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.causes").exists());

        // Empty [] clears tags on PATCH
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "causes": []
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.causes", hasSize(0)))
                .andExpect(jsonPath("$.mission", is("Community garden upkeep")));

        // PUT updates all editable fields cleanly
        mockMvc.perform(put("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "organizationName": "City Gardeners Network",
                                  "email": "TEAM@citygardeners.test",
                                  "mission": "Neighborhood green spaces",
                                  "causes": []
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organizationName", is("City Gardeners Network")))
                .andExpect(jsonPath("$.causes", hasSize(0)));

        long shiftId = postShift(
                "Compost bin setup",
                "Sunday 10:00 near tool shed",
                "[\"gardening\", \"compost\"]",
                profileId
        );

        // Shift PATCH explicit null on organizerId -> 400
        mockMvc.perform(patch("/api/listings/{id}", shiftId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "organizerId": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.organizerId").exists());

        // Shift PATCH clearing tags with [] and empty PATCH no-op
        mockMvc.perform(patch("/api/listings/{id}", shiftId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "causeTags": []
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.causeTags", hasSize(0)))
                .andExpect(jsonPath("$.title", is("Compost bin setup")));

        mockMvc.perform(patch("/api/listings/{id}", shiftId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Compost bin setup")));
    }

    @Test
    void validationMalformedAndErrorResponsesWork() throws Exception {
        long profileId = postProfile(
                "River Cleanup Collective",
                "river-team@example.test",
                "Organizes riverside cleanups",
                "[\"environment\"]"
        );

        // Invalid POST body (trimmed lengths, email, tag count/length) -> 400 with field errors
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "organizationName": "  a  ",
                                  "email": "not-an-email",
                                  "mission": "  hi  ",
                                  "causes": ["   "]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.path", is("/api/profiles")))
                .andExpect(jsonPath("$.errors.organizationName").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.mission").exists())
                .andExpect(jsonPath("$.errors['causes[0]']").exists());

        // Invalid PUT leaves stored data unchanged
        mockMvc.perform(put("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "organizationName": "x",
                                  "email": "bad",
                                  "mission": "tiny",
                                  "causes": null
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/profiles/{id}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organizationName", is("River Cleanup Collective")));

        // Invalid ID and paging parameters -> 400
        mockMvc.perform(get("/api/profiles/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.id").exists());

        mockMvc.perform(get("/api/listings/by-owner/-5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.ownerId").exists());

        mockMvc.perform(get("/api/profiles").param("page", "-1").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.page").exists())
                .andExpect(jsonPath("$.errors.size").exists());

        // Search tag missing, blank, or >40 chars after trimming -> 400
        mockMvc.perform(get("/api/profiles/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.tag").exists());

        mockMvc.perform(get("/api/listings/search").param("tag", "   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.tag").exists());

        mockMvc.perform(get("/api/listings/search").param("tag", "a".repeat(41)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.tag").exists());

        mockMvc.perform(get("/api/profiles/search").param("tag", "  " + "a".repeat(40) + "  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));

        // Non-existent owner on shift creation -> 404
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Valid shift title",
                                  "description": "Saturday 09:00 at the east entrance",
                                  "causeTags": ["cleanup"],
                                  "organizerId": 999
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.errors").isEmpty());

        // Malformed JSON and wrong parameter type -> 400
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{bad json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors").isMap());

        mockMvc.perform(get("/api/profiles/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.id").exists());

        // Missing resources -> 404 with empty errors object
        mockMvc.perform(get("/api/profiles/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.errors").isEmpty());

        mockMvc.perform(get("/api/listings/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.errors").isEmpty());

        mockMvc.perform(get("/api/listings/by-owner/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));

        // Duplicate email on POST and PUT -> 409 and stored data remains unchanged
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "organizationName": "Duplicate Org",
                                  "email": "RIVER-TEAM@example.test",
                                  "mission": "Cleanup mission",
                                  "causes": ["water"]
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.errors").isEmpty());

        long secondId = postProfile(
                "Harbor Watch",
                "harbor@example.test",
                "Monitors harbor shoreline",
                "[\"water\"]"
        );
        mockMvc.perform(put("/api/profiles/{id}", secondId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "organizationName": "Harbor Watch Updated",
                                  "email": "RIVER-TEAM@example.test",
                                  "mission": "Updated mission text",
                                  "causes": ["water"]
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));

        mockMvc.perform(get("/api/profiles/{id}", secondId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organizationName", is("Harbor Watch")));

        // Framework HTTP errors preserve 405 and 415
        mockMvc.perform(delete("/api/profiles/{id}", profileId))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status", is(405)));

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("plain text"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status", is(415)));
    }

    @Test
    void unexpectedErrorTriggersSafeCatchAll500() throws Exception {
        doThrow(new RuntimeException("Simulated database failure"))
                .when(profileRepository)
                .findAll(any(Pageable.class));

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status", is(500)))
                .andExpect(jsonPath("$.message", is("Internal server error")))
                .andExpect(jsonPath("$.path", is("/api/profiles")))
                .andExpect(jsonPath("$.errors").isEmpty());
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
