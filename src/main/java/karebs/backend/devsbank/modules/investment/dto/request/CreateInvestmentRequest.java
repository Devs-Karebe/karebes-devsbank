package karebs.backend.devsbank.modules.investment.dto.request;


import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import karebs.backend.devsbank.shareds.enums.OperationType;

import java.math.BigDecimal;

public record CreateInvestmentRequest(

        @NotNull(message = "Operation type is required")
        OperationType operationType,

        @NotBlank(message = "Source currency is required")
        @Size(min = 3, max = 3, message = "Source currency must be 3 characters")
        String sourceCurrency,

        @NotBlank(message = "Target currency is required")
        @Size(min = 3, max = 3, message = "Target currency must be 3 characters")
        String targetCurrency,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
        BigDecimal amount
) {}