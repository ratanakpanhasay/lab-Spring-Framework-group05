package edu.itc.shop.service;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.Percent;
import edu.itc.shop.domain.Product;
import edu.itc.shop.domain.OrderStatus;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.Arguments;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class PricingRulesParamTest {

    static final TaxTable taxes = TaxTable.load("eu-2026");
    final PricingService pricing = new PricingService(taxes);

    @ParameterizedTest(name = "[{index}] {0} → {1} %")
    @CsvSource({
        "DE, 19",
        "FR, 20",
        "IE, 23",
        "'', 0"
    })
    void vatRatePerCountry(String country, int expectedRate) {
        assertEquals(expectedRate, taxes.rateFor(country));
    }

    @ParameterizedTest
    @NullSource
    void nullCountryIsRejected(String country) {
        IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class,
            () -> taxes.rateFor(country)
        );
        assertTrue(error.getMessage().contains("null"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"US", "GB", "XX"})
    void unknownCountryIsRejected(String country) {
        IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class,
            () -> pricing.gross(Money.of("10.00"), country)
        );
        assertTrue(error.getMessage().contains(country));
    }

    @ParameterizedTest
    @CsvFileSource(
        resources = "/fixtures/tax-rates.csv",
        numLinesToSkip = 1
    )
    void grossFromCsvFile(String net, String country, String gross) {
        Money result = pricing.gross(Money.of(net), country);
        assertEquals(Money.of(gross), result);
    }

    @ParameterizedTest
    @MethodSource("discountCases")
    void discountIsApplied(Money net, Percent off, Money expected) {
        assertEquals(expected, pricing.discounted(net, off));
    }

    static Stream<Arguments> discountCases() {
        return Stream.of(
            arguments(Money.of("100.00"), Percent.of(0), Money.of("100.00")),
            arguments(Money.of("100.00"), Percent.of(15), Money.of("85.00")),
            arguments(Money.of("0.01"), Percent.of(50), Money.of("0.01")),
            arguments(Money.of("100.00"), Percent.of(100), Money.of("0.00")),
            arguments(Money.of("10.00"), Percent.of(33), Money.of("6.70"))
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void blankSkuIsRejected(String sku) {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Product(sku, "Name", 100)
        );
    }

    @ParameterizedTest
    @EnumSource(
        value = OrderStatus.class,
        names = {"PAID", "SHIPPED", "CANCELLED"}
    )
    void closedStatusesAreNotEditable(OrderStatus status) {
        assertFalse(status.isEditable());
    }

    @ParameterizedTest
    @EnumSource(
        value = OrderStatus.class,
        names = {"PAID", "SHIPPED", "CANCELLED"},
        mode = EnumSource.Mode.EXCLUDE
    )
    void openStatusesAreEditable(OrderStatus status) {
        assertTrue(status.isEditable());
    }
}
