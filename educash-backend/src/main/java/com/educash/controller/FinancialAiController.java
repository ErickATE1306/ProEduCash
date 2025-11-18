package com.educash.controller;

import com.educash.service.FinancialAiService;
import com.educash.service.FinancialAiService.AiAdvice;
import com.educash.model.Transaction;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:3000") // permite CORS
@RestController
@RequestMapping("/api/ai")
public class FinancialAiController {

    private final FinancialAiService financialAiService;

    public FinancialAiController(FinancialAiService financialAiService) {
        this.financialAiService = financialAiService;
    }

    @PostMapping("/analyze")
    public AiAdvice analyzeTransactions(@RequestBody List<Transaction> transactions) {
        return financialAiService.analyzeTransactions(transactions);
    }

}
