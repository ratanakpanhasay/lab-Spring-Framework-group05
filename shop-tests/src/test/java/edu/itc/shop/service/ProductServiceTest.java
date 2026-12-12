package edu.itc.shop.service;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.Product;
import edu.itc.shop.repository.ProductRepository;
import edu.itc.shop.web.dto.CreateProduct;
import edu.itc.shop.web.dto.ProductDto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static edu.itc.shop.testing.ProductBuilder.aProduct;
import static edu.itc.shop.testing.Products.keyboard;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    private static final Instant CREATED_AT = Instant.parse("2026-01-15T09:30:00Z");
    private static final Clock CLOCK = Clock.fixed(CREATED_AT, ZoneOffset.UTC);

    @Mock
    private ProductRepository repo;

    @Mock
    private PriceClient prices;

    @Captor
    private ArgumentCaptor<Product> savedProduct;

    private ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService(repo, prices, CLOCK);
    }

    @Test
    void createsProductWithQuotedPriceAndFixedTimestamp() {
        Product keyboard = keyboard();
        when(prices.currentPrice("KB-01")).thenReturn(Money.of("49.90"));
        when(repo.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProductDto result = service.create(new CreateProduct(keyboard.sku(), keyboard.name()));

        InOrder order = inOrder(prices, repo);
        order.verify(prices).currentPrice("KB-01");
        order.verify(repo).save(savedProduct.capture());

        Product saved = savedProduct.getValue();
        assertEquals("KB-01", saved.sku());
        assertEquals(4990, saved.priceCents());
        assertEquals(CREATED_AT, saved.createdAt());
        assertEquals(4990, result.priceCents());
    }

    @Test
    void propagatesPriceFailureWithoutSavingProduct() {
        Product keyboard = keyboard();
        PriceUnavailableException failure = new PriceUnavailableException("503");
        when(prices.currentPrice("KB-01")).thenThrow(failure);

        PriceUnavailableException thrown = assertThrows(PriceUnavailableException.class,
                () -> service.create(new CreateProduct(keyboard.sku(), keyboard.name())));

        assertSame(failure, thrown);
        verify(repo, never()).save(any(Product.class));
    }

    @Test
    void reportsMissingProductById() {
        when(repo.findById(42L)).thenReturn(Optional.empty());

        ProductNotFoundException thrown = assertThrows(ProductNotFoundException.class,
                () -> service.get(42L));

        assertEquals("Product 42 not found", thrown.getMessage());
    }

    @Test
    void rejectsRestockThatWouldRemoveMoreThanAvailable() {
        Product product = aProduct().withStock(5).build();
        when(repo.findById(1L)).thenReturn(Optional.of(product));

        assertThrows(InsufficientStockException.class, () -> service.restock(1L, -10));

        assertEquals(5, product.stock());
        verify(repo).findById(1L);
        verifyNoMoreInteractions(repo);
        verifyNoInteractions(prices);
    }
}
