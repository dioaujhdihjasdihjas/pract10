package com.example.flowershop;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties="spring.datasource.url=jdbc:h2:mem:pr6-http;DB_CLOSE_DELAY=-1")
@ActiveProfiles("http")
@AutoConfigureMockMvc
class HttpProfileTests {
    @Autowired MockMvc mvc;
    @Autowired Environment environment;

    @Test
    void httpCanBeEnabledByProfileWithoutEditingCode() throws Exception {
        assertThat(environment.getProperty("app.require-https",Boolean.class)).isFalse();
        assertThat(environment.getProperty("server.servlet.session.cookie.secure",Boolean.class)).isFalse();
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(header().doesNotExist("Location"));
        mvc.perform(get("/").secure(true)).andExpect(header().doesNotExist("Strict-Transport-Security"));
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
        mvc.perform(post("/api/auth/login").contentType("application/json")
                .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.accessToken").isNotEmpty());
    }
}
