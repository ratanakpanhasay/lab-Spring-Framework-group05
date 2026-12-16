
package edu.itc.shop.service;

import edu.itc.shop.domain.Money;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.client.MockRestServiceServer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@RestClientTest(PriceClient.class)
@TestPropertySource(properties = "shop.price-api.base-url=")
class PriceClientTest {

    @Autowired
    PriceClient client;

    @Autowired
    MockRestServiceServer server;

    @Test
    void parsesPriceFromSuccessfulResponse() {
        // Arrange: Mock HTTP 200
        server.expect(requestTo("/prices/KB-01"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                    {
                        "sku": "KB-01",
                        "amount": "49.90",
                        "currency": "EUR"
                    }
                    """, MediaType.APPLICATION_JSON));

        // Act
        Money result = client.currentPrice("KB-01");

        // Assert
        assertThat(result).isEqualTo(Money.of("49.90"));

        server.verify();
    }

    @Test
    void serverErrorThrowsPriceUnavailableException() {
        // Arrange: Mock HTTP 500
        server.expect(requestTo("/prices/KB-01"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());

        // Act and Assert
        assertThatThrownBy(() -> client.currentPrice("KB-01"))
                .isInstanceOf(PriceUnavailableException.class)
                .hasMessageContaining("500");

        server.verify();
    }
}
