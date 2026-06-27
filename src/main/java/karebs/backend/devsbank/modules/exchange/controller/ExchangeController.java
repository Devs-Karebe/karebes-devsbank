package karebs.backend.devsbank.modules.exchange.controller;

import karebs.backend.devsbank.modules.exchange.dto.ExchangeResultResponse;
import karebs.backend.devsbank.modules.exchange.service.ExchangeService;
import karebs.backend.devsbank.shareds.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/exchange")
@RequiredArgsConstructor
public class ExchangeController {

    private final ExchangeService exchangeService;

    @GetMapping
    public ResponseEntity<ApiResponse<ExchangeResultResponse>> getRate(
            @RequestParam String sourceCurrency,
            @RequestParam String targetCurrency,
            @RequestParam BigDecimal amount) {

        ExchangeResultResponse result = exchangeService.convert(sourceCurrency, targetCurrency, amount);
        return ResponseEntity.ok(ApiResponse.success(result));
    }
}