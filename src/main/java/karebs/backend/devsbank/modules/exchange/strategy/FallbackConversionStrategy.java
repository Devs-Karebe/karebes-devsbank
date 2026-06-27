package karebs.backend.devsbank.modules.exchange.strategy;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class FallbackConversionStrategy implements ConversionStrategy {

    private static final Map<String, BigDecimal> RATES;

    static {
        Map<String, BigDecimal> rates = new HashMap<>();
        // BRL como base
        rates.put("BRL_USD", new BigDecimal("0.1842"));
        rates.put("BRL_EUR", new BigDecimal("0.1697"));
        rates.put("BRL_GBP", new BigDecimal("0.1452"));
        // Inversos
        rates.put("USD_BRL", new BigDecimal("5.4300"));
        rates.put("EUR_BRL", new BigDecimal("5.8900"));
        rates.put("GBP_BRL", new BigDecimal("6.8800"));
        // Cruzadas
        rates.put("USD_EUR", new BigDecimal("0.9200"));
        rates.put("EUR_USD", new BigDecimal("1.0870"));
        rates.put("USD_GBP", new BigDecimal("0.7880"));
        rates.put("GBP_USD", new BigDecimal("1.2690"));

        RATES = Collections.unmodifiableMap(rates);
    }

    @Override
    public BigDecimal getRate(String sourceCurrency, String targetCurrency) {
        String key = sourceCurrency + "_" + targetCurrency;
        BigDecimal rate = RATES.get(key);

        if (rate == null) {
            throw new RuntimeException("Currency pair not supported in fallback: " + key);
        }

        log.warn("Using fallback rate for {}: {}", key, rate);
        return rate;
    }

    @Override
    public boolean isAvailable() {
        return true; // fallback sempre disponível
    }
}