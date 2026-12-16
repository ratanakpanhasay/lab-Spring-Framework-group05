package edu.itc.shop.web;

import java.util.List;

import edu.itc.shop.service.ProductService;
import edu.itc.shop.service.ProductNotFoundException;
import edu.itc.shop.web.dto.ProductDto;
import edu.itc.shop.security.SecurityConfig;
import edu.itc.shop.security.JwtFilter;
import edu.itc.shop.security.JwtService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.*;

@WebMvcTest(ProductController.class)
@Import({SecurityConfig.class, JwtFilter.class})
class ProductControllerTest {

    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    ProductService service;

    @MockitoBean
    JwtService jwt;

    @Test
    @WithMockUser
    void listReturnsProducts() {
        given(service.search(null)).willReturn(List.of(
            new ProductDto(
                1L, "KB-01", "Mechanical Keyboard", 4990, 5
            )
        ));

        assertThat(mvc.get().uri("/api/products"))
            .hasStatusOk()
            .hasContentType(MediaType.APPLICATION_JSON)
            .bodyJson()
            .extractingPath("$[0].name")
            .isEqualTo("Mechanical Keyboard");
    }

    @Test
    @WithMockUser
    void productNotFound() {
        given(service.get(999L))
            .willThrow(new ProductNotFoundException(999L));

        assertThat(mvc.get().uri("/api/products/999"))
            .hasStatus(HttpStatus.NOT_FOUND)
            .hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createWithBlankNameIs400() {
        assertThat(mvc.post().uri("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"sku": "KB-01", "name": ""}
                    """))
            .hasStatus(HttpStatus.BAD_REQUEST)
            .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
            .bodyJson()
            .extractingPath("$.errors[0].field")
            .isEqualTo("name");

        then(service).shouldHaveNoInteractions();
    }

    @Test
    @WithMockUser
    void createAsNormalUserIs403() {
        assertThat(mvc.post().uri("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"sku": "KB-01", "name": ""}
                    """))
            .hasStatus(HttpStatus.FORBIDDEN);

        then(service).shouldHaveNoInteractions();
    }

    @Test
    void requestWithoutUserIs401() {
        assertThat(mvc.get().uri("/api/products"))
            .hasStatus(HttpStatus.UNAUTHORIZED);

        then(service).shouldHaveNoInteractions();
    }
}