package karebs.backend.devsbank.modules.exchange.dto;


import karebs.backend.devsbank.shareds.enums.RateSource;

import java.math.BigDecimal;

public record ExchangeResultResponse(
        BigDecimal convertedAmount,
        BigDecimal appliedRate,
        RateSource rateSource
) {}