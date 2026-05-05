package com.course.selection;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlConfig;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql(scripts = {"/test-schema.sql", "/test-data.sql"})
@SqlConfig(encoding = "UTF-8")
class CourseSelectionFlowTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void studentCanSelectAvailableCourseAndDropIt() throws Exception {
        String token = login("202400101001", "Sztu@101001");

        mockMvc.perform(post("/api/student/offerings/3/select").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        String body = mockMvc.perform(get("/api/student/selections").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CS330")))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        JsonNode rows = objectMapper.readTree(body).get("data");
        long selectionId = 0;
        for (JsonNode row : rows) {
            if ("CS330".equals(row.get("courseCode").asText())) {
                selectionId = row.get("selectionId").asLong();
            }
        }

        mockMvc.perform(delete("/api/student/selections/" + selectionId).header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void studentCanSearchOfferingsWithDynamicSql() throws Exception {
        String token = login("202400101001", "Sztu@101001");

        mockMvc.perform(get("/api/student/offerings")
                        .param("courseName", "数据")
                        .param("teacherName", "老师")
                        .param("courseType", "专业必修")
                        .param("semester", "2025-2026-2")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CS301")));
    }

    @Test
    void duplicateSelectionIsRejected() throws Exception {
        String token = login("202400101001", "Sztu@101001");

        mockMvc.perform(post("/api/student/offerings/1/select").header("Authorization", bearer(token)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("不能重复选择同一门课"));
    }

    @Test
    void fullOfferingIsRejected() throws Exception {
        String token = login("202400101001", "Sztu@101001");

        mockMvc.perform(post("/api/student/offerings/2/select").header("Authorization", bearer(token)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("课程人数已满"));
    }

    @Test
    void teacherCanGradeOwnRoster() throws Exception {
        String token = login("00001", "Sztu@000001");

        mockMvc.perform(put("/api/teacher/selections/1/grade")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"score\":92.5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(get("/api/teacher/offerings/1/roster").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("92.50")));
    }

    @Test
    void studentCannotAccessAdminApis() throws Exception {
        String token = login("202400101001", "Sztu@101001");

        mockMvc.perform(get("/api/admin/courses").header("Authorization", bearer(token)))
                .andExpect(status().isForbidden());
    }

    private String login(String username, String password) throws Exception {
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").exists())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("data").get("token").asText();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
