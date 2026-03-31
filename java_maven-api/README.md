# 凱基銀行帳戶查詢 API - Java/Spring Boot 版本

## 專案說明

這是從 .NET Core 遷移到 Java/Spring Boot 的現代化版本，使用 Maven 作為建置工具，Java 17 作為執行環境。

## 技術架構

- **Java 版本**: Java 17
- **框架**: Spring Boot 3.2.0
- **建置工具**: Maven
- **API 風格**: RESTful API

## 專案結構

```
java_maven-api/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/kgi/bank/account/
│   │   │       ├── AccountApiApplication.java    # 主程式入口
│   │   │       ├── controller/
│   │   │       │   └── AccountController.java    # REST API 控制器
│   │   │       ├── service/
│   │   │       │   └── AccountService.java       # 業務邏輯服務
│   │   │       └── model/
│   │   │           └── Transaction.java          # 交易資料模型
│   │   └── resources/
│   │       └── application.properties            # 應用程式配置
│   └── test/
│       └── java/
└── pom.xml                                       # Maven 專案配置
```

## 執行方式

### 前置需求
- Java 17 或更高版本
- Maven 3.6 或更高版本

### 啟動應用程式

```bash
# 使用 Maven 執行
mvn spring-boot:run

# 或先編譯後執行
mvn clean package
java -jar target/account-api-1.0.0.jar
```

應用程式將在 `http://localhost:8080` 啟動

## API 端點

### 1. 查詢帳戶餘額
```bash
GET /api/account/{accountId}/balance

# 範例
curl http://localhost:8080/api/account/ACC001/balance
```

**回應範例:**
```json
{
  "accountId": "ACC001",
  "balance": 50000.00,
  "currency": "TWD"
}
```

### 2. 查詢交易記錄
```bash
GET /api/account/{accountId}/transactions

# 範例
curl http://localhost:8080/api/account/ACC001/transactions
```

**回應範例:**
```json
[
  {
    "date": "2024-03-16T...",
    "amount": -500,
    "description": "ATM 提款",
    "balance": 50000.00
  }
]
```

## 測試帳戶

| 帳號 | 戶名 | 餘額 (TWD) |
|------|------|-----------|
| ACC001 | 張先生 | 50,000.00 |
| ACC002 | 李小姐 | 120,000.00 |
| ACC003 | 王先生 | 8,500.50 |

## .NET Core 到 Java/Spring Boot 對照

| .NET Core | Java/Spring Boot |
|-----------|------------------|
| `Program.cs` | `AccountApiApplication.java` |
| `Controller` | `@RestController` |
| `Service` (Singleton) | `@Service` |
| `IActionResult` | `ResponseEntity<?>` |
| `decimal` | `BigDecimal` |
| `DateTime` | `LocalDateTime` |
| `Dictionary<K,V>` | `Map<K,V>` / `HashMap<K,V>` |
| `.csproj` | `pom.xml` |
| `dotnet run` | `mvn spring-boot:run` |

## 主要差異說明

1. **依賴注入**: .NET Core 使用建構函式注入，Spring Boot 使用 `@Autowired` 或建構函式注入
2. **路由定義**: .NET Core 使用 `[Route]` 屬性，Spring Boot 使用 `@RequestMapping` 和 `@GetMapping`
3. **CORS 設定**: .NET Core 在 `Program.cs` 中設定，Spring Boot 使用 `@CrossOrigin` 註解
4. **數值精度**: .NET Core 的 `decimal` 對應 Java 的 `BigDecimal`，避免浮點數精度問題
5. **日期時間**: .NET Core 的 `DateTime` 對應 Java 的 `LocalDateTime`

## 開發注意事項

- 使用 `BigDecimal` 處理金額，避免精度問題
- 遵循 Spring Boot 的分層架構：Controller → Service → Model
- 使用 `@RestController` 自動序列化 JSON 回應
- 配置檔案使用 `application.properties` 或 `application.yml`

---

**Made with Bob AI** 🤖