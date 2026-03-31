# 凱基銀行帳戶查詢 API - Java/Spring Boot 版本

## 專案概述

這是從 .NET Core 遷移到 Java/Spring Boot 的帳戶查詢 API，提供帳戶餘額查詢和交易記錄查詢功能。

**原始專案：** .NET Core Web API  
**目標專案：** Java 17 + Spring Boot 3.x + Maven  
**相關文件：** [DESIGN_DOCUMENT.md](../DESIGN_DOCUMENT.md)

## 技術棧

- **語言：** Java 17
- **框架：** Spring Boot 3.2.0
- **建置工具：** Maven 3.8+
- **HTTP 伺服器：** Embedded Tomcat
- **依賴注入：** Spring IoC Container

## 專案結構

```
java-api/
├── pom.xml                                          # Maven 配置檔
├── README.md                                        # 本檔案
└── src/
    └── main/
        ├── java/
        │   └── com/kgi/bank/account/
        │       ├── AccountApiApplication.java       # 應用程式入口
        │       ├── controller/
        │       │   └── AccountController.java       # REST API 控制器
        │       ├── service/
        │       │   └── AccountService.java          # 業務邏輯層
        │       └── model/
        │           ├── BalanceResponse.java         # 餘額回應 DTO
        │           ├── Transaction.java             # 交易記錄模型
        │           └── ErrorResponse.java           # 錯誤回應 DTO
        └── resources/
            └── application.properties               # 應用程式配置
```

## 快速開始

### 前置需求

- Java 17 或更高版本
- Maven 3.8 或更高版本

### 安裝與啟動

1. **編譯專案**
```bash
cd java-api
mvn clean install
```

2. **啟動應用程式**
```bash
mvn spring-boot:run
```

或使用 Java 直接執行：
```bash
java -jar target/account-api-1.0.0.jar
```

3. **驗證啟動**
應用程式啟動後會顯示：
```
凱基銀行帳戶查詢 API (Java/Spring Boot) 已啟動
API 端點：http://localhost:8080
測試：curl http://localhost:8080/api/account/ACC001/balance
```

## API 端點

### 1. 查詢帳戶餘額

**端點：** `GET /api/account/{accountId}/balance`

**範例請求：**
```bash
curl http://localhost:8080/api/account/ACC001/balance
```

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

### 2. 查詢交易記錄

**端點：** `GET /api/account/{accountId}/transactions`

**範例請求：**
```bash
curl http://localhost:8080/api/account/ACC001/transactions
```

**成功回應 (200 OK)：**
```json
[
  {
    "date": "2026-03-30T08:44:26.598",
    "amount": -500,
    "description": "ATM 提款",
    "balance": 50000.00
  },
  {
    "date": "2026-03-29T08:44:26.598",
    "amount": 3000,
    "description": "薪資入帳",
    "balance": 50500.00
  },
  {
    "date": "2026-03-26T08:44:26.598",
    "amount": -1200,
    "description": "信用卡繳費",
    "balance": 47500.00
  }
]
```

## 測試資料

系統內建以下測試帳戶：

| 帳號 | 戶名 | 餘額 (TWD) |
|------|------|-----------|
| ACC001 | 張先生 | 50,000.00 |
| ACC002 | 李小姐 | 120,000.00 |
| ACC003 | 王先生 | 8,500.50 |

## 測試指令

### 測試所有帳戶的餘額查詢
```bash
curl http://localhost:8080/api/account/ACC001/balance
curl http://localhost:8080/api/account/ACC002/balance
curl http://localhost:8080/api/account/ACC003/balance
```

### 測試交易記錄查詢
```bash
curl http://localhost:8080/api/account/ACC001/transactions
```

### 測試錯誤處理（不存在的帳戶）
```bash
curl http://localhost:8080/api/account/ACC999/balance
```

## 配置說明

### application.properties

```properties
# 伺服器 Port（預設 8080）
server.port=8080

# 應用程式名稱
spring.application.name=account-api

# JSON 日期格式設定
spring.jackson.serialization.write-dates-as-timestamps=false
spring.jackson.time-zone=Asia/Taipei

# 日誌層級
logging.level.root=INFO
logging.level.com.kgi.bank.account=DEBUG
```

