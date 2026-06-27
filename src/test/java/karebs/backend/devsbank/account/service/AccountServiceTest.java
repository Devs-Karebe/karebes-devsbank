package karebs.backend.devsbank.account.service;

import karebs.backend.devsbank.core.exceptions.BusinessException;
import karebs.backend.devsbank.core.exceptions.ResourceNotFoundException;
import karebs.backend.devsbank.modules.account.dto.request.CreateAccountRequest;
import karebs.backend.devsbank.modules.account.dto.response.CreateAccountResponse;
import karebs.backend.devsbank.modules.account.entity.AccountEntity;
import karebs.backend.devsbank.modules.account.repository.AccountRepository;
import karebs.backend.devsbank.modules.account.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    private AccountEntity accountEntity;
    private UUID accountId;

    @BeforeEach
    void setUp() {
        accountId = UUID.randomUUID();
        accountEntity = AccountEntity.builder()
                .id(accountId)
                .name("Koryon Dev")
                .accountBalance(new BigDecimal("1500.00"))
                .country("Brasil")
                .createdAt(LocalDateTime.now())
                .build();
    }

    // ----------------------------------------------------------------
    // create()
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Should create account successfully")
    void shouldCreateAccountSuccessfully() {
        CreateAccountRequest request = new CreateAccountRequest(
                "Koryon Dev", new BigDecimal("1500.00"), "Brasil");

        when(accountRepository.save(any(AccountEntity.class))).thenReturn(accountEntity);

        CreateAccountResponse response = accountService.create(request);

        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("Koryon Dev");
        assertThat(response.accountBalance()).isEqualByComparingTo("1500.00");
        verify(accountRepository, times(1)).save(any(AccountEntity.class));
    }

    // ----------------------------------------------------------------
    // findById()
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Should return account when found by id")
    void shouldReturnAccountWhenFoundById() {
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(accountEntity));

        CreateAccountResponse response = accountService.findById(accountId);

        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("Koryon Dev");
        verify(accountRepository, times(1)).findById(accountId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when account not found")
    void shouldThrowWhenAccountNotFound() {
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.findById(accountId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(accountId.toString());
    }

    // ----------------------------------------------------------------
    // debit()
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Should debit amount successfully")
    void shouldDebitSuccessfully() {
        BigDecimal amount = new BigDecimal("500.00");

        accountService.debit(accountEntity, amount);

        assertThat(accountEntity.getAccountBalance()).isEqualByComparingTo("1000.00");
        verify(accountRepository, times(1)).save(accountEntity);
    }

    @Test
    @DisplayName("Should throw BusinessException when insufficient balance")
    void shouldThrowWhenInsufficientBalance() {
        BigDecimal amount = new BigDecimal("2000.00");

        assertThatThrownBy(() -> accountService.debit(accountEntity, amount))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Insufficient balance");
    }

    @Test
    @DisplayName("Should throw BusinessException when debit amount is zero")
    void shouldThrowWhenDebitAmountIsZero() {
        assertThatThrownBy(() -> accountService.debit(accountEntity, BigDecimal.ZERO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Amount must be greater than zero");
    }

    // ----------------------------------------------------------------
    // credit()
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Should credit amount successfully")
    void shouldCreditSuccessfully() {
        BigDecimal amount = new BigDecimal("500.00");

        accountService.credit(accountEntity, amount);

        assertThat(accountEntity.getAccountBalance()).isEqualByComparingTo("2000.00");
        verify(accountRepository, times(1)).save(accountEntity);
    }

    @Test
    @DisplayName("Should throw BusinessException when credit amount is zero")
    void shouldThrowWhenCreditAmountIsZero() {
        assertThatThrownBy(() -> accountService.credit(accountEntity, BigDecimal.ZERO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Amount must be greater than zero");
    }
}