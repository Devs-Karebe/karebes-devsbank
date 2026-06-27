package karebs.backend.devsbank.modules.investment.service;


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
import karebs.backend.devsbank.shareds.enums.OperationType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class InvestmentService {

    private final InvestmentRepository investmentRepository;
    private final AccountRepository accountRepository;
    private final AccountService accountService;
    private final ExchangeService exchangeService;

    @Transactional
    public CreateInvestmentResponse execute(CreateInvestmentRequest request, UUID accountId) {

        // 1. Busca a conta
        AccountEntity account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account not found with id: " + accountId));

        // 2. Converte via ExchangeService
        ExchangeResultResponse exchangeResult = exchangeService.convert(
                request.sourceCurrency(),
                request.targetCurrency(),
                request.amount()
        );

        // 3. Debita ou credita dependendo do tipo de operação
        if (request.operationType() == OperationType.INVESTMENT) {
            accountService.debit(account, request.amount());
        } else {
            accountService.credit(account, request.amount());
        }

        // 4. Persiste o investimento
        InvestmentEntity investment = InvestmentEntity.builder()
                .account(account)
                .typeOperation(request.operationType())
                .sourceCurrency(request.sourceCurrency())
                .targetCurrency(request.targetCurrency())
                .sourceValue(request.amount())
                .targetValue(exchangeResult.convertedAmount())
                .appliedRate(exchangeResult.appliedRate())
                .sourceRate(exchangeResult.rateSource())
                .build();

        InvestmentEntity saved = investmentRepository.save(investment);

        log.info("Investment executed: {} {} -> {} for account {}",
                request.operationType(),
                request.amount(),
                exchangeResult.convertedAmount(),
                accountId);

        return CreateInvestmentResponse.from(saved);
    }

    public List<CreateInvestmentResponse> findAllByAccount(UUID accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new ResourceNotFoundException("Account not found with id: " + accountId);
        }

        return investmentRepository.findByAccountId(accountId)
                .stream()
                .map(CreateInvestmentResponse::from)
                .toList();
    }

    public CreateInvestmentResponse findById(UUID accountId, UUID investmentId) {
        if (!accountRepository.existsById(accountId)) {
            throw new ResourceNotFoundException("Account not found with id: " + accountId);
        }

        InvestmentEntity investment = investmentRepository.findById(investmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Investment not found with id: " + investmentId));

        return CreateInvestmentResponse.from(investment);
    }
}