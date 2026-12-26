package edu.sst.campusequipmentlending;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:lab2_test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class CampusEquipmentLendingApplicationTests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void lab2SampleAndCrudFlowsWork() throws Exception {
        // Empty lists return 200 []
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Create Media Lab Lending Desk
        String profilePayload = """
                {
                  "deskName": "Media Lab Lending Desk",
                  "email": "media-desk@example.test",
                  "equipmentSummary": "Camera and audio equipment",
                  "supportedCategories": ["media", "audio", "MEDIA"]
                }
                """;
        MvcResult profileRes = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profilePayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.deskName").value("Media Lab Lending Desk"))
                .andExpect(jsonPath("$.supportedCategories", hasSize(2)))
                .andReturn();
        long profileId = objectMapper.readTree(profileRes.getResponse().getContentAsString()).get("id").asLong();

        // Duplicate email -> 409
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profilePayload))
                .andExpect(status().isConflict());

        // Invalid input -> 400
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"deskName\":\"\",\"email\":\"bad\",\"equipmentSummary\":\"hi\",\"supportedCategories\":[]}"))
                .andExpect(status().isBadRequest());

        // Missing profile -> 404
        mockMvc.perform(get("/api/profiles/99999"))
                .andExpect(status().isNotFound());

        // Create Camera CAM-014
        String listingPayload = """
                {
                  "assetName": "Camera CAM-014",
                  "description": "Mirrorless camera kit with battery and bag",
                  "equipmentCategories": ["camera", "mirrorless"],
                  "ownerId": %d
                }
                """.formatted(profileId);
        MvcResult listingRes = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(listingPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.assetName").value("Camera CAM-014"))
                .andExpect(jsonPath("$.ownerId").value(profileId))
                .andReturn();
        long listingId = objectMapper.readTree(listingRes.getResponse().getContentAsString()).get("id").asLong();

        // Search mixed-case & no match
        mockMvc.perform(get("/api/profiles/search").param("tag", "MeDiA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/listings/search").param("tag", "CAMERA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/listings/search").param("tag", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // By owner (existing & unknown)
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/listings/by-owner/99999"))
                .andExpect(status().isNotFound());

        // PATCH preserves untouched fields, rejects explicit null for required fields
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"deskName\":\"Media Lab Desk 2\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deskName").value("Media Lab Desk 2"))
                .andExpect(jsonPath("$.email").value("media-desk@example.test"));

        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":null}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/listings/{id}", listingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"assetName\":\"Camera CAM-014 Pro\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assetName").value("Camera CAM-014 Pro"))
                .andExpect(jsonPath("$.description").value("Mirrorless camera kit with battery and bag"));

        // PUT replaces full editable state
        mockMvc.perform(put("/api/listings/{id}", listingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "assetName": "Camera CAM-015",
                                  "description": "Updated mirrorless camera kit",
                                  "equipmentCategories": ["camera"],
                                  "ownerId": %d
                                }
                                """.formatted(profileId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assetName").value("Camera CAM-015"))
                .andExpect(jsonPath("$.equipmentCategories", contains("camera")));
    }
}
