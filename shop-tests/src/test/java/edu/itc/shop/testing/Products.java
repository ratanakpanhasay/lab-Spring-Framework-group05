package edu.itc.shop.testing;

import edu.itc.shop.domain.Product;

import static edu.itc.shop.testing.ProductBuilder.aProduct;

public final class Products {
    private Products() {
    }

    public static Product keyboard() {
        return aProduct()
                .withSku("KB-01")
                .withName("Keyboard")
                .withPriceCents(4990)
                .build();
    }

    public static Product soldOutMouse() {
        return aProduct()
                .withSku("MS-01")
                .withName("Mouse")
                .withPriceCents(1990)
                .withStock(0)
                .build();
    }
}
