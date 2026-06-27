package karebs.backend.devsbank.modules.exchange.service;


import karebs.backend.devsbank.modules.exchange.dto.ExchangeResultResponse;
import karebs.backend.devsbank.modules.exchange.strategy.ApiConversionStrategy;
import karebs.backend.devsbank.modules.exchange.strategy.FallbackConversionStrategy;
import karebs.backend.devsbank.shareds.enums.RateSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExchangeService {

    private final ApiConversionStrategy apiStrategy;
    private final FallbackConversionStrategy fallbackStrategy;

    public ExchangeResultResponse convert(String sourceCurrency, String targetCurrency, BigDecimal amount) {
        if (sourceCurrency.equalsIgnoreCase(targetCurrency)) {
            throw new IllegalArgumentException("Source and target currency must be different");
        }

        BigDecimal rate;
        RateSource source;

        if (apiStrategy.isAvailable()) {
            try {
                rate = apiStrategy.getRate(sourceCurrency, targetCurrency);
                source = RateSource.API;
                log.info("Rate obtained from API: {} {}/{}", rate, sourceCurrency, targetCurrency);
            } catch (Exception e) {
                log.warn("API failed, switching to fallback");
                rate = fallbackStrategy.getRate(sourceCurrency, targetCurrency);
                source = RateSource.FALLBACK;
            }
        } else {
            rate = fallbackStrategy.getRate(sourceCurrency, targetCurrency);
            source = RateSource.FALLBACK;
            log.warn("Using fallback rate: {} {}/{}", rate, sourceCurrency, targetCurrency);
        }

        BigDecimal convertedAmount = amount.multiply(rate).setScale(4, RoundingMode.HALF_UP);

        return new ExchangeResultResponse(convertedAmount, rate, source);
    }
}