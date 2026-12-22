package edu.sst.volunteershifthub;

import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrganizerProfileIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private VolunteerShiftRepository volunteerShiftRepository;

    @Autowired
    private OrganizerProfileRepository organizerProfileRepository;

    @BeforeEach
    void setUp() {
        volunteerShiftRepository.deleteAll();
        organizerProfileRepository.deleteAll();
    }

    @Test
    void createListGetSearchReplaceAndPatchWorkflow() throws Exception {
        // Empty list returns []
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Create sample profile from assignment brief
        String createJson = """
                {
                  "organizationName": "River Cleanup Collective",
                  "email": "river-team@example.test",
                  "mission": "Organizes riverside cleanups",
                  "causes": ["environment"]
                }
                """;

        MvcResult createdResult = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.organizationName").value("River Cleanup Collective"))
                .andExpect(jsonPath("$.email").value("river-team@example.test"))
                .andExpect(jsonPath("$.mission").value("Organizes riverside cleanups"))
                .andExpect(jsonPath("$.causes", contains("environment")))
                .andReturn();

        JsonNode created = objectMapper.readTree(createdResult.getResponse().getContentAsString());
        long profileId = created.get("id").asLong();

        // Retrieve by ID and list all
        mockMvc.perform(get("/api/profiles/{id}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(profileId))
                .andExpect(jsonPath("$.email").value("river-team@example.test"));

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Mixed-case exact tag search returns distinct match
        mockMvc.perform(get("/api/profiles/search").param("tag", "EnViRoNmEnT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(profileId));

        // Partial tag must NOT match
        String partialTag = "environme";
        mockMvc.perform(get("/api/profiles/search").param("tag", partialTag))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Unknown tag returns empty array
        mockMvc.perform(get("/api/profiles/search").param("tag", "nonexistent-tag"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // PATCH single field preserves all other fields and generated ID
        String patchJson = """
                {
                  "mission": "Organizes monthly riverside cleanups and habitat care"
                }
                """;
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(profileId))
                .andExpect(jsonPath("$.organizationName").value("River Cleanup Collective"))
                .andExpect(jsonPath("$.email").value("river-team@example.test"))
                .andExpect(jsonPath("$.mission").value("Organizes monthly riverside cleanups and habitat care"))
                .andExpect(jsonPath("$.causes", contains("environment")));

        // Empty PATCH preserves all fields
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(profileId))
                .andExpect(jsonPath("$.mission").value("Organizes monthly riverside cleanups and habitat care"));

        // PUT replaces full editable state (keeping same email allowed)
        String replaceJson = """
                {
                  "organizationName": "River Cleanup Network",
                  "email": "RIVER-TEAM@EXAMPLE.TEST",
                  "mission": "Coordinates regional waterway cleanup and restoration drives",
                  "causes": ["environment", "waterways"]
                }
                """;
        mockMvc.perform(put("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(replaceJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(profileId))
                .andExpect(jsonPath("$.organizationName").value("River Cleanup Network"))
                .andExpect(jsonPath("$.email").value("river-team@example.test"))
                .andExpect(jsonPath("$.mission").value("Coordinates regional waterway cleanup and restoration drives"))
                .andExpect(jsonPath("$.causes", contains("environment", "waterways")));
    }

    @Test
    void validationConflictsMissingRecordsAndExplicitNullPatch() throws Exception {
        String p1 = """
                {
                  "organizationName": "River Cleanup Collective",
                  "email": "river-team@example.test",
                  "mission": "Organizes riverside cleanups",
                  "causes": ["environment"]
                }
                """;
        MvcResult first = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(p1))
                .andExpect(status().isCreated())
                .andReturn();
        long firstId = objectMapper.readTree(first.getResponse().getContentAsString()).get("id").asLong();

        // Duplicate email (case-insensitive) -> 409
        String duplicateEmail = """
                {
                  "organizationName": "City Food Pantry",
                  "email": "RIVER-TEAM@EXAMPLE.TEST",
                  "mission": "Coordinates weekly food box packing and distribution",
                  "causes": ["hunger-relief", "community"]
                }
                """;
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateEmail))
                .andExpect(status().isConflict());

        // Second profile succeeds with unique email
        String p2 = """
                {
                  "organizationName": "City Food Pantry",
                  "email": "pantry@example.test",
                  "mission": "Coordinates weekly food box packing and distribution",
                  "causes": ["hunger-relief", "community"]
                }
                """;
        MvcResult second = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(p2))
                .andExpect(status().isCreated())
                .andReturn();
        long secondId = objectMapper.readTree(second.getResponse().getContentAsString()).get("id").asLong();

        // PATCH changing email to another profile's email -> 409
        mockMvc.perform(patch("/api/profiles/{id}", secondId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"RIVER-TEAM@EXAMPLE.TEST\"}"))
                .andExpect(status().isConflict());

        // Explicit null in PATCH -> 400
        mockMvc.perform(patch("/api/profiles/{id}", firstId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"organizationName\": null}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/profiles/{id}", firstId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"causes\": null}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/profiles/{id}", firstId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"causes\": [\"valid\", null]}"))
                .andExpect(status().isBadRequest());

        // Missing ID -> 404
        mockMvc.perform(get("/api/profiles/999999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(patch("/api/profiles/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mission\": \"updated\"}"))
                .andExpect(status().isNotFound());

        // Invalid input -> 400
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"organizationName\": \"   \", \"email\": \"not-an-email\", \"mission\": \"desc\", \"causes\": []}"))
                .andExpect(status().isBadRequest());

        // Blank tag search -> 400
        mockMvc.perform(get("/api/profiles/search").param("tag", "   "))
                .andExpect(status().isBadRequest());

        // Non-numeric ID -> 400
        mockMvc.perform(get("/api/profiles/invalid-id"))
                .andExpect(status().isBadRequest());
    }
}
