
package edu.itc.shop.repository;

import edu.itc.shop.domain.Product;
import edu.itc.shop.testing.Products;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
class ProductRepositoryPostgresIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:17-alpine");

    @Autowired
    ProductRepository repo;

    @Test
    void derivedQueryRunsOnRealPostgres() {
        // Arrange
        Product keyboard = Products.keyboard();
        repo.saveAndFlush(keyboard);

        // Act
        var results = repo.findByNameContainingIgnoreCase("KEYBOARD");

        // Assert
        assertThat(results)
                .extracting(Product::sku)
                .contains("KB-01");
    }


    @Test
    void postgresIlikeQueryFindsProductsIgnoringCase() {
        // Arrange
        Product keyboard = Products.keyboard();
        repo.saveAndFlush(keyboard);

        // Act: ILIKE is a PostgreSQL-specific operator
        var results = repo.searchByPattern("%keyboard%");

        // Assert
        assertThat(results)
                .extracting(Product::sku)
                .contains("KB-01");
    }

}
