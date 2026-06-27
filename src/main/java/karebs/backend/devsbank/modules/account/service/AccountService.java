package karebs.backend.devsbank.modules.account.service;

import karebs.backend.devsbank.core.exceptions.BusinessException;
import karebs.backend.devsbank.core.exceptions.ResourceNotFoundException;
import karebs.backend.devsbank.modules.account.dto.request.CreateAccountRequest;
import karebs.backend.devsbank.modules.account.dto.response.CreateAccountResponse;
import karebs.backend.devsbank.modules.account.entity.AccountEntity;
import karebs.backend.devsbank.modules.account.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    @Transactional
    public CreateAccountResponse create(CreateAccountRequest request) {
        AccountEntity account = AccountEntity.builder()
                .name(request.name())
                .accountBalance(request.initialBalance())
                .country(request.country())
                .build();

        AccountEntity saved = accountRepository.save(account);

        return new CreateAccountResponse(
                saved.getId(),
                saved.getName(),
                saved.getAccountBalance(),
                saved.getCountry(),
                saved.getCreatedAt()
        );
    }

    public CreateAccountResponse findById(UUID id) {
        AccountEntity account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));

        return new CreateAccountResponse(
                account.getId(),
                account.getName(),
                account.getAccountBalance(),
                account.getCountry(),
                account.getCreatedAt()
        );
    }

    public BigDecimal getBalance(UUID id) {
        AccountEntity account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));

        return account.getAccountBalance();
    }

    @Transactional
    public void debit(AccountEntity account, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Amount must be greater than zero");
        }
        if (account.getAccountBalance().compareTo(amount) < 0) {
            throw new BusinessException("Insufficient balance");
        }
        account.setAccountBalance(account.getAccountBalance().subtract(amount));
        accountRepository.save(account);
    }

    @Transactional
    public void credit(AccountEntity account, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Amount must be greater than zero");
        }
        account.setAccountBalance(account.getAccountBalance().add(amount));
        accountRepository.save(account);
    }
}
