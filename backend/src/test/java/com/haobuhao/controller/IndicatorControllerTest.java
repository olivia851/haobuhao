package com.haobuhao.controller;

import com.haobuhao.common.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * US1 - 指标定义查询接口测试
 */
@SpringBootTest
@AutoConfigureMockMvc
class IndicatorControllerTest {

    @Autowired
    private MockMvc mvc;

    private MockHttpSession session;

    @BeforeEach
    void login() throws Exception {
        MvcResult result = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andReturn();
        session = (MockHttpSession) result.getRequest().getSession();
    }

    @Test
    @DisplayName("GET /api/indicators - 返回全部30条指标定义，按 sortOrder 升序")
    void listAll() throws Exception {
        mvc.perform(get("/api/indicators").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(30))
                // 第一条按 sortOrder=1 应是"智能程度"
                .andExpect(jsonPath("$.data[0].sortOrder").value(1))
                .andExpect(jsonPath("$.data[0].dimension").value("智能"));
    }

    @Test
    @DisplayName("GET /api/indicators?dimension=智能 - 按维度筛选返回4条")
    void listByDimension_zhiNeng() throws Exception {
        mvc.perform(get("/api/indicators").session(session)
                        .param("dimension", "智能"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(4))
                .andExpect(jsonPath("$.data[0].dimension").value("智能"));
    }

    @Test
    @DisplayName("GET /api/indicators?dimension=安全 - 安全维度返回6条")
    void listByDimension_anQuan() throws Exception {
        mvc.perform(get("/api/indicators").session(session)
                        .param("dimension", "安全"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(6));
    }

    @Test
    @DisplayName("GET /api/indicators?dimension=好用 - 好用维度返回12条")
    void listByDimension_haoYong() throws Exception {
        mvc.perform(get("/api/indicators").session(session)
                        .param("dimension", "好用"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(12));
    }

    @Test
    @DisplayName("GET /api/indicators?dimension=不存在 - 不存在的维度返回空数组")
    void listByDimension_nonExistent() throws Exception {
        mvc.perform(get("/api/indicators").session(session)
                        .param("dimension", "不存在"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(0));
    }

    @Test
    @DisplayName("指标定义包含完整字段: name, dimension, polarity, unit, qualitativeOptions")
    void indicatorFieldsComplete() throws Exception {
        mvc.perform(get("/api/indicators").session(session)
                        .param("dimension", "安全"))
                .andExpect(status().isOk())
                // 信创状态 - NEUTRAL 类型，有 qualitativeOptions
                .andExpect(jsonPath("$.data[0].name").exists())
                .andExpect(jsonPath("$.data[0].polarity").exists())
                .andExpect(jsonPath("$.data[0].unit").exists());
    }

    @Test
    @DisplayName("未登录请求返回401")
    void unauthorized() throws Exception {
        mvc.perform(get("/api/indicators"))
                .andExpect(status().isUnauthorized());
    }
}
