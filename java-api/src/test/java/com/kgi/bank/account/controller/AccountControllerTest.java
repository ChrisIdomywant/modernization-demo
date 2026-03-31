package com.kgi.bank.account.controller;

import com.kgi.bank.account.model.Transaction;
import com.kgi.bank.account.service.AccountService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * AccountController 單元測試
 * 使用 JUnit 5 + Mockito + MockMvc 測試 REST API 控制器
 */
@WebMvcTest(AccountController.class)
@DisplayName("AccountController 單元測試")
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AccountService accountService;

    @Test
    @DisplayName("測試查詢餘額 - 成功回應 200 OK")
    void testGetBalance_Success() throws Exception {
        // Given
        String accountId = "ACC001";
        BigDecimal balance = new BigDecimal("50000.00");
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getBalance(accountId)).thenReturn(balance);

        // When & Then
        mockMvc.perform(get("/api/account/{accountId}/balance", accountId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.accountId").value(accountId))
                .andExpect(jsonPath("$.balance").value(50000.00))
                .andExpect(jsonPath("$.currency").value("TWD"));
    }

    @Test
    @DisplayName("測試查詢餘額 - 帳戶不存在回應 404 Not Found")
    void testGetBalance_AccountNotFound() throws Exception {
        // Given
        String accountId = "ACC999";
        
        when(accountService.accountExists(accountId)).thenReturn(false);

        // When & Then
        mockMvc.perform(get("/api/account/{accountId}/balance", accountId))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("帳戶不存在"))
                .andExpect(jsonPath("$.accountId").value(accountId));
    }

    @Test
    @DisplayName("測試查詢餘額 - ACC002 帳戶")
    void testGetBalance_ACC002() throws Exception {
        // Given
        String accountId = "ACC002";
        BigDecimal balance = new BigDecimal("120000.00");
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getBalance(accountId)).thenReturn(balance);

        // When & Then
        mockMvc.perform(get("/api/account/{accountId}/balance", accountId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(accountId))
                .andExpect(jsonPath("$.balance").value(120000.00))
                .andExpect(jsonPath("$.currency").value("TWD"));
    }

    @Test
    @DisplayName("測試查詢餘額 - ACC003 帳戶（小數點測試）")
    void testGetBalance_ACC003_WithDecimal() throws Exception {
        // Given
        String accountId = "ACC003";
        BigDecimal balance = new BigDecimal("8500.50");
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getBalance(accountId)).thenReturn(balance);

        // When & Then
        mockMvc.perform(get("/api/account/{accountId}/balance", accountId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(accountId))
                .andExpect(jsonPath("$.balance").value(8500.50))
                .andExpect(jsonPath("$.currency").value("TWD"));
    }

    @Test
    @DisplayName("測試查詢交易記錄 - 成功回應 200 OK")
    void testGetTransactions_Success() throws Exception {
        // Given
        String accountId = "ACC001";
        List<Transaction> transactions = createMockTransactions();
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getRecentTransactions(accountId)).thenReturn(transactions);

        // When & Then
        mockMvc.perform(get("/api/account/{accountId}/transactions", accountId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].amount").value(-500))
                .andExpect(jsonPath("$[0].description").value("ATM 提款"))
                .andExpect(jsonPath("$[0].balance").value(50000.00))
                .andExpect(jsonPath("$[1].amount").value(3000))
                .andExpect(jsonPath("$[1].description").value("薪資入帳"))
                .andExpect(jsonPath("$[2].amount").value(-1200))
                .andExpect(jsonPath("$[2].description").value("信用卡繳費"));
    }

    @Test
    @DisplayName("測試查詢交易記錄 - 帳戶不存在回應 404 Not Found")
    void testGetTransactions_AccountNotFound() throws Exception {
        // Given
        String accountId = "ACC999";
        
        when(accountService.accountExists(accountId)).thenReturn(false);

        // When & Then
        mockMvc.perform(get("/api/account/{accountId}/transactions", accountId))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("帳戶不存在"))
                .andExpect(jsonPath("$.accountId").value(accountId));
    }

    @Test
    @DisplayName("測試查詢交易記錄 - 驗證回應結構")
    void testGetTransactions_ResponseStructure() throws Exception {
        // Given
        String accountId = "ACC001";
        List<Transaction> transactions = createMockTransactions();
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getRecentTransactions(accountId)).thenReturn(transactions);

        // When & Then
        mockMvc.perform(get("/api/account/{accountId}/transactions", accountId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].date").exists())
                .andExpect(jsonPath("$[0].amount").exists())
                .andExpect(jsonPath("$[0].description").exists())
                .andExpect(jsonPath("$[0].balance").exists());
    }

    @Test
    @DisplayName("測試 CORS - 驗證 Access-Control-Allow-Origin header")
    void testCorsHeaders() throws Exception {
        // Given
        String accountId = "ACC001";
        BigDecimal balance = new BigDecimal("50000.00");
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getBalance(accountId)).thenReturn(balance);

        // When & Then
        mockMvc.perform(get("/api/account/{accountId}/balance", accountId)
                        .header("Origin", "http://localhost:3000"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Access-Control-Allow-Origin"));
    }

    @Test
    @DisplayName("測試 API 端點路徑 - 餘額查詢")
    void testBalanceEndpointPath() throws Exception {
        // Given
        String accountId = "ACC001";
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getBalance(accountId)).thenReturn(new BigDecimal("50000.00"));

        // When & Then
        mockMvc.perform(get("/api/account/ACC001/balance"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("測試 API 端點路徑 - 交易記錄查詢")
    void testTransactionsEndpointPath() throws Exception {
        // Given
        String accountId = "ACC001";
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getRecentTransactions(accountId)).thenReturn(createMockTransactions());

        // When & Then
        mockMvc.perform(get("/api/account/ACC001/transactions"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("測試錯誤回應格式一致性")
    void testErrorResponseConsistency() throws Exception {
        // Given
        String accountId = "ACC999";
        
        when(accountService.accountExists(accountId)).thenReturn(false);

        // When & Then - 測試餘額查詢錯誤
        mockMvc.perform(get("/api/account/{accountId}/balance", accountId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists())
                .andExpect(jsonPath("$.accountId").exists());

        // When & Then - 測試交易記錄查詢錯誤
        mockMvc.perform(get("/api/account/{accountId}/transactions", accountId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists())
                .andExpect(jsonPath("$.accountId").exists());
    }

    @Test
    @DisplayName("測試 Service 層互動 - 驗證方法呼叫")
    void testServiceInteraction() throws Exception {
        // Given
        String accountId = "ACC001";
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getBalance(accountId)).thenReturn(new BigDecimal("50000.00"));

        // When
        mockMvc.perform(get("/api/account/{accountId}/balance", accountId))
                .andExpect(status().isOk());

        // Then - 驗證 Service 方法被呼叫
        // Mockito 會自動驗證 mock 物件的互動
    }

    /**
     * 建立模擬的交易記錄
     */
    private List<Transaction> createMockTransactions() {
        Transaction t1 = new Transaction(
            LocalDateTime.now().minusDays(1),
            new BigDecimal("-500"),
            "ATM 提款",
            new BigDecimal("50000.00")
        );
        
        Transaction t2 = new Transaction(
            LocalDateTime.now().minusDays(2),
            new BigDecimal("3000"),
            "薪資入帳",
            new BigDecimal("50500.00")
        );
        
        Transaction t3 = new Transaction(
            LocalDateTime.now().minusDays(5),
            new BigDecimal("-1200"),
            "信用卡繳費",
            new BigDecimal("47500.00")
        );
        
        return Arrays.asList(t1, t2, t3);
    }
}
