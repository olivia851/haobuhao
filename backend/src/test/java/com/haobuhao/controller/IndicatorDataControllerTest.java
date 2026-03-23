package com.haobuhao.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * US1 - 指标数据录入接口测试 (CRUD + 校验)
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class IndicatorDataControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static MockHttpSession session;
    private static Long systemId;
    private static Long periodId;

    @BeforeAll
    static void setup(@Autowired MockMvc mvc) throws Exception {
        // 登录
        MvcResult loginResult = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andReturn();
        session = (MockHttpSession) loginResult.getRequest().getSession();

        // 创建测试系统
        MvcResult sysResult = mvc.perform(post("/api/systems")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"US1-TEST-SYS\",\"description\":\"US1测试\"}"))
                .andReturn();
        ObjectMapper om = new ObjectMapper();
        systemId = om.readTree(sysResult.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data").path("id").asLong();

        // 创建测试期次
        MvcResult periodResult = mvc.perform(post("/api/periods")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"US1-TEST-PERIOD\"}"))
                .andReturn();
        periodId = om.readTree(periodResult.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data").path("id").asLong();
    }

    // ========================================================================
    // POST /api/indicator-data - 保存数据
    // ========================================================================

    @Test
    @Order(1)
    @DisplayName("保存定量指标数据 - POSITIVE 类型")
    void saveQuantitativePositive() throws Exception {
        // 指标1: 智能程度 (POSITIVE, 单位: 个数)
        String json = """
                {
                  "systemId": %d,
                  "periodId": %d,
                  "items": [
                    {"indicatorId": 1, "actualValue": 15.5}
                  ]
                }
                """.formatted(systemId, periodId);

        mvc.perform(post("/api/indicator-data")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(2)
    @DisplayName("保存定量指标数据 - NEGATIVE 类型")
    void saveQuantitativeNegative() throws Exception {
        // 指标9: 代码重复率 (NEGATIVE)
        String json = """
                {
                  "systemId": %d,
                  "periodId": %d,
                  "items": [
                    {"indicatorId": 9, "actualValue": 12.5}
                  ]
                }
                """.formatted(systemId, periodId);

        mvc.perform(post("/api/indicator-data")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(3)
    @DisplayName("保存定性指标数据 - NEUTRAL 类型")
    void saveQualitativeNeutral() throws Exception {
        // 指标6: 各系统业务指标 (NEUTRAL, options: ["高","中","低"])
        String json = """
                {
                  "systemId": %d,
                  "periodId": %d,
                  "items": [
                    {"indicatorId": 6, "qualitativeValue": "高"}
                  ]
                }
                """.formatted(systemId, periodId);

        mvc.perform(post("/api/indicator-data")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(4)
    @DisplayName("批量保存多条指标数据")
    void saveBatch() throws Exception {
        String json = """
                {
                  "systemId": %d,
                  "periodId": %d,
                  "items": [
                    {"indicatorId": 2, "actualValue": 8},
                    {"indicatorId": 3, "actualValue": 1500},
                    {"indicatorId": 4, "actualValue": 0.85}
                  ]
                }
                """.formatted(systemId, periodId);

        mvc.perform(post("/api/indicator-data")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    // ========================================================================
    // GET /api/indicator-data - 查询数据
    // ========================================================================

    @Test
    @Order(5)
    @DisplayName("查询已保存数据 - 包含定义元数据")
    void getDataWithMetadata() throws Exception {
        MvcResult result = mvc.perform(get("/api/indicator-data")
                        .session(session)
                        .param("systemId", systemId.toString())
                        .param("periodId", periodId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andReturn();

        JsonNode data = objectMapper.readTree(
                result.getResponse().getContentAsString(StandardCharsets.UTF_8)).path("data");

        // 应有至少 6 条 (order 1-4 中保存了 1+1+1+3=6 条)
        assertTrue(data.size() >= 6, "应返回至少6条数据, 实际: " + data.size());

        // 验证返回数据包含指标定义元信息
        boolean foundEnriched = false;
        for (JsonNode item : data) {
            if (item.path("indicatorId").asLong() == 1) {
                assertEquals("智能程度（智能体应用）", item.path("indicatorName").asText());
                assertEquals("智能", item.path("dimension").asText());
                assertEquals("POSITIVE", item.path("polarity").asText());
                assertEquals("个数", item.path("unit").asText());
                assertEquals(15.5, item.path("actualValue").asDouble(), 0.001);
                foundEnriched = true;
                break;
            }
        }
        assertTrue(foundEnriched, "应包含指标1的完整元数据");
    }

    @Test
    @Order(6)
    @DisplayName("查询定性指标数据包含 qualitativeValue")
    void getQualitativeData() throws Exception {
        MvcResult result = mvc.perform(get("/api/indicator-data")
                        .session(session)
                        .param("systemId", systemId.toString())
                        .param("periodId", periodId.toString()))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode data = objectMapper.readTree(
                result.getResponse().getContentAsString(StandardCharsets.UTF_8)).path("data");

        boolean foundQual = false;
        for (JsonNode item : data) {
            if (item.path("indicatorId").asLong() == 6) {
                assertEquals("高", item.path("qualitativeValue").asText());
                assertEquals("NEUTRAL", item.path("polarity").asText());
                foundQual = true;
                break;
            }
        }
        assertTrue(foundQual, "应包含指标6的定性数据");
    }

    // ========================================================================
    // Upsert 逻辑
    // ========================================================================

    @Test
    @Order(7)
    @DisplayName("Upsert - 重复提交同指标更新而非插入")
    void upsertUpdatesExisting() throws Exception {
        // 更新指标1的值: 15.5 -> 20.0
        String json = """
                {
                  "systemId": %d,
                  "periodId": %d,
                  "items": [
                    {"indicatorId": 1, "actualValue": 20.0}
                  ]
                }
                """.formatted(systemId, periodId);

        mvc.perform(post("/api/indicator-data")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());

        // 查询验证值已更新，且总数没有增加
        MvcResult result = mvc.perform(get("/api/indicator-data")
                        .session(session)
                        .param("systemId", systemId.toString())
                        .param("periodId", periodId.toString()))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode data = objectMapper.readTree(
                result.getResponse().getContentAsString(StandardCharsets.UTF_8)).path("data");

        // 指标1应该只有1条记录，值为20.0
        long count = 0;
        for (JsonNode item : data) {
            if (item.path("indicatorId").asLong() == 1) {
                assertEquals(20.0, item.path("actualValue").asDouble(), 0.001);
                count++;
            }
        }
        assertEquals(1, count, "同指标不应重复插入");
    }

    @Test
    @Order(8)
    @DisplayName("查询无数据的系统/期次返回空数组")
    void getEmptyData() throws Exception {
        mvc.perform(get("/api/indicator-data")
                        .session(session)
                        .param("systemId", "99999")
                        .param("periodId", "99999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(0));
    }

    // ========================================================================
    // 校验失败场景
    // ========================================================================

    @Test
    @Order(10)
    @DisplayName("校验: systemId 为空返回 400")
    void validationNullSystemId() throws Exception {
        mvc.perform(post("/api/indicator-data")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"periodId\":1,\"items\":[{\"indicatorId\":1,\"actualValue\":10}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @Order(11)
    @DisplayName("校验: items 为空列表返回 400")
    void validationEmptyItems() throws Exception {
        String json = """
                {"systemId": %d, "periodId": %d, "items": []}
                """.formatted(systemId, periodId);

        mvc.perform(post("/api/indicator-data")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("指标数据不能为空"));
    }

    @Test
    @Order(12)
    @DisplayName("校验: 不存在的指标ID返回 400")
    void validationNonExistentIndicator() throws Exception {
        String json = """
                {
                  "systemId": %d,
                  "periodId": %d,
                  "items": [{"indicatorId": 99999, "actualValue": 10}]
                }
                """.formatted(systemId, periodId);

        mvc.perform(post("/api/indicator-data")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @Order(13)
    @DisplayName("校验: 定量指标缺少 actualValue 返回 400")
    void validationMissingActualValue() throws Exception {
        // 指标1是POSITIVE类型，需要actualValue
        String json = """
                {
                  "systemId": %d,
                  "periodId": %d,
                  "items": [{"indicatorId": 1}]
                }
                """.formatted(systemId, periodId);

        mvc.perform(post("/api/indicator-data")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @Order(14)
    @DisplayName("校验: 定性指标缺少 qualitativeValue 返回 400")
    void validationMissingQualitativeValue() throws Exception {
        // 指标6是NEUTRAL类型，需要qualitativeValue
        String json = """
                {
                  "systemId": %d,
                  "periodId": %d,
                  "items": [{"indicatorId": 6}]
                }
                """.formatted(systemId, periodId);

        mvc.perform(post("/api/indicator-data")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @Order(15)
    @DisplayName("保存数据后触发得分计算 - 可通过雷达图API验证")
    void saveTriggersScoreCalculation() throws Exception {
        // 先查雷达图确认有得分
        mvc.perform(get("/api/scores/radar")
                        .session(session)
                        .param("systemId", systemId.toString())
                        .param("periodId", periodId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.totalScore").exists());
    }
}
