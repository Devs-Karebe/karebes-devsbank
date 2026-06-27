package karebs.backend.devsbank.modules.investment.dto.response;


import karebs.backend.devsbank.modules.investment.entity.InvestmentEntity;
import karebs.backend.devsbank.shareds.enums.OperationType;
import karebs.backend.devsbank.shareds.enums.RateSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record CreateInvestmentResponse(
        UUID id,
        UUID accountId,
        OperationType operationType,
        String sourceCurrency,
        String targetCurrency,
        BigDecimal sourceValue,
        BigDecimal targetValue,
        BigDecimal appliedRate,
        RateSource rateSource,
        LocalDateTime heldOn
) {
    public static CreateInvestmentResponse from(InvestmentEntity entity) {
        return new CreateInvestmentResponse(
                entity.getId(),
                entity.getAccount().getId(),
                entity.getTypeOperation(),
                entity.getSourceCurrency(),
                entity.getTargetCurrency(),
                entity.getSourceValue(),
                entity.getTargetValue(),
                entity.getAppliedRate(),
                entity.getSourceRate(),
                entity.getHeldOn()
        );
    }
}