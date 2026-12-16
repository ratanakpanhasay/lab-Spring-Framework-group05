package edu.itc.shop.testing;

import java.util.concurrent.atomic.AtomicLong;

import edu.itc.shop.domain.Product;

public final class ProductBuilder {
    private static final AtomicLong SKU_SEQUENCE = new AtomicLong();

    private String sku;
    private String name = "Test product";
    private int priceCents = 1000;
    private int stock = 10;

    private ProductBuilder() {
    }

    public static ProductBuilder aProduct() {
        return new ProductBuilder();
    }

    public ProductBuilder withSku(String sku) {
        this.sku = sku;
        return this;
    }

    public ProductBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public ProductBuilder withPriceCents(int priceCents) {
        this.priceCents = priceCents;
        return this;
    }

    public ProductBuilder withStock(int stock) {
        this.stock = stock;
        return this;
    }

    public Product build() {
        String productSku = sku == null ? "TEST-" + SKU_SEQUENCE.incrementAndGet() : sku;
        return new Product(productSku, name, priceCents, stock);
    }
}
