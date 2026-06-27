package karebs.backend.devsbank.modules.account.controller;


import karebs.backend.devsbank.modules.account.dto.request.CreateAccountRequest;
import karebs.backend.devsbank.modules.account.dto.response.CreateAccountResponse;
import karebs.backend.devsbank.modules.account.service.AccountService;
import karebs.backend.devsbank.shareds.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<ApiResponse<CreateAccountResponse>> create(
            @Valid @RequestBody CreateAccountRequest request) {

        CreateAccountResponse response = accountService.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CreateAccountResponse>> findById(
            @PathVariable UUID id) {

        CreateAccountResponse response = accountService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}/balance")
    public ResponseEntity<ApiResponse<BigDecimal>> getBalance(
            @PathVariable UUID id) {

        BigDecimal balance = accountService.getBalance(id);
        return ResponseEntity.ok(ApiResponse.success(balance));
    }
}