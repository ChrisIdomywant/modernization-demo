package com.kgi.bank.account.service;

import com.kgi.bank.account.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AccountService 單元測試
 * 使用 JUnit 5 測試業務邏輯層
 */
@DisplayName("AccountService 單元測試")
class AccountServiceTest {

    private AccountService accountService;

    @BeforeEach
    void setUp() {
        accountService = new AccountService();
    }

    @Test
    @DisplayName("測試取得存在帳戶的餘額 - ACC001")
    void testGetBalance_ExistingAccount_ACC001() {
        // Given
        String accountId = "ACC001";
        BigDecimal expectedBalance = new BigDecimal("50000.00");

        // When
        BigDecimal actualBalance = accountService.getBalance(accountId);

        // Then
        assertNotNull(actualBalance, "餘額不應為 null");
        assertEquals(expectedBalance, actualBalance, "ACC001 的餘額應為 50000.00");
    }

    @Test
    @DisplayName("測試取得存在帳戶的餘額 - ACC002")
    void testGetBalance_ExistingAccount_ACC002() {
        // Given
        String accountId = "ACC002";
        BigDecimal expectedBalance = new BigDecimal("120000.00");

        // When
        BigDecimal actualBalance = accountService.getBalance(accountId);

        // Then
        assertEquals(expectedBalance, actualBalance, "ACC002 的餘額應為 120000.00");
    }

    @Test
    @DisplayName("測試取得存在帳戶的餘額 - ACC003")
    void testGetBalance_ExistingAccount_ACC003() {
        // Given
        String accountId = "ACC003";
        BigDecimal expectedBalance = new BigDecimal("8500.50");

        // When
        BigDecimal actualBalance = accountService.getBalance(accountId);

        // Then
        assertEquals(expectedBalance, actualBalance, "ACC003 的餘額應為 8500.50");
    }

    @Test
    @DisplayName("測試取得不存在帳戶的餘額 - 應回傳 0")
    void testGetBalance_NonExistingAccount() {
        // Given
        String accountId = "ACC999";

        // When
        BigDecimal actualBalance = accountService.getBalance(accountId);

        // Then
        assertNotNull(actualBalance, "餘額不應為 null");
        assertEquals(BigDecimal.ZERO, actualBalance, "不存在的帳戶餘額應為 0");
    }

    @Test
    @DisplayName("測試帳戶存在性檢查 - 存在的帳戶")
    void testAccountExists_ExistingAccount() {
        // Given
        String accountId = "ACC001";

        // When
        boolean exists = accountService.accountExists(accountId);

        // Then
        assertTrue(exists, "ACC001 應該存在");
    }

    @Test
    @DisplayName("測試帳戶存在性檢查 - 不存在的帳戶")
    void testAccountExists_NonExistingAccount() {
        // Given
        String accountId = "ACC999";

        // When
        boolean exists = accountService.accountExists(accountId);

        // Then
        assertFalse(exists, "ACC999 不應該存在");
    }

    @Test
    @DisplayName("測試取得交易記錄 - 應回傳 3 筆記錄")
    void testGetRecentTransactions_ReturnsThreeTransactions() {
        // Given
        String accountId = "ACC001";

        // When
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);

        // Then
        assertNotNull(transactions, "交易記錄不應為 null");
        assertEquals(3, transactions.size(), "應該有 3 筆交易記錄");
    }

    @Test
    @DisplayName("測試交易記錄內容 - 第一筆交易（ATM 提款）")
    void testGetRecentTransactions_FirstTransaction() {
        // Given
        String accountId = "ACC001";

        // When
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        Transaction firstTransaction = transactions.get(0);

        // Then
        assertNotNull(firstTransaction.getDate(), "交易日期不應為 null");
        assertEquals(new BigDecimal("-500"), firstTransaction.getAmount(), "第一筆交易金額應為 -500");
        assertEquals("ATM 提款", firstTransaction.getDescription(), "第一筆交易描述應為 'ATM 提款'");
        assertEquals(new BigDecimal("50000.00"), firstTransaction.getBalance(), "交易後餘額應為 50000.00");
    }

    @Test
    @DisplayName("測試交易記錄內容 - 第二筆交易（薪資入帳）")
    void testGetRecentTransactions_SecondTransaction() {
        // Given
        String accountId = "ACC001";

        // When
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        Transaction secondTransaction = transactions.get(1);

        // Then
        assertEquals(new BigDecimal("3000"), secondTransaction.getAmount(), "第二筆交易金額應為 3000");
        assertEquals("薪資入帳", secondTransaction.getDescription(), "第二筆交易描述應為 '薪資入帳'");
    }

    @Test
    @DisplayName("測試交易記錄內容 - 第三筆交易（信用卡繳費）")
    void testGetRecentTransactions_ThirdTransaction() {
        // Given
        String accountId = "ACC001";

        // When
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        Transaction thirdTransaction = transactions.get(2);

        // Then
        assertEquals(new BigDecimal("-1200"), thirdTransaction.getAmount(), "第三筆交易金額應為 -1200");
        assertEquals("信用卡繳費", thirdTransaction.getDescription(), "第三筆交易描述應為 '信用卡繳費'");
    }

    @Test
    @DisplayName("測試交易記錄的日期順序 - 應按時間降序排列")
    void testGetRecentTransactions_DateOrder() {
        // Given
        String accountId = "ACC001";

        // When
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);

        // Then
        assertTrue(
            transactions.get(0).getDate().isAfter(transactions.get(1).getDate()),
            "第一筆交易日期應晚於第二筆"
        );
        assertTrue(
            transactions.get(1).getDate().isAfter(transactions.get(2).getDate()),
            "第二筆交易日期應晚於第三筆"
        );
    }

    @Test
    @DisplayName("測試所有測試帳戶都存在")
    void testAllTestAccountsExist() {
        // Given & When & Then
        assertTrue(accountService.accountExists("ACC001"), "ACC001 應該存在");
        assertTrue(accountService.accountExists("ACC002"), "ACC002 應該存在");
        assertTrue(accountService.accountExists("ACC003"), "ACC003 應該存在");
    }

    @Test
    @DisplayName("測試 BigDecimal 精確度 - 確保金額計算準確")
    void testBigDecimalPrecision() {
        // Given
        String accountId = "ACC003";
        BigDecimal expectedBalance = new BigDecimal("8500.50");

        // When
        BigDecimal actualBalance = accountService.getBalance(accountId);

        // Then
        assertEquals(0, expectedBalance.compareTo(actualBalance), 
            "BigDecimal 比較應該相等，確保精確度");
    }
}
