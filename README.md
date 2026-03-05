<p align="center">
  <h1 align="center">💧 Dropify</h1>
  <p align="center">
    <b>Real-time price tracking & drop alert system for Turkey's top e-commerce platforms</b>
  </p>
  <p align="center">
    <img src="https://img.shields.io/badge/Spring%20Boot-4.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" />
    <img src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" />
    <img src="https://img.shields.io/badge/PostgreSQL-15-316192?style=for-the-badge&logo=postgresql&logoColor=white" />
    <img src="https://img.shields.io/badge/Redis-DC382D?style=for-the-badge&logo=redis&logoColor=white" />
    <img src="https://img.shields.io/badge/RabbitMQ-FF6600?style=for-the-badge&logo=rabbitmq&logoColor=white" />
    <img src="https://img.shields.io/badge/Keycloak-4D4D4D?style=for-the-badge&logo=keycloak&logoColor=white" />
    <img src="https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white" />
    <img src="https://img.shields.io/badge/Selenium-43B02A?style=for-the-badge&logo=selenium&logoColor=white" />
  </p>
</p>

---

## 📖 About

**Dropify** is a backend service that lets users search for products across **Trendyol**, **Hepsiburada**, and **Amazon**, track their prices, and receive **instant email alerts** when prices drop below a target threshold. It leverages web scraping, message queues, caching, and scheduled jobs to deliver a fully automated price-monitoring pipeline.

---

## ✨ Features

| Feature | Description |
|---|---|
| 🔍 **Multi-Platform Search** | Search products simultaneously on Trendyol, Hepsiburada, and Amazon from a single API call |
| 📊 **Price Tracking** | Select and track products with customizable target prices |
| 📬 **Email Alerts** | Get notified via email the moment a tracked product's price drops |
| ⏱️ **Scheduled Checks** | Automatic periodic price checks powered by Spring Scheduler + RabbitMQ |
| 🔐 **OAuth2 / Keycloak Auth** | Secure API endpoints with JWT-based authentication via Keycloak |
| ⚡ **Redis Caching** | Temporary search results cached in Redis for fast product selection |
| 🐇 **RabbitMQ Messaging** | Asynchronous price-check jobs distributed via RabbitMQ queues |
| 🐳 **Docker Ready** | One-command deployment with Docker Compose |

---

## 🏗️ Architecture

```
┌──────────────┐        ┌──────────────┐        ┌──────────────┐
│   Trendyol   │        │ Hepsiburada  │        │    Amazon    │
│   Scraper    │        │   Scraper    │        │   Scraper    │
└──────┬───────┘        └──────┬───────┘        └──────┬───────┘
       │                       │                       │
       └───────────┬───────────┘───────────┬───────────┘
                   │                       │
                   ▼                       ▼
           ┌──────────────┐        ┌──────────────┐
           │   Selenium   │        │    Jsoup     │
           │  WebDriver   │        │   Parser     │
           └──────┬───────┘        └──────┬───────┘
                  │                       │
                  └───────────┬───────────┘
                              ▼
                   ┌─────────────────────┐
                   │   ProductService    │
                   │  (Search & Select)  │
                   └─────────┬───────────┘
                  ┌──────────┼──────────┐
                  ▼          ▼          ▼
          ┌────────────┐ ┌────────┐ ┌──────────────┐
          │   Redis    │ │ Postgre│ │  RabbitMQ    │
          │  (Cache)   │ │   SQL  │ │  (Queue)     │
          └────────────┘ └────────┘ └──────┬───────┘
                                           ▼
                                ┌─────────────────────┐
                                │ PriceCheckerService  │
                                │ (RabbitMQ Consumer)  │
                                └─────────┬───────────┘
                                          ▼
                                ┌─────────────────────┐
                                │   EmailService      │
                                │ (Price Drop Alert)  │
                                └─────────────────────┘
```

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Java 17 |
| **Framework** | Spring Boot 4.0.1 |
| **ORM** | Spring Data JPA / Hibernate |
| **Database** | PostgreSQL 15 |
| **Caching** | Redis |
| **Message Broker** | RabbitMQ (Spring AMQP) |
| **Authentication** | Keycloak (OAuth2 Resource Server / JWT) |
| **Web Scraping** | Selenium WebDriver + Jsoup |
| **Email** | Spring Mail (Gmail SMTP) |
| **Build Tool** | Maven |
| **Containerization** | Docker & Docker Compose |
| **Utilities** | Lombok, MapStruct |

---

## 📁 Project Structure

