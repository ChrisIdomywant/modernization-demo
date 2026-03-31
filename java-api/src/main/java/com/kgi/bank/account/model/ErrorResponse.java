package com.kgi.bank.account.model;

/**
 * 錯誤回應 DTO
 * 對應 .NET Core 的錯誤回應格式
 */
public class ErrorResponse {
    private String error;
    private String accountId;

    public ErrorResponse() {
    }

    public ErrorResponse(String error, String accountId) {
        this.error = error;
        this.accountId = accountId;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }
}
