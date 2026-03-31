# .NET Core 到 Java/Spring Boot 遷移設計文件

## 專案概述

**專案名稱：** 凱基銀行帳戶查詢 API 現代化遷移  
**遷移目標：** 將 .NET Core Web API 遷移至 Java/Spring Boot  
**文件版本：** 1.0  
**建立日期：** 2026-03-31  
**相關 Issue：** [#1 將專案從.netcore 轉換為java 程式碼](https://github.com/ChrisIdomywant/modernization-demo/issues/1)

---

## 目錄

1. [現有系統分析](#現有系統分析)
2. [目標架構設計](#目標架構設計)
3. [技術對照表](#技術對照表)
4. [API 規格](#api-規格)
5. [資料模型](#資料模型)
6. [驗收標準](#驗收標準)
7. [實作計畫](#實作計畫)
8. [測試策略](#測試策略)
9. [風險與緩解措施](#風險與緩解措施)

---

## 現有系統分析

### 架構概覽

**技術棧：**
- 框架：ASP.NET Core (Minimal API)
- 語言：C# (.NET 6+)
- 依賴注入：內建 DI Container
- HTTP 伺服器：Kestrel

**專案結構：**
```
dotnet-api/
├── Program.cs              # 應用程式入口點、DI 配置
├── AccountController.cs    # REST API 控制器
├── AccountService.cs       # 業務邏輯層
└── Account.API.csproj      # 專案配置檔
```

### 核心功能分析

#### 1. Program.cs - 應用程式啟動
```csharp
// 關鍵配置
- WebApplication.CreateBuilder(args)
- AddControllers()
- AddSingleton<AccountService>()
- UseCors() - 允許跨域請求
- MapControllers()
```

**職責：**
- 配置依賴注入容器
- 設定 CORS 政策（允許所有來源）
- 註冊控制器路由
- 啟動 HTTP 伺服器（預設 port 5000）

#### 2. AccountController.cs - API 端點
```csharp
[ApiController]
[Route("api/account")]
public class AccountController : ControllerBase
```

**端點：**
1. `GET /api/account/{accountId}/balance` - 查詢餘額
2. `GET /api/account/{accountId}/transactions` - 查詢交易記錄

**特性：**
- 使用建構子注入 `AccountService`
- 錯誤處理：帳戶不存在回傳 404
- 回應格式：JSON

#### 3. AccountService.cs - 業務邏輯
```csharp
public class AccountService
{
    private static readonly Dictionary<string, decimal> _accounts
}
```

**功能：**
- 管理帳戶資料（使用靜態 Dictionary 模擬資料庫）
- 提供餘額查詢
- 提供交易記錄查詢
- 帳戶存在性驗證

**測試資料：**
| 帳號 | 戶名 | 餘額 (TWD) |
|------|------|-----------|
| ACC001 | 張先生 | 50,000.00 |
| ACC002 | 李小姐 | 120,000.00 |
| ACC003 | 王先生 | 8,500.50 |

---

## 目標架構設計

### Java/Spring Boot 架構

**技術棧：**
- 框架：Spring Boot 3.x
- 語言：Java 17+
- 建置工具：Maven
- 依賴注入：Spring IoC Container
- HTTP 伺服器：Embedded Tomcat

**專案結構：**
```
java-api/
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   └── com/kgi/bank/account/
        │       ├── AccountApiApplication.java      # 應用程式入口
        │       ├── controller/
        │       │   └── AccountController.java      # REST 控制器
        │       ├── service/
        │       │   └── AccountService.java         # 業務邏輯
        │       └── model/
        │           ├── BalanceResponse.java        # 餘額回應 DTO
        │           ├── Transaction.java            # 交易記錄模型
        │           └── ErrorResponse.java          # 錯誤回應 DTO
        └── resources/
            └── application.properties              # 應用程式配置
```

---

## 技術對照表

| 功能 | .NET Core | Java/Spring Boot |
|------|-----------|------------------|
| **應用程式入口** | `Program.cs` with `WebApplication.CreateBuilder()` | `@SpringBootApplication` class with `main()` |
| **依賴注入** | `builder.Services.AddSingleton<T>()` | `@Service`, `@Component` annotations |
| **控制器** | `[ApiController]`, `ControllerBase` | `@RestController`, `@RequestMapping` |
| **路由** | `[Route("api/account")]` | `@GetMapping("/api/account/{id}/balance")` |
| **HTTP 方法** | `[HttpGet("{accountId}/balance")]` | `@GetMapping("/{accountId}/balance")` |
| **回應狀態** | `Ok()`, `NotFound()` | `ResponseEntity.ok()`, `ResponseEntity.notFound()` |
| **CORS 配置** | `app.UseCors(policy => ...)` | `@CrossOrigin` or `WebMvcConfigurer` |
| **資料型別** | `decimal` | `BigDecimal` |
| **集合** | `Dictionary<string, decimal>` | `Map<String, BigDecimal>` |
| **日期時間** | `DateTime` | `LocalDateTime` |
| **配置檔** | `appsettings.json` | `application.properties` / `application.yml` |

---

## API 規格

### 1. 查詢帳戶餘額

**端點：** `GET /api/account/{accountId}/balance`

**路徑參數：**
- `accountId` (string, required) - 帳戶編號

**成功回應 (200 OK)：**
```json
{
  "accountId": "ACC001",
  "balance": 50000.00,
  "currency": "TWD"
}
```

**錯誤回應 (404 Not Found)：**
```json
{
  "error": "帳戶不存在",
  "accountId": "ACC999"
}
```

**範例請求：**
```bash
curl http://localhost:8080/api/account/ACC001/balance
```

---

### 2. 查詢交易記錄

**端點：** `GET /api/account/{accountId}/transactions`

**路徑參數：**
- `accountId` (string, required) - 帳戶編號

**成功回應 (200 OK)：**
```json
[
  {
    "date": "2026-03-30T08:39:07.579Z",
    "amount": -500,
    "description": "ATM 提款",
    "balance": 50000.00
  },
  {
    "date": "2026-03-29T08:39:07.579Z",
    "amount": 3000,
    "description": "薪資入帳",
    "balance": 50500.00
  },
  {
    "date": "2026-03-26T08:39:07.579Z",
    "amount": -1200,
    "description": "信用卡繳費",
    "balance": 47500.00
  }
]
```

**錯誤回應 (404 Not Found)：**
```json
{
  "error": "帳戶不存在",
  "accountId": "ACC999"
}
```

**範例請求：**
```bash
curl http://localhost:8080/api/account/ACC001/transactions
```

---

## 資料模型

### BalanceResponse (餘額回應)
```java
public class BalanceResponse {
    private String accountId;
    private BigDecimal balance;
    private String currency;
}
```

### Transaction (交易記錄)
```java
public class Transaction {
    private LocalDateTime date;
    private BigDecimal amount;
    private String description;
    private BigDecimal balance;
}
```

### ErrorResponse (錯誤回應)
```java
public class ErrorResponse {
    private String error;
    private String accountId;
}
```

---

## 驗收標準

### 功能性需求

#### AC-1: 餘額查詢功能
**Given** 系統中存在帳戶 ACC001  
**When** 呼叫 `GET /api/account/ACC001/balance`  
**Then** 
- 回應狀態碼為 200
- 回應 JSON 包含 `accountId`, `balance`, `currency` 欄位
- `balance` 值為 50000.00
- `currency` 值為 "TWD"

#### AC-2: 帳戶不存在處理
**Given** 系統中不存在帳戶 ACC999  
**When** 呼叫 `GET /api/account/ACC999/balance`  
**Then** 
- 回應狀態碼為 404
- 回應 JSON 包含 `error` 和 `accountId` 欄位
- `error` 訊息為 "帳戶不存在"

#### AC-3: 交易記錄查詢功能
**Given** 系統中存在帳戶 ACC001  
**When** 呼叫 `GET /api/account/ACC001/transactions`  
**Then** 
- 回應狀態碼為 200
- 回應為 JSON 陣列
- 每筆交易包含 `date`, `amount`, `description`, `balance` 欄位
- 交易記錄按日期降序排列（最新在前）
- 至少包含 3 筆交易記錄

#### AC-4: 交易記錄帳戶不存在處理
**Given** 系統中不存在帳戶 ACC999  
**When** 呼叫 `GET /api/account/ACC999/transactions`  
**Then** 
- 回應狀態碼為 404
- 回應 JSON 包含錯誤訊息

### 非功能性需求

#### AC-5: API 回應時間
**Given** 任何有效的 API 請求  
**When** 系統處理請求  
**Then** 
- 95% 的請求回應時間 < 100ms
- 99% 的請求回應時間 < 500ms

#### AC-6: CORS 支援
**Given** 前端應用程式從不同來源發送請求  
**When** 呼叫任何 API 端點  
**Then** 
- 回應包含適當的 CORS headers
- 允許跨域請求

#### AC-7: 錯誤處理一致性
**Given** 任何錯誤情況  
**When** 系統回應錯誤  
**Then** 
- 使用適當的 HTTP 狀態碼
- 回應格式一致（JSON）
- 包含有意義的錯誤訊息

#### AC-8: 資料精確度
**Given** 任何涉及金額的操作  
**When** 系統處理或回應金額  
**Then** 
- 使用 `BigDecimal` 型別（Java）避免浮點數精度問題
- 金額保留兩位小數
- 計算結果準確無誤

### 程式碼品質需求

#### AC-9: 程式碼結構
**Given** Java/Spring Boot 實作  
**Then** 
- 遵循 MVC 架構模式
- Controller、Service、Model 分層清晰
- 使用 Spring 依賴注入
- 遵循 Java 命名慣例

#### AC-10: 測試覆蓋率
**Given** 完成的 Java 實作  
**Then** 
- 單元測試覆蓋率 ≥ 80%
- 包含 Controller 層測試
- 包含 Service 層測試
- 所有測試通過

#### AC-11: 文件完整性
**Given** 完成的專案  
**Then** 
- README.md 包含啟動說明
- API 端點有清楚的註解
- 包含範例請求和回應

---

## 實作計畫

### Phase 1: 專案初始化 (預估 1 小時)
- [ ] 建立 Maven 專案結構
- [ ] 配置 `pom.xml` 依賴項
  - Spring Boot Starter Web
  - Spring Boot Starter Test
  - Lombok (optional)
- [ ] 建立 `application.properties`
- [ ] 設定 port 為 8080

### Phase 2: 資料模型實作 (預估 1 小時)
- [ ] 建立 `Transaction.java` 模型類別
- [ ] 建立 `BalanceResponse.java` DTO
- [ ] 建立 `ErrorResponse.java` DTO
- [ ] 加入必要的 getter/setter 和建構子

### Phase 3: Service 層實作 (預估 2 小時)
- [ ] 建立 `AccountService.java`
- [ ] 實作帳戶資料初始化（使用 Map）
- [ ] 實作 `getBalance()` 方法
- [ ] 實作 `accountExists()` 方法
- [ ] 實作 `getRecentTransactions()` 方法
- [ ] 加入 `@Service` annotation

### Phase 4: Controller 層實作 (預估 2 小時)
- [ ] 建立 `AccountController.java`
- [ ] 加入 `@RestController` 和 `@RequestMapping` annotations
- [ ] 實作 `getBalance()` 端點
- [ ] 實作 `getTransactions()` 端點
- [ ] 實作錯誤處理邏輯
- [ ] 配置 CORS

### Phase 5: 應用程式入口 (預估 0.5 小時)
- [ ] 建立 `AccountApiApplication.java`
- [ ] 加入 `@SpringBootApplication` annotation
- [ ] 實作 `main()` 方法

### Phase 6: 測試 (預估 3 小時)
- [ ] 撰寫 Service 層單元測試
- [ ] 撰寫 Controller 層單元測試
- [ ] 撰寫整合測試
- [ ] 手動測試 API 端點
- [ ] 驗證所有驗收標準

### Phase 7: 文件與部署 (預估 1 小時)
- [ ] 更新 README.md
- [ ] 加入 API 使用範例
- [ ] 建立啟動腳本
- [ ] 驗證專案可獨立運行

**總預估時間：** 10.5 小時

---

## 測試策略

### 單元測試

#### AccountService 測試
```java
@Test
void testGetBalance_ExistingAccount() {
    // Given
    String accountId = "ACC001";
    
    // When
    BigDecimal balance = accountService.getBalance(accountId);
    
    // Then
    assertEquals(new BigDecimal("50000.00"), balance);
}

@Test
void testGetBalance_NonExistingAccount() {
    // Given
    String accountId = "ACC999";
    
    // When
    BigDecimal balance = accountService.getBalance(accountId);
    
    // Then
    assertEquals(BigDecimal.ZERO, balance);
}
```

#### AccountController 測試
```java
@Test
void testGetBalance_Success() throws Exception {
    // Given
    String accountId = "ACC001";
    
    // When & Then
    mockMvc.perform(get("/api/account/{accountId}/balance", accountId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accountId").value(accountId))
        .andExpect(jsonPath("$.balance").value(50000.00))
        .andExpect(jsonPath("$.currency").value("TWD"));
}
```

### 整合測試

使用 `@SpringBootTest` 進行端到端測試：
- 啟動完整的 Spring 應用程式上下文
- 測試實際的 HTTP 請求和回應
- 驗證所有層級的整合

### 手動測試

使用 curl 或 Postman 測試：
```bash
# 測試餘額查詢
curl http://localhost:8080/api/account/ACC001/balance

# 測試交易記錄
curl http://localhost:8080/api/account/ACC001/transactions

# 測試錯誤處理
curl http://localhost:8080/api/account/ACC999/balance
```

---

## 風險與緩解措施

### 風險 1: 資料型別精度問題
**描述：** Java 的 `double` 型別可能導致金額計算精度問題  
**影響：** 高  
**緩解措施：** 
- 使用 `BigDecimal` 型別處理所有金額
- 在測試中驗證精度

### 風險 2: 日期時間格式不一致
**描述：** .NET 的 `DateTime` 與 Java 的 `LocalDateTime` 序列化格式可能不同  
**影響：** 中  
**緩解措施：** 
- 使用 ISO 8601 格式
- 配置 Jackson 的日期序列化設定
- 在測試中驗證格式

### 風險 3: CORS 配置差異
**描述：** Spring Boot 的 CORS 配置方式與 .NET Core 不同  
**影響：** 中  
**緩解措施：** 
- 使用 `@CrossOrigin` annotation
- 或實作 `WebMvcConfigurer`
- 在整合測試中驗證 CORS headers

### 風險 4: 依賴注入生命週期差異
**描述：** .NET Core 的 Singleton 與 Spring 的 Singleton 行為可能不同  
**影響：** 低  
**緩解措施：** 
- 理解 Spring Bean 的作用域
- 使用 `@Service` 預設為 Singleton
- 在測試中驗證狀態管理

### 風險 5: 錯誤處理機制差異
**描述：** Spring Boot 的異常處理機制與 .NET Core 不同  
**影響：** 中  
**緩解措施：** 
- 使用 `ResponseEntity` 明確控制回應
- 考慮實作 `@ControllerAdvice` 進行全域異常處理
- 確保錯誤回應格式一致

---

## 附錄

### A. 參考資源

- [Spring Boot 官方文件](https://spring.io/projects/spring-boot)
- [Spring Web MVC 文件](https://docs.spring.io/spring-framework/docs/current/reference/html/web.html)
- [Maven 官方文件](https://maven.apache.org/guides/)
- [Java BigDecimal 最佳實踐](https://docs.oracle.com/javase/8/docs/api/java/math/BigDecimal.html)

### B. 版本資訊

| 元件 | .NET Core 版本 | Java/Spring Boot 版本 |
|------|---------------|----------------------|
| 框架 | ASP.NET Core 6+ | Spring Boot 3.x |
| 語言 | C# 10+ | Java 17+ |
| 建置工具 | .NET CLI | Maven 3.8+ |

### C. 聯絡資訊

**專案負責人：** ChrisIdomywant  
**GitHub Repository：** https://github.com/ChrisIdomywant/modernization-demo  
**相關 Issue：** #1

---

**文件狀態：** ✅ 已完成  
**最後更新：** 2026-03-31  
**審核者：** 待審核
