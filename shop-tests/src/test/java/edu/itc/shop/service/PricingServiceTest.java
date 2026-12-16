package edu.itc.shop.service;

import java.math.BigDecimal;
import java.util.List;

import edu.itc.shop.domain.Money;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("PricingService")
class PricingServiceTest {

    static TaxTable taxes;
    PricingService service;

    @BeforeAll
    static void loadTaxTable() {
        taxes = TaxTable.load("eu-2026");
    }

    @BeforeEach
    void setUp() {
        service = new PricingService(taxes);
    }

    @AfterEach
    void tearDown() {
        service = null;
    }

    @Test
    @DisplayName("gross() for DE adds 19 % VAT in EUR and produces 3 breakdown lines")
    void grossForGermanyChecksAmountCurrencyAndBreakdownSize() {
        Money net = Money.of("10.00");
        Money gross = service.gross(net, "DE");
        List<PriceLine> lines = service.breakdown(net, "DE");

        assertAll("gross",
                () -> assertEquals(new BigDecimal("11.90"), gross.amount()),
                () -> assertEquals(Money.EUR, gross.currency()),
                () -> assertEquals(3, lines.size())
        );
    }

    @Test
    @DisplayName("gross() for empty country adds no VAT")
    void grossForEmptyCountryAddsNoVat() {
        assertEquals(Money.of("10.00"), service.gross(Money.of("10.00"), ""));
    }

    @Test
    @DisplayName("breakdown() for FR returns net, VAT 20 %, and gross in order")
    void breakdownForFranceReturnsExpectedLines() {
        List<PriceLine> lines = service.breakdown(Money.of("100.00"), "FR");

        assertThat(lines)
                .extracting(PriceLine::label, PriceLine::amount)
                .containsExactly(
                        tuple("net", Money.of("100.00")),
                        tuple("VAT 20 %", Money.of("20.00")),
                        tuple("gross", Money.of("120.00"))
                );
    }

    @Nested
    @DisplayName("when country is unknown")
    class WhenCountryIsUnknown {

        @Test
        @DisplayName("throws IllegalArgumentException mentioning the unknown country code")
        void throwsWithUnknownCountryInMessage() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.gross(Money.of("10.00"), "XX")
            );
            assertTrue(ex.getMessage().contains("XX"));
        }
    }
}
