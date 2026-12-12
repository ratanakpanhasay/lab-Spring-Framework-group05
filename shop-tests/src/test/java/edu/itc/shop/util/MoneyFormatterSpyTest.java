package edu.itc.shop.util;

import java.util.Locale;

import edu.itc.shop.domain.Money;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MoneyFormatterSpyTest {
    @Spy
    private MoneyFormatter formatter = new MoneyFormatter(Locale.GERMANY);

    @Test
    void formatsGermanCurrencyAndOverridesZero() {
        assertEquals("49,90 €", formatter.format(Money.of("49.90")));

        doReturn("n/a").when(formatter).format(Money.ZERO);

        assertEquals("n/a", formatter.format(Money.ZERO));
        verify(formatter, times(2)).format(any());
    }
}
