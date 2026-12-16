package br.com.desafio.gestaoeventos.event.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.TimeZone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EventControllerIntegrationTest {

    static {
        TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo"));
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.update("DELETE FROM events");
    }

    @Test
    void createsUpdatesListsAndSoftDeletesAnEvent() throws Exception {
        String createdBody = mockMvc.perform(post("/api/events")
                        .header("Origin", "http://localhost:4200")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventJson("Oficina de arquitetura", "Revisão do desenho", "Auditório 2")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"))
                .andExpect(header().string("Location", org.hamcrest.Matchers.containsString("/api/events/")))
                .andExpect(jsonPath("$.title").value("Oficina de arquitetura"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.version").value(0))
                .andReturn()
                .getResponse()
                .getContentAsString();

        long id = Long.parseLong(com.jayway.jsonpath.JsonPath.read(createdBody, "$.id").toString());

        mockMvc.perform(get("/api/events/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location").value("Auditório 2"));

        mockMvc.perform(put("/api/events/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson("Palestra de encerramento", "Agenda final", "Auditório 1", 0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Palestra de encerramento"))
                .andExpect(jsonPath("$.version").value(1));

        mockMvc.perform(put("/api/events/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson("Tentativa antiga", "Agenda final", "Auditório 1", 0)))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/events").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(id));

        mockMvc.perform(delete("/api/events/{id}", id))
                .andExpect(status().isNoContent());

        Boolean deleted = jdbcTemplate.queryForObject(
                "SELECT deleted FROM events WHERE id = ?",
                Boolean.class,
                id);
        LocalDateTime deletedAt = jdbcTemplate.queryForObject(
                "SELECT deleted_at FROM events WHERE id = ?",
                LocalDateTime.class,
                id);
        assertThat(deleted).isTrue();
        assertThat(deletedAt).isNotNull();

        mockMvc.perform(get("/api/events/{id}", id))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
        mockMvc.perform(delete("/api/events/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidPayloadAndUnknownEvent() throws Exception {
        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": " ",
                                  "description": "Sem título válido",
                                  "eventDateTime": "2020-01-01T10:00:00",
                                  "location": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.errors[*].field", hasItem("title")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("eventDateTime")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("location")));

        mockMvc.perform(get("/api/events").param("page", "-1").param("size", "101"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/events/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Evento não encontrado"));
    }

    private static String eventJson(String title, String description, String location) {
        return """
                {
                  "title": "%s",
                  "description": "%s",
                  "eventDateTime": "%s",
                  "location": "%s"
                }
                """.formatted(title, description, futureDate(), location);
    }

    private static String updateJson(String title, String description, String location, long version) {
        return """
                {
                  "title": "%s",
                  "description": "%s",
                  "eventDateTime": "%s",
                  "location": "%s",
                  "version": %d
                }
                """.formatted(title, description, futureDate(), location, version);
    }

    private static LocalDateTime futureDate() {
        return LocalDateTime.now().plusDays(10).withSecond(0).withNano(0);
    }
}
