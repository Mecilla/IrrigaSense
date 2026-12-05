package org.ppke.itk.irrigasense;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Test void fieldCrud() throws Exception {
        String body = """
            {"farmId":1,"name":"Test Field","cropType":"Carrot","areaM2":100,"thresholdPct":30}
            """;
        String response = mvc.perform(post("/api/fields").with(httpBasic("farmer@example.com","demo1234"))
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Test Field"))
            .andReturn().getResponse().getContentAsString();
        long id = mapper.readTree(response).get("id").asLong();
        mvc.perform(get("/api/fields/{id}",id).with(httpBasic("farmer@example.com","demo1234")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.cropType").value("Carrot"));
        mvc.perform(put("/api/fields/{id}",id).with(httpBasic("farmer@example.com","demo1234"))
                .contentType(MediaType.APPLICATION_JSON).content(body.replace("Test Field","Updated Field")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Updated Field"));
        mvc.perform(delete("/api/fields/{id}",id).with(httpBasic("farmer@example.com","demo1234")))
            .andExpect(status().isNoContent());
        mvc.perform(get("/api/fields/{id}",id).with(httpBasic("farmer@example.com","demo1234")))
            .andExpect(status().isNotFound());
    }
    @Test void demoReadingTriggersRecommendation() throws Exception {
        mvc.perform(get("/api/fields/1/recommendation").with(httpBasic("farmer@example.com","demo1234")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("IRRIGATION_NEEDED"));
    }
    @Test void otherUsersFieldForbidden() throws Exception {
        mvc.perform(get("/api/fields/2").with(httpBasic("farmer@example.com","demo1234")))
            .andExpect(status().isForbidden());
    }
    @Test void anonymousAccessUnauthorized() throws Exception {
        mvc.perform(get("/api/fields")).andExpect(status().isUnauthorized());
    }
    @Test void adminRoleRequired() throws Exception {
        mvc.perform(get("/api/admin/users").with(httpBasic("farmer@example.com","demo1234")))
            .andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/users").with(httpBasic("admin@example.com","demo1234")))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].passwordHash").doesNotExist());
    }
    @Test void paginationAndOwnership() throws Exception {
        mvc.perform(get("/api/fields?page=0&limit=1&sort=name").with(httpBasic("farmer@example.com","demo1234")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(1))
            .andExpect(jsonPath("$.totalElements").value(1));
    }
    @Test void pdfEndpointReturnsPdf() throws Exception {
        mvc.perform(get("/api/fields/1/report.pdf").with(httpBasic("farmer@example.com","demo1234")))
            .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_PDF))
            .andExpect(header().string("Content-Disposition","attachment; filename=field-1.pdf"));
    }
    @Test void newMeasurementChangesRecommendation() throws Exception {
        mvc.perform(post("/api/fields/1/readings").with(httpBasic("farmer@example.com","demo1234"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                    {"sensorId":1,"moisturePct":50,"recordedAt":"2026-12-05T12:00:00Z"}
                    """))
            .andExpect(status().isCreated());
        mvc.perform(get("/api/fields/1/recommendation").with(httpBasic("farmer@example.com","demo1234")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("SUFFICIENT_MOISTURE"));
    }
}
