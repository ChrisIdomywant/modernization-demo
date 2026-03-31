package com.kgi.bank.account;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 凱基銀行帳戶查詢 API - Spring Boot 應用程式入口
 * 對應 .NET Core 的 Program.cs
 */
@SpringBootApplication
public class AccountApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(AccountApiApplication.class, args);
        
        System.out.println("凱基銀行帳戶查詢 API (Java/Spring Boot) 已啟動");
        System.out.println("API 端點：http://localhost:8080");
        System.out.println("測試：curl http://localhost:8080/api/account/ACC001/balance");
    }
}
