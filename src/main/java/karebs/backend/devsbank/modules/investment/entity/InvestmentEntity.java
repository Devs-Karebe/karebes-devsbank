package karebs.backend.devsbank.modules.investment.entity;

import jakarta.persistence.*;

import karebs.backend.devsbank.modules.account.entity.AccountEntity;
import karebs.backend.devsbank.shareds.enums.OperationType;
import karebs.backend.devsbank.shareds.enums.RateSource;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "investment")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvestmentEntity {

    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private AccountEntity account;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OperationType typeOperation;

    @Column(name = "source_currency", nullable = false, length = 3)
    private String sourceCurrency;

    @Column(name = "target_currency", nullable = false, length = 3)
    private String targetCurrency;

    @Column(name = "source_value", nullable = false, precision = 15, scale = 4)
    private BigDecimal sourceValue;

    @Column(name = "target_value", nullable = false, precision = 15, scale = 4)
    private BigDecimal targetValue;

    @Column(name = "applied_rate", nullable = false, precision = 10, scale = 6)
    private BigDecimal appliedRate;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_rate", nullable = false, length = 10)
    private RateSource sourceRate;

    @Column(name = "held_on", nullable = false, updatable = false)
    private LocalDateTime heldOn;

    @PrePersist
    private void prePersist() {
        this.heldOn = LocalDateTime.now();
    }
}