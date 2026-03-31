package com.kgi.bank.account.model;

import java.math.BigDecimal;

/**
 * 餘額查詢回應 DTO
 * 對應 .NET Core 的餘額查詢回應格式
 */
public class BalanceResponse {
    private String accountId;
    private BigDecimal balance;
    private String currency;

    public BalanceResponse() {
    }

    public BalanceResponse(String accountId, BigDecimal balance, String currency) {
        this.accountId = accountId;
        this.balance = balance;
        this.currency = currency;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