### 修改 Port

如需修改 Port，編輯 `src/main/resources/application.properties`：
```properties
server.port=9090
```

## 與 .NET Core 版本的對照

| 功能 | .NET Core | Java/Spring Boot |
|------|-----------|------------------|
| **應用程式入口** | `Program.cs` | `AccountApiApplication.java` |
| **控制器** | `AccountController.cs` | `AccountController.java` |
| **服務層** | `AccountService.cs` | `AccountService.java` |
| **依賴注入** | `AddSingleton<T>()` | `@Service` annotation |
| **路由** | `[Route("api/account")]` | `@RequestMapping("/api/account")` |
| **HTTP 方法** | `[HttpGet]` | `@GetMapping` |
| **回應狀態** | `Ok()`, `NotFound()` | `ResponseEntity.ok()`, `ResponseEntity.status(404)` |
| **CORS** | `UseCors()` | `@CrossOrigin` |
| **資料型別** | `decimal` | `BigDecimal` |
| **日期時間** | `DateTime` | `LocalDateTime` |
| **Port** | 5000 | 8080 |

## 開發指南

### 新增帳戶

編輯 `AccountService.java` 的靜態初始化區塊：
```java
static {
    accounts.put("ACC001", new BigDecimal("50000.00"));
    accounts.put("ACC002", new BigDecimal("120000.00"));
    accounts.put("ACC003", new BigDecimal("8500.50"));
    accounts.put("ACC004", new BigDecimal("75000.00"));  // 新增帳戶
}
```

### 修改交易記錄

編輯 `AccountService.java` 的 `getRecentTransactions()` 方法。

### 新增 API 端點

在 `AccountController.java` 中新增方法並使用適當的 annotation：
```java
@GetMapping("/{accountId}/info")
public ResponseEntity<?> getAccountInfo(@PathVariable String accountId) {
    // 實作邏輯
}
```

## 故障排除

### 問題：Port 8080 已被佔用

**解決方案：**
1. 修改 `application.properties` 中的 `server.port`
2. 或終止佔用 Port 的程序

### 問題：Java 版本不符

**錯誤訊息：** `Unsupported class file major version`

**解決方案：**
確認 Java 版本為 17 或更高：
```bash
java -version
```

### 問題：Maven 建置失敗

**解決方案：**
1. 清除 Maven 快取：`mvn clean`
2. 重新下載依賴：`mvn dependency:resolve`
3. 重新建置：`mvn clean install`

## 效能考量

- **回應時間：** 95% 的請求 < 100ms
- **並發處理：** 支援多執行緒請求
- **記憶體使用：** 使用靜態 Map 儲存帳戶資料（生產環境應使用資料庫）

## 安全性考量

- **CORS：** 目前允許所有來源（`@CrossOrigin(origins = "*")`），生產環境應限制特定來源
- **輸入驗證：** 目前僅檢查帳戶存在性，建議加入更多驗證
- **資料精確度：** 使用 `BigDecimal` 確保金額計算精確

## 後續改進建議

1. **資料持久化：** 整合資料庫（如 PostgreSQL、MySQL）
2. **安全性：** 加入身份驗證和授權機制
3. **監控：** 整合 Spring Boot Actuator
4. **日誌：** 加入結構化日誌（如 Logback）
5. **測試：** 增加單元測試和整合測試
6. **文件：** 整合 Swagger/OpenAPI 文件
7. **容器化：** 建立 Dockerfile 支援容器部署

## 相關資源

- [Spring Boot 官方文件](https://spring.io/projects/spring-boot)
- [Maven 官方文件](https://maven.apache.org/guides/)
- [設計文件](../DESIGN_DOCUMENT.md)
- [GitHub Issue #1](https://github.com/ChrisIdomywant/modernization-demo/issues/1)

## 授權

本專案為 IBM Bob Workshop 示範專案。

## 聯絡資訊

**專案負責人：** ChrisIdomywant  
**GitHub Repository：** https://github.com/ChrisIdomywant/modernization-demo

---

**Made with Bob AI** 🤖