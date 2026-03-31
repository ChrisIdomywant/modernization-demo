package com.kgi.bank.account.service;

import com.kgi.bank.account.model.Transaction;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 帳戶服務 - 業務邏輯層
 * 對應 .NET Core 的 AccountService 類別
 */
@Service
public class AccountService {
    
    // 模擬銀行的帳戶資料
    private static final Map<String, BigDecimal> accounts = new HashMap<>();
    
    static {
        accounts.put("ACC001", new BigDecimal("50000.00"));   // 張先生的帳戶
        accounts.put("ACC002", new BigDecimal("120000.00"));  // 李小姐的帳戶
        accounts.put("ACC003", new BigDecimal("8500.50"));    // 王先生的帳戶
    }
    
    /**
     * 取得帳戶餘額
     * @param accountId 帳戶編號
     * @return 帳戶餘額，若帳戶不存在則回傳 0
     */
    public BigDecimal getBalance(String accountId) {
        return accounts.getOrDefault(accountId, BigDecimal.ZERO);
    }
    
    /**
     * 檢查帳戶是否存在
     * @param accountId 帳戶編號
     * @return 帳戶是否存在
     */
    public boolean accountExists(String accountId) {
        return accounts.containsKey(accountId);
    }
    
    /**
     * 取得最近的交易記錄
     * @param accountId 帳戶編號
     * @return 交易記錄列表（從最新到最舊）
     */
    public List<Transaction> getRecentTransactions(String accountId) {
        // 回傳模擬的交易記錄（從最新到最舊）
        BigDecimal currentBalance = getBalance(accountId);
        
        List<Transaction> transactions = new ArrayList<>();
        
        // 交易 1: ATM 提款
        transactions.add(new Transaction(
            LocalDateTime.now().minusDays(1),
            new BigDecimal("-500"),
            "ATM 提款",
            currentBalance  // 交易後餘額
        ));
        
        // 交易 2: 薪資入帳
        transactions.add(new Transaction(
            LocalDateTime.now().minusDays(2),
            new BigDecimal("3000"),
            "薪資入帳",
            currentBalance.add(new BigDecimal("500"))  // 交易後餘額：50500
        ));
        
        // 交易 3: 信用卡繳費
        transactions.add(new Transaction(
            LocalDateTime.now().minusDays(5),
            new BigDecimal("-1200"),
            "信用卡繳費",
            currentBalance.add(new BigDecimal("500")).subtract(new BigDecimal("3000"))  // 交易後餘額：47500
        ));
        
        return transactions;
    }
}
