package com.kgi.bank.account.controller;

import com.kgi.bank.account.model.BalanceResponse;
import com.kgi.bank.account.model.ErrorResponse;
import com.kgi.bank.account.model.Transaction;
import com.kgi.bank.account.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 帳戶控制器 - REST API 端點
 * 對應 .NET Core 的 AccountController 類別
 */
@RestController
@RequestMapping("/api/account")
@CrossOrigin(origins = "*")  // 允許跨域請求（對應 .NET Core 的 CORS 設定）
public class AccountController {
    
    private final AccountService accountService;
    
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }
    
    /**
     * 查詢帳戶餘額
     * GET /api/account/{accountId}/balance
     * 
     * @param accountId 帳戶編號
     * @return 餘額資訊或錯誤訊息
     */
    @GetMapping("/{accountId}/balance")
    public ResponseEntity<?> getBalance(@PathVariable String accountId) {
        if (!accountService.accountExists(accountId)) {
            ErrorResponse error = new ErrorResponse("帳戶不存在", accountId);
            return ResponseEntity.status(404).body(error);
        }
        
        BalanceResponse response = new BalanceResponse(
            accountId,
            accountService.getBalance(accountId),
            "TWD"
        );
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 查詢交易記錄
     * GET /api/account/{accountId}/transactions
     * 
     * @param accountId 帳戶編號
     * @return 交易記錄列表或錯誤訊息
     */
    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<?> getTransactions(@PathVariable String accountId) {
        if (!accountService.accountExists(accountId)) {
            ErrorResponse error = new ErrorResponse("帳戶不存在", accountId);
            return ResponseEntity.status(404).body(error);
        }
        
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        return ResponseEntity.ok(transactions);
    }
}
