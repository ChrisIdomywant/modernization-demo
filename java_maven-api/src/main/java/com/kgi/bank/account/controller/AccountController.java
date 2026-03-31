package com.kgi.bank.account.controller;

import com.kgi.bank.account.model.Transaction;
import com.kgi.bank.account.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/account")
@CrossOrigin(origins = "*")
public class AccountController {
    
    private final AccountService service;
    
    @Autowired
    public AccountController(AccountService service) {
        this.service = service;
    }
    
    @GetMapping("/{accountId}/balance")
    public ResponseEntity<?> getBalance(@PathVariable String accountId) {
        BigDecimal balance = service.getBalance(accountId);
        if (balance.compareTo(BigDecimal.ZERO) == 0 && !service.accountExists(accountId)) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "帳戶不存在");
            error.put("accountId", accountId);
            return ResponseEntity.status(404).body(error);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("accountId", accountId);
        response.put("balance", balance);
        response.put("currency", "TWD");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<?> getTransactions(@PathVariable String accountId) {
        if (!service.accountExists(accountId)) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "帳戶不存在");
            error.put("accountId", accountId);
            return ResponseEntity.status(404).body(error);
        }
        
        List<Transaction> transactions = service.getRecentTransactions(accountId);
        return ResponseEntity.ok(transactions);
    }
}

// Made with Bob