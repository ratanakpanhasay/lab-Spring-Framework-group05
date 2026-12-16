package edu.itc.shop.security;

import java.util.List;

import edu.itc.shop.service.ProductService;
import io.jsonwebtoken.JwtException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import edu.itc.shop.web.ProductController;

import static org.mockito.BDDMockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;

@WebMvcTest(ProductController.class)
@Import({SecurityConfig.class, JwtFilter.class})
class JwtFilterTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ProductService service;

    @MockitoBean
    JwtService jwt;

    @Test
    void noTokenReturns401() throws Exception {
        mvc.perform(get("/api/products"))
            .andExpect(status().isUnauthorized());

        then(jwt).shouldHaveNoInteractions();
    }

    @Test
    void validTokenAuthenticatesUser() throws Exception {
        given(jwt.parse("good")).willReturn(
            new JwtClaims("alice", List.of("ROLE_USER"))
        );

        given(service.search(null)).willReturn(List.of());

        mvc.perform(get("/api/products")
                .header("Authorization", "Bearer good"))
            .andExpect(status().isOk())
            .andExpect(authenticated().withUsername("alice"));
    }

    @Test
    void expiredTokenReturns401() throws Exception {
        given(jwt.parse("old"))
            .willThrow(new JwtException("expired"));

        mvc.perform(get("/api/products")
                .header("Authorization", "Bearer old"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.detail").value("expired"));
    }
}