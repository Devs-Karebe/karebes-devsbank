package karebs.backend.devsbank.modules.investment.controller;


import karebs.backend.devsbank.modules.investment.dto.request.CreateInvestmentRequest;
import karebs.backend.devsbank.modules.investment.dto.response.CreateInvestmentResponse;
import karebs.backend.devsbank.modules.investment.service.InvestmentService;
import karebs.backend.devsbank.shareds.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class InvestmentController {

    private final InvestmentService investmentService;

    @PostMapping("/{accountId}/investments")
    public ResponseEntity<ApiResponse<CreateInvestmentResponse>> execute(
            @PathVariable UUID accountId,
            @Valid @RequestBody CreateInvestmentRequest request) {

        CreateInvestmentResponse response = investmentService.execute(request, accountId);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created(response));
    }

    @GetMapping("/{accountId}/investments")
    public ResponseEntity<ApiResponse<List<CreateInvestmentResponse>>> findAll(
            @PathVariable UUID accountId) {

        List<CreateInvestmentResponse> response = investmentService.findAllByAccount(accountId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{investmentId}")
    public ResponseEntity<ApiResponse<CreateInvestmentResponse>> findById(
            @PathVariable UUID accountId,
            @PathVariable UUID investmentId) {

        CreateInvestmentResponse response = investmentService.findById(accountId, investmentId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}