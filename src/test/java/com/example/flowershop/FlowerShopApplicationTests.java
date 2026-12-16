package com.example.flowershop;

import com.example.flowershop.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"app.require-https=true", "server.port=10000"})
@AutoConfigureMockMvc
class FlowerShopApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;

    @Test
    void catalogAndHealthAreAvailable() throws Exception {
        mvc.perform(get("/").secure(true)).andExpect(status().isOk())
                .andExpect(content().string(containsString("FlowerShop")))
                .andExpect(content().string(containsString("Нежность")))
                .andExpect(header().string("Strict-Transport-Security", containsString("max-age=")));
        mvc.perform(get("/health")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/css/style.css").secure(true)).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs").secure(true)).andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"));
    }

    @Test
    void httpRedirectsToHttpsWithoutAffectingHttps() throws Exception {
        mvc.perform(get("/")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("https://localhost/"));
        mvc.perform(get("/api/products")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/").with(request -> { request.setServerPort(10000); return request; }))
                .andExpect(redirectedUrl("https://localhost:443/"));
        mvc.perform(get("/login").secure(true)).andExpect(status().isOk());
    }

    @Test
    void apiAndManagementRequireTheCorrectRoles() throws Exception {
        mvc.perform(get("/api/products").secure(true)).andExpect(status().isOk());
        mvc.perform(get("/api/users").secure(true)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/products").secure(true).contentType("application/json").content("{}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users").secure(true).header("Authorization", "Bearer "+token("manager","manager123")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/users").secure(true).header("Authorization", "Bearer "+token("admin","admin123")))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].password").doesNotExist());
        mvc.perform(get("/manager/products").secure(true).with(user("shopper").roles("USER")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/manager/products").secure(true).with(user("manager").roles("MANAGER")))
                .andExpect(status().isOk());
        mvc.perform(get("/manager/products/new").secure(true).with(user("manager").roles("MANAGER")))
                .andExpect(status().isOk());
    }

    @Test
    void registrationLoginCartAndCheckoutStillWork() throws Exception {
        mvc.perform(post("/register").secure(true).with(csrf())
                        .param("username", "test-shopper").param("email", "shopper@example.test")
                        .param("password", "test-password-123")
                        .param("roles[0].name", "ROLE_ADMIN"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login?registered"));
        assertThat(users.findByUsername("test-shopper").orElseThrow().getRoles())
                .extracting(role -> role.getName()).containsExactly("ROLE_USER");

        MockHttpSession session = (MockHttpSession) mvc.perform(post("/login").secure(true).with(csrf())
                        .param("username", "test-shopper").param("password", "test-password-123"))
                .andExpect(authenticated().withUsername("test-shopper"))
                .andReturn().getRequest().getSession(false);
        mvc.perform(post("/cart/add/1").secure(true).session(session).with(csrf()).param("quantity", "1"))
                .andExpect(redirectedUrl("/cart"));
        String cartHtml = mvc.perform(get("/cart").secure(true).session(session)).andExpect(status().isOk())
                .andExpect(content().string(containsString("2490.00")))
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        var removeUrl = java.util.regex.Pattern.compile("/cart/remove/[0-9]+").matcher(cartHtml);
        assertThat(removeUrl.find()).isTrue();
        mvc.perform(post(removeUrl.group()).secure(true).with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(post(removeUrl.group()).secure(true).session(session).with(csrf()))
                .andExpect(redirectedUrl("/cart"));
        mvc.perform(get("/cart").secure(true).session(session))
                .andExpect(content().string(containsString("Ваша корзина пуста")));
        mvc.perform(post("/cart/add/1").secure(true).session(session).with(csrf()).param("quantity", "1"))
                .andExpect(redirectedUrl("/cart"));
        mvc.perform(post("/orders/checkout").secure(true).session(session).with(csrf()))
                .andExpect(redirectedUrl("/orders"));
        mvc.perform(get("/orders").secure(true).session(session)).andExpect(status().isOk())
                .andExpect(content().string(containsString("2490.00")));
        mvc.perform(get("/cart").secure(true).session(session)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Ваша корзина пуста")));
        mvc.perform(post("/cart/add/1").secure(true).session(session).param("quantity", "1"))
                .andExpect(status().isForbidden());
    }

    private String token(String username, String password) throws Exception {
        String body=mvc.perform(post("/api/auth/login").secure(true).contentType("application/json")
                        .content("{\"username\":\""+username+"\",\"password\":\""+password+"\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.parse(body).read("$.accessToken",String.class);
    }
}