```
src/main/java/com/alituran/
├── config/
│   ├── RabbitMQConfig.java        # RabbitMQ exchange, queue & binding setup
│   ├── RedisConfig.java           # Redis connection & serialization config
│   ├── SchedulerConfig.java       # Enables scheduled tasks
│   ├── SecurityConfig.java        # OAuth2/JWT security filter chain
│   └── WebDriverConfig.java       # Selenium WebDriver bean configuration
├── controller/
│   └── ProductController.java     # REST endpoints for search & selection
├── dto/
│   ├── KeycloakEventDto.java      # Keycloak webhook event payload
│   ├── ProductDto.java            # Product data transfer object
│   ├── SearchResponse.java        # Aggregated search results + request ID
│   ├── SelectionRequest.java      # Product selection input
│   └── SelectionResponse.java     # Product selection confirmation
├── entity/
│   ├── Product.java               # Product JPA entity (tracks price, target, platform)
│   └── User.java                  # User JPA entity (linked to Keycloak)
├── enums/
│   └── Platform.java              # TRENDYOL, HEPSIBURADA, AMAZON
├── repository/
│   ├── ProductRepository.java     # Product database queries
│   └── UserRepository.java        # User database queries
├── service/
│   ├── AmazonScrapperService.java     # Amazon product scraper
│   ├── HepsiburadaScrapperService.java# Hepsiburada product scraper
│   ├── TrendyolScrapperService.java   # Trendyol product scraper
│   ├── ProductService.java            # Core business logic (search, select, schedule)
│   ├── PriceCheckerService.java       # RabbitMQ consumer – checks & compares prices
│   ├── RedisService.java              # Redis get/set operations
│   ├── EmailService.java              # Sends price drop alert emails
│   └── UserService.java              # User management & Keycloak sync
└── utils/
    └── RabbitMQConstants.java         # Queue, exchange & routing key constants
```

---

## 🚀 Getting Started

### Prerequisites

- **Java 17+**
- **Maven 3.9+**
- **Docker & Docker Compose** (for containerized setup)
- **Keycloak** instance with a realm named `dropify`
- **Redis** server
- **RabbitMQ** server

### 1️⃣ Clone the Repository

```bash
git clone https://github.com/<your-username>/Dropify.git
cd Dropify
```

### 2️⃣ Configure Environment

Update `src/main/resources/application.properties` with your own credentials:

```properties
# PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/postgres
spring.datasource.username=postgres
spring.datasource.password=<your-password>

# Redis
spring.data.redis.host=localhost
spring.data.redis.port=6379

# Email (Gmail SMTP)
spring.mail.username=<your-email>
spring.mail.password=<your-app-password>

# Keycloak
spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:9090/realms/dropify
```

### 3️⃣ Run with Docker Compose

The `docker-compose.yml` spins up **PostgreSQL**, **Selenium Chrome**, and the **Spring Boot app**:

```bash
# Build the JAR first
./mvnw clean package -DskipTests

# Start all services
docker compose up --build
```

The application will be available at `http://localhost:8080`.

### 4️⃣ Run Locally (without Docker)

Make sure PostgreSQL, Redis, RabbitMQ, and Keycloak are running locally, then:

```bash
./mvnw spring-boot:run
```

---

## 📡 API Endpoints

All endpoints require a valid **JWT Bearer token** from Keycloak.

### 🔍 Search Products

```http
POST /searchproduct?title={productName}
```

Searches across all three platforms and returns aggregated results with a `requestId`.

**Response:**
```json
{
  "requestId": "550e8400-e29b-41d4-a716-446655440000",
  "products": [
    {
      "name": "Apple AirPods Pro 2",
      "currentPrice": "4.999,00",
      "platform": "TRENDYOL",
      "secretUrl": "https://...",
      "createdAt": "2026-03-05T21:00:00"
    }
  ]
}
```

### ✅ Select & Track Product

```http
POST /selectproduct
Content-Type: application/json

{
  "requestId": "550e8400-e29b-41d4-a716-446655440000",
  "index": 0,
  "targetPrice": 3999.99,
  "isActive": true
}
```

Saves the selected product for tracking. When the price drops below `targetPrice`, you'll receive an email alert.

**Response:**
```json
{
  "description": "Product selection was successful.",
  "productName": "Apple AirPods Pro 2",
  "price": "4.999,00",
  "url": "https://..."
}
```

---

## ⚙️ How It Works

1. **Search** → User sends a product name → Scrapers crawl Trendyol, Hepsiburada & Amazon simultaneously → Results are cached in Redis for 10 minutes and returned with a unique `requestId`.

2. **Select** → User picks a product by `requestId` + `index` → Product is saved to PostgreSQL with the user's target price.

3. **Monitor** → A scheduled job runs every **60 seconds**, querying products due for a price check and publishing them to RabbitMQ.

4. **Check** → `PriceCheckerService` consumes messages from the queue, re-scrapes the product page, and compares the new price with the stored price.

5. **Alert** → If the new price is lower, an email notification is sent to the user with a direct link to the product.

---

## 🐳 Docker Services

| Service | Image | Port | Purpose |
|---|---|---|---|
| `db` | `postgres:15` | `5432` | PostgreSQL database |
| `chrome` | `selenium/standalone-chrome` | `4444` | Headless Chrome for web scraping |
| `app` | Custom (Dockerfile) | `8080` | Spring Boot application |

> **Note:** Redis, RabbitMQ, and Keycloak need to be set up separately or added to the compose file.

---

## 🔒 Security

- API is secured with **OAuth2 Resource Server** using JWT tokens.
- **Keycloak** manages user authentication and issues tokens.
- Users are automatically synced from Keycloak to the local database on first API interaction.

---

## 📧 Email Notifications

Price drop alerts are sent via **Gmail SMTP** with the following details:

- **Subject:** `Price Drop Alert: {Product Name}`
- **Body:** Previous price, new price (in TL), and a direct link to the product page.

> 💡 Use a [Gmail App Password](https://support.google.com/accounts/answer/185833) for the `spring.mail.password` field.

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'feat: add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

---

<p align="center">
  Made with ❤️ by <a href="https://github.com/alituran">alituran</a>
</p>
