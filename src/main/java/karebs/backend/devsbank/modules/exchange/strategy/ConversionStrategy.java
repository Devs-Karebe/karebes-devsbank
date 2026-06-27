package karebs.backend.devsbank.modules.exchange.strategy;

import java.math.BigDecimal;

public interface ConversionStrategy {
    BigDecimal getRate(String sourceCurrency, String targetCurrency);
    boolean isAvailable();
}