package karebs.backend.devsbank.modules.account.dto.response;


import karebs.backend.devsbank.modules.account.entity.AccountEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record CreateAccountResponse(
        UUID id,
        String name,
        BigDecimal accountBalance,
        String country,
        LocalDateTime createdAt
) {
    public static CreateAccountResponse from(AccountEntity entity) {
        return new CreateAccountResponse(
                entity.getId(),
                entity.getName(),
                entity.getAccountBalance(),
                entity.getCountry(),
                entity.getCreatedAt()
        );
    }
}