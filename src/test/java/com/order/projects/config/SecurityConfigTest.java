package com.order.projects.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.order.projects.controller.ProductController;
import com.order.projects.dto.request.ProductCreateRequest;
import com.order.projects.security.JwtAuthenticationFilter;
import com.order.projects.service.JwtService;
import com.order.projects.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserDetailsService userDetailsService;

    @MockitoBean
    private ProductService productService;

    private String validProductJson() throws Exception {
        ProductCreateRequest request = new ProductCreateRequest(
                "Widget", "A useful widget", new BigDecimal("9.99"), 10
        );
        return objectMapper.writeValueAsString(request);
    }

    @Test
    void createProduct_withoutAuthentication_isRejected() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType("application/json")
                        .content(validProductJson()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void createProduct_asRegularUser_isForbidden() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType("application/json")
                        .content(validProductJson()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createProduct_asAdmin_isAllowedThroughSecurity() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType("application/json")
                        .content(validProductJson()))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(roles = "USER")
    void deleteProduct_asRegularUser_isForbidden() throws Exception {
        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getProduct_asRegularUser_isAllowed() throws Exception {
        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk());
    }
}