package edu.itc.shop.web;

import java.net.URI;
import java.util.List;

import edu.itc.shop.domain.Money;
import edu.itc.shop.security.JwtService;
import edu.itc.shop.service.PriceClient;
import edu.itc.shop.web.dto.CreateProduct;
import edu.itc.shop.web.dto.ProductDto;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
@ActiveProfiles("test")
class ProductApiIT {

    @Autowired
    TestRestTemplate rest;

    @Autowired
    JwtService jwt;

    @MockitoBean
    PriceClient prices;

    private HttpHeaders adminHeaders() {
        String token = jwt.issue("admin", List.of("ROLE_ADMIN"));
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    @Test
    void createThenGetProduct() {
        // Arrange
        when(prices.currentPrice("KB-01")).thenReturn(Money.of("49.90"));
        CreateProduct request = new CreateProduct("KB-01", "Mechanical Keyboard");
        HttpEntity<CreateProduct> entity = new HttpEntity<>(request, adminHeaders());

        // Act: POST a product
        ResponseEntity<ProductDto> created =
                rest.postForEntity("/api/products", entity, ProductDto.class);

        // Assert: created with a Location header
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        URI location = created.getHeaders().getLocation();
        assertThat(location).isNotNull();
        assertThat(created.getBody()).isNotNull();
        assertThat(created.getBody().name()).isEqualTo("Mechanical Keyboard");

        // Act: follow the Location with an authenticated GET
        ResponseEntity<ProductDto> fetched = rest.exchange(
                location, HttpMethod.GET,
                new HttpEntity<Void>(adminHeaders()), ProductDto.class);

        // Assert: same product returned
        assertThat(fetched.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(fetched.getBody()).isNotNull();
        assertThat(fetched.getBody().id()).isEqualTo(created.getBody().id());
        assertThat(fetched.getBody().name()).isEqualTo("Mechanical Keyboard");
    }

    @Test
    void unknownProductReturns404() {
        // Arrange and Act
        ResponseEntity<ProblemDetail> response = rest.exchange(
                "/api/products/999", HttpMethod.GET,
                new HttpEntity<Void>(adminHeaders()), ProblemDetail.class);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getDetail()).isEqualTo("Product 999 not found");
    }
}
