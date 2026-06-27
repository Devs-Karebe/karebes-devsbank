package karebs.backend.devsbank.investment.service;


import karebs.backend.devsbank.core.exceptions.ResourceNotFoundException;
import karebs.backend.devsbank.modules.account.entity.AccountEntity;
import karebs.backend.devsbank.modules.account.repository.AccountRepository;
import karebs.backend.devsbank.modules.account.service.AccountService;
import karebs.backend.devsbank.modules.exchange.dto.ExchangeResultResponse;
import karebs.backend.devsbank.modules.exchange.service.ExchangeService;
import karebs.backend.devsbank.modules.investment.dto.request.CreateInvestmentRequest;
import karebs.backend.devsbank.modules.investment.dto.response.CreateInvestmentResponse;
import karebs.backend.devsbank.modules.investment.entity.InvestmentEntity;
import karebs.backend.devsbank.modules.investment.repository.InvestmentRepository;
import karebs.backend.devsbank.modules.investment.service.InvestmentService;
import karebs.backend.devsbank.shareds.enums.OperationType;
import karebs.backend.devsbank.shareds.enums.RateSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvestmentServiceTest {

    @Mock
    private InvestmentRepository investmentRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountService accountService;

    @Mock
    private ExchangeService exchangeService;

    @InjectMocks
    private InvestmentService investmentService;

    private AccountEntity account;
    private UUID accountId;
    private ExchangeResultResponse exchangeResult;

    @BeforeEach
    void setUp() {
        accountId = UUID.randomUUID();
        account = AccountEntity.builder()
                .id(accountId)
                .name("Koryon Dev")
                .accountBalance(new BigDecimal("1500.00"))
                .country("Brasil")
                .createdAt(LocalDateTime.now())
                .build();

        exchangeResult = new ExchangeResultResponse(
                new BigDecimal("96.6000"),
                new BigDecimal("0.1932"),
                RateSource.API
        );
    }

    // ----------------------------------------------------------------
    // execute()
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Should execute investment successfully")
    void shouldExecuteInvestmentSuccessfully() {
        CreateInvestmentRequest request = new CreateInvestmentRequest(
                OperationType.INVESTMENT, "BRL", "USD", new BigDecimal("500.00"));

        InvestmentEntity saved = InvestmentEntity.builder()
                .id(UUID.randomUUID())
                .account(account)
                .typeOperation(OperationType.INVESTMENT)
                .sourceCurrency("BRL")
                .targetCurrency("USD")
                .sourceValue(new BigDecimal("500.00"))
                .targetValue(new BigDecimal("96.6000"))
                .appliedRate(new BigDecimal("0.1932"))
                .sourceRate(RateSource.API)
                .heldOn(LocalDateTime.now())
                .build();

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(exchangeService.convert("BRL", "USD", new BigDecimal("500.00"))).thenReturn(exchangeResult);
        when(investmentRepository.save(any(InvestmentEntity.class))).thenReturn(saved);

        CreateInvestmentResponse response = investmentService.execute(request, accountId);

        assertThat(response).isNotNull();
        assertThat(response.sourceCurrency()).isEqualTo("BRL");
        assertThat(response.targetCurrency()).isEqualTo("USD");
        assertThat(response.targetValue()).isEqualByComparingTo("96.6000");
        assertThat(response.rateSource()).isEqualTo(RateSource.API);
        verify(accountService, times(1)).debit(account, new BigDecimal("500.00"));
        verify(investmentRepository, times(1)).save(any(InvestmentEntity.class));
    }

    @Test
    @DisplayName("Should execute rescue (credit) successfully")
    void shouldExecuteRescueSuccessfully() {
        CreateInvestmentRequest request = new CreateInvestmentRequest(
                OperationType.REDEMPTION, "USD", "BRL", new BigDecimal("92.00"));

        InvestmentEntity saved = InvestmentEntity.builder()
                .id(UUID.randomUUID())
                .account(account)
                .typeOperation(OperationType.REDEMPTION)
                .sourceCurrency("USD")
                .targetCurrency("BRL")
                .sourceValue(new BigDecimal("92.00"))
                .targetValue(new BigDecimal("499.56"))
                .appliedRate(new BigDecimal("5.4300"))
                .sourceRate(RateSource.API)
                .heldOn(LocalDateTime.now())
                .build();

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(exchangeService.convert("USD", "BRL", new BigDecimal("92.00")))
                .thenReturn(new ExchangeResultResponse(
                        new BigDecimal("499.56"),
                        new BigDecimal("5.4300"),
                        RateSource.API));
        when(investmentRepository.save(any(InvestmentEntity.class))).thenReturn(saved);

        CreateInvestmentResponse response = investmentService.execute(request, accountId);

        assertThat(response.operationType()).isEqualTo(OperationType.REDEMPTION);
        verify(accountService, times(1)).credit(account, new BigDecimal("92.00"));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when account not found")
    void shouldThrowWhenAccountNotFound() {
        CreateInvestmentRequest request = new CreateInvestmentRequest(
                OperationType.INVESTMENT, "BRL", "USD", new BigDecimal("500.00"));

        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> investmentService.execute(request, accountId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(accountId.toString());
    }

    // ----------------------------------------------------------------
    // findAllByAccount()
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Should return empty list when account has no investments")
    void shouldReturnEmptyListWhenNoInvestments() {
        when(accountRepository.existsById(accountId)).thenReturn(true);
        when(investmentRepository.findByAccountId(accountId)).thenReturn(List.of());

        List<CreateInvestmentResponse> result = investmentService.findAllByAccount(accountId);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when account not found on list")
    void shouldThrowWhenAccountNotFoundOnList() {
        when(accountRepository.existsById(accountId)).thenReturn(false);

        assertThatThrownBy(() -> investmentService.findAllByAccount(accountId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ----------------------------------------------------------------
    // findById()
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Should throw ResourceNotFoundException when investment not found")
    void shouldThrowWhenInvestmentNotFound() {
        UUID investmentId = UUID.randomUUID();
        when(accountRepository.existsById(accountId)).thenReturn(true);
        when(investmentRepository.findById(investmentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> investmentService.findById(accountId, investmentId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(investmentId.toString());
    }
}