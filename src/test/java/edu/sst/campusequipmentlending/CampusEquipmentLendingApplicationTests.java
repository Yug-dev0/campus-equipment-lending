package edu.sst.campusequipmentlending;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Import(CampusEquipmentLendingApplicationTests.BoomTestControllerConfig.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:lab3_test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class CampusEquipmentLendingApplicationTests {

    @TestConfiguration
    static class BoomTestControllerConfig {
        @RestController
        static class BoomController {
            @GetMapping("/api/test/boom")
            public String boom() {
                throw new RuntimeException("Sensitive internal database connection string");
            }
        }
    }

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void emptyCollectionsAndOutOfRangePagesReturnExpectedMetadata() throws Exception {
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(0))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        mockMvc.perform(get("/api/listings").param("page", "3").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.page").value(3))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(0))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void validationErrorsAndMalformedRequestsReturn400WithErrorResponseWithoutMutatingData() throws Exception {
        // Invalid POST profile (trimmed deskName too short, bad email, summary too short, blank tag)
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deskName": " A ",
                                  "email": "not-an-email",
                                  "equipmentSummary": "  hi  ",
                                  "supportedCategories": ["   "]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/profiles"))
                .andExpect(jsonPath("$.errors.deskName").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.equipmentSummary").exists());

        // Malformed JSON -> 400
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{bad json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isMap());

        // Invalid path ID and paging params -> 400
        mockMvc.perform(get("/api/profiles/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/profiles/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/listings").param("page", "-1").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/listings/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/profiles/search").param("tag", "   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // Create valid profile, then verify failed PUT/PATCH leaves data unchanged
        long profileId = createProfile("Media Lab Lending Desk", "media-desk@example.test",
                "Camera and audio equipment", "[\"media\",\"audio\"]");

        mockMvc.perform(put("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"deskName\":\"X\",\"email\":\"bad\",\"equipmentSummary\":\"ok\",\"supportedCategories\":[]}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"deskName\":null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.deskName").exists());

        // Empty PATCH {} is a valid no-op
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deskName").value("Media Lab Lending Desk"));

        // PATCH with [] clears tags while preserving omitted fields
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"supportedCategories\":[]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.supportedCategories", hasSize(0)))
                .andExpect(jsonPath("$.deskName").value("Media Lab Lending Desk"));
    }

    @Test
    void paginationSearchConflicts404AndFrameworkStatusesWork() throws Exception {
        long desk1 = createProfile("Desk One", "desk1@example.test", "Cameras and lenses", "[\"media\",\"camera\"]");
        long desk2 = createProfile("Desk Two", "desk2@example.test", "Audio recorders and mics", "[\"media\",\"audio\"]");
        long desk3 = createProfile("Desk Three", "desk3@example.test", "Toolkits and soldering", "[\"tools\"]");

        // Duplicate email -> 409
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deskName": "Duplicate Desk",
                                  "email": "DESK1@example.test",
                                  "equipmentSummary": "Duplicate email test",
                                  "supportedCategories": ["media"]
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.errors", anEmptyMap()));

        // Paginated profiles (page 0 size 2, page 1 size 2, out-of-range page 5 size 2)
        mockMvc.perform(get("/api/profiles").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].id").value(desk1))
                .andExpect(jsonPath("$.content[1].id").value(desk2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(false));

        mockMvc.perform(get("/api/profiles").param("page", "5").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(false))
                .andExpect(jsonPath("$.last").value(true));

        // Search profiles by tag paginated
        mockMvc.perform(get("/api/profiles/search").param("tag", "MEDIA").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));

        // Create listings under desk1 & desk2
        long cam1 = createListing("Camera CAM-014", "Mirrorless camera kit with battery and bag", "[\"camera\",\"media\"]", desk1);
        long cam2 = createListing("Camera CAM-015", "Cinema camera body with cage and battery", "[\"camera\"]", desk1);
        createListing("Mic MIC-001", "Shotgun microphone with boom pole and cable", "[\"audio\"]", desk2);

        // Search listings by tag camera
        mockMvc.perform(get("/api/listings/search").param("tag", "camera").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(cam1))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));

        // Find listings by owner (existing + empty owner + nonexistent owner -> 404)
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", desk1).param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[1].id").value(cam2))
                .andExpect(jsonPath("$.totalElements").value(2));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", desk3))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        mockMvc.perform(get("/api/listings/by-owner/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.errors", anEmptyMap()));

        mockMvc.perform(get("/api/listings/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        // 405 & 415 preserved
        mockMvc.perform(delete("/api/profiles/{id}", desk1))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405));

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("plain text"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415));
    }

    @Test
    void unexpectedExceptionTriggersSafe500CatchAll() throws Exception {
        mockMvc.perform(get("/api/test/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Internal server error"))
                .andExpect(jsonPath("$.path").value("/api/test/boom"))
                .andExpect(jsonPath("$.errors", anEmptyMap()));
    }

    private long createProfile(String name, String email, String summary, String tagsJson) throws Exception {
        String body = """
                {
                  "deskName": "%s",
                  "email": "%s",
                  "equipmentSummary": "%s",
                  "supportedCategories": %s
                }
                """.formatted(name, email, summary, tagsJson);
        MvcResult result = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private long createListing(String assetName, String description, String tagsJson, long ownerId) throws Exception {
        String body = """
                {
                  "assetName": "%s",
                  "description": "%s",
                  "equipmentCategories": %s,
                  "ownerId": %d
                }
                """.formatted(assetName, description, tagsJson, ownerId);
        MvcResult result = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
}
