package edu.itc.shop.domain;

import java.math.BigDecimal;
import java.util.Currency;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Money")
class MoneyTest {

    @Test
    @DisplayName("of() keeps scale 2")
    void ofKeepsScale() {
        Money money = Money.of("10.00");
        assertEquals(2, money.amount().scale());
        assertEquals(new BigDecimal("10.00"), money.amount());
    }

    @Test
    @DisplayName("plus() adds two amounts in the same currency")
    void plusAddsSameCurrencyAmounts() {
        Money sum = Money.of("10.00").plus(Money.of("2.50"));
        assertEquals(Money.of("12.50"), sum);
    }

    @Test
    @DisplayName("times(3) multiplies the amount")
    void timesMultipliesAmount() {
        Money total = Money.of("10.50").times(3);
        assertEquals(Money.of("31.50"), total);
    }

    @Test
    @DisplayName("negative amount is rejected with IllegalArgumentException")
    void negativeAmountIsRejected() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> Money.of("-1.00")
        );
        assertTrue(ex.getMessage().contains("negative"));
    }

    @Test
    @DisplayName("adding two different currencies throws IllegalArgumentException")
    void addingDifferentCurrenciesThrows() {
        Money eur = Money.of("10.00");
        Money usd = new Money(new BigDecimal("5.00"), Currency.getInstance("USD"));

        assertThrows(IllegalArgumentException.class, () -> eur.plus(usd));
    }

    @Nested
    @DisplayName("rounding")
    class Rounding {

        @Test
        @DisplayName("10.005 rounds half-up to 10.01")
        void roundsHalfUpToTwoDecimals() {
            assertEquals(Money.of("10.01"), Money.of("10.005"));
        }

        @Test
        @DisplayName("15 % off 100.00 gives 85.00")
        void percentOffAppliesDiscount() {
            Money discounted = Money.of("100.00").percentOff(Percent.of(15));
            assertEquals(Money.of("85.00"), discounted);
        }
    }
}
