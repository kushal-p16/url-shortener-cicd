package com.app;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasLength;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class UrlShortenerAppTest {

    @Autowired
    private MockMvc mockMvc;

    // Test 1: Home page should open successfully
    @Test
    void testHomePage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        org.hamcrest.Matchers.containsString("Team URL Shortener")));
    }

    // Test 2: Shorten API should return a 6-character code
    @Test
    void testShortenUrl() throws Exception {
        mockMvc.perform(post("/api/shorten")
                        .param("url", "https://www.google.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").exists())
                .andExpect(jsonPath("$.code", hasLength(6)))
                .andExpect(jsonPath("$.originalUrl")
                        .value("https://www.google.com"));
    }

    // Test 3: Short URL should redirect to original URL (302)
    @Test
    void testRedirectToOriginalUrl() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/shorten")
                        .param("url", "https://www.google.com"))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        String code = JsonPath.read(response, "$.code");

        mockMvc.perform(get("/" + code))
                .andExpect(status().isFound()) // 302
                .andExpect(redirectedUrl("https://www.google.com"));
    }

    // Test 4: Invalid code should return 404
    @Test
    void testInvalidCodeReturns404() throws Exception {
        mockMvc.perform(get("/invalid123"))
                .andExpect(status().isNotFound());
    }
}
