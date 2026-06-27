package karebs.backend.devsbank.exchange.service;


import karebs.backend.devsbank.modules.exchange.dto.ExchangeResultResponse;
import karebs.backend.devsbank.modules.exchange.service.ExchangeService;
import karebs.backend.devsbank.modules.exchange.strategy.ApiConversionStrategy;
import karebs.backend.devsbank.modules.exchange.strategy.FallbackConversionStrategy;
import karebs.backend.devsbank.shareds.enums.RateSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExchangeServiceTest {

    @Mock
    private ApiConversionStrategy apiStrategy;

    @Mock
    private FallbackConversionStrategy fallbackStrategy;

    @InjectMocks
    private ExchangeService exchangeService;

    // ----------------------------------------------------------------
    // convert()
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Should convert using API when available")
    void shouldConvertUsingApiWhenAvailable() {
        when(apiStrategy.isAvailable()).thenReturn(true);
        when(apiStrategy.getRate("BRL", "USD")).thenReturn(new BigDecimal("0.1932"));

        ExchangeResultResponse result = exchangeService.convert("BRL", "USD", new BigDecimal("500.00"));

        assertThat(result).isNotNull();
        assertThat(result.rateSource()).isEqualTo(RateSource.API);
        assertThat(result.appliedRate()).isEqualByComparingTo("0.1932");
        assertThat(result.convertedAmount()).isEqualByComparingTo("96.6000");
        verify(apiStrategy, times(1)).getRate("BRL", "USD");
        verify(fallbackStrategy, never()).getRate(any(), any());
    }

    @Test
    @DisplayName("Should use fallback when API is unavailable")
    void shouldUseFallbackWhenApiUnavailable() {
        when(apiStrategy.isAvailable()).thenReturn(false);
        when(fallbackStrategy.getRate("BRL", "USD")).thenReturn(new BigDecimal("0.1842"));

        ExchangeResultResponse result = exchangeService.convert("BRL", "USD", new BigDecimal("500.00"));

        assertThat(result).isNotNull();
        assertThat(result.rateSource()).isEqualTo(RateSource.FALLBACK);
        assertThat(result.appliedRate()).isEqualByComparingTo("0.1842");
        verify(fallbackStrategy, times(1)).getRate("BRL", "USD");
        verify(apiStrategy, never()).getRate(any(), any());
    }

    @Test
    @DisplayName("Should use fallback when API throws exception")
    void shouldUseFallbackWhenApiThrowsException() {
        when(apiStrategy.isAvailable()).thenReturn(true);
        when(apiStrategy.getRate("BRL", "USD")).thenThrow(new RuntimeException("API timeout"));
        when(fallbackStrategy.getRate("BRL", "USD")).thenReturn(new BigDecimal("0.1842"));

        ExchangeResultResponse result = exchangeService.convert("BRL", "USD", new BigDecimal("500.00"));

        assertThat(result.rateSource()).isEqualTo(RateSource.FALLBACK);
        verify(fallbackStrategy, times(1)).getRate("BRL", "USD");
    }

    @Test
    @DisplayName("Should throw when source and target currency are equal")
    void shouldThrowWhenCurrenciesAreEqual() {
        assertThatThrownBy(() -> exchangeService.convert("BRL", "BRL", new BigDecimal("500.00")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Source and target currency must be different");
    }
}