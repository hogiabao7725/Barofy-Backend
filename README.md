# Barofy Backend

RESTful API backend for **Barofy** — a tech and smart accessories e-commerce platform built with **Java 21**, **Spring Boot**, **PostgreSQL (pgvector)**, **Redis**, **Stripe**, **Cloudflare R2**, and a **LangChain4j** RAG AI shopping assistant.

> **Companion Frontend:** [Barofy-Frontend](https://github.com/hogiabao7725/Barofy-Frontend) *(Mobile app & planned Web client)*

---

## Architecture

![Barofy Backend Architecture](docs/architecture/architecture.png)

---

## Features

- **Authentication & Security:** Stateless JWT authentication with refresh token rotation, Redis-backed token revocation on logout, role-based access control (Customer, Admin, and guest access for AI chat).
- **Product Catalog & Discovery:** Category and product management, dynamic filtering and sorting via JPA Specifications, and verified-purchase product reviews.
- **Shopping Cart, Wishlist & Addresses:** Persistent shopping cart, wishlist management, and customer shipping address book.
- **Order Lifecycle & Payments:** Server-side order pricing calculation, atomic inventory deduction, Stripe PaymentIntents with signature-verified webhooks (payments & refunds), customer cancellation, and scheduled expiration cleanup for unpaid orders.
- **AI Shopping Assistant:**
  - **Policy RAG:** Answers store policy, warranty, and FAQ questions from Markdown knowledge documents stored in `pgvector`.
  - **Real-Time Tool Calling:** Searches products semantically with live pricing and stock status, and looks up authenticated customer orders and order details.
  - **UI Card Responses & Auto-Sync:** Returns structured responses for mobile product/order cards, with asynchronous event-driven vector updates whenever products change.
- **Media Storage:** Product image uploads and public URL resolution backed by Cloudflare R2.

---

## Tech Stack

| Category | Technology |
| :--- | :--- |
| **Core** | Java 21, Spring Boot 4.1, Gradle |
| **Database & Migration** | PostgreSQL 16 (pgvector), Spring Data JPA, Flyway |
| **Cache & Security** | Redis 7, Spring Security, JWT |
| **AI & Vector Search** | LangChain4j, Google Gemini, pgvector |
| **Payments** | Stripe Java SDK |
| **Object Storage** | Cloudflare R2 (AWS S3 SDK) |
| **Docs, Mapping & Testing** | SpringDoc OpenAPI (Swagger), MapStruct, JUnit 5, Mockito |

---

## Getting Started

### Prerequisites
- **Docker & Docker Compose**, or **Java 21**, **PostgreSQL 16** (`pgvector`), and **Redis 7**
- API credentials for **Google Gemini**, **Stripe**, and **Cloudflare R2**

### 1. Configure Environment
```bash
cp .env.example .env
```
Fill in your credentials in `.env` (PostgreSQL, Redis, `JWT_SECRET`, R2, Stripe, and `GEMINI_API_KEY`).

### 2. Run with Docker Compose (Recommended)
```bash
docker compose up --build
```
Starts **PostgreSQL (`pgvector`)**, **Redis**, and **Backend** on port `8080` with Flyway migrations running automatically.

### 3. Run Locally with Gradle
Ensure PostgreSQL (with `pgvector` extension) and Redis are running, then:
```bash
./gradlew bootRun
```

### 4. Run Tests
```bash
./gradlew test
```

---

## Project Structure

```text
backend/
├── Dockerfile
├── docker-compose.yml
├── build.gradle.kts
└── src/
    ├── main/java/com/hogiabao7725/barofy/
    │   ├── ai/            # LangChain4j config, ingesters, @AiService, and AI tools
    │   ├── config/        # Async, Scheduling, OpenAPI, S3, Stripe, and properties
    │   ├── controller/    # REST controllers & Stripe webhook endpoint
    │   ├── dto/           # Request/response records
    │   ├── entity/        # JPA entities
    │   ├── event/         # Domain events
    │   ├── exception/     # Global exception handling & error codes
    │   ├── mapper/        # MapStruct mappers
    │   ├── repository/    # Spring Data JPA repositories & Specifications
    │   ├── scheduler/     # Background scheduled jobs
    │   ├── security/      # Spring Security config, JWT filter & principal
    │   └── service/       # Business logic interfaces & implementations
    ├── main/resources/
    │   ├── application.yaml
    │   ├── db/migration/  # Flyway SQL migrations
    │   └── rag/           # Knowledge base Markdown docs
    └── test/              # Unit & specification tests
```

## Project Status

The core backend is largely complete, covering the main e-commerce flows, Stripe checkout and webhooks, Cloudflare R2 media handling, and the LangChain4j AI assistant. Small refinements and a few finishing features are still being added to round out the project.

This repository is also shared as a practical reference for building a Spring Boot backend with RAG and AI tool calling.

---

## Contributing

Contributions, bug reports, and improvement ideas are always welcome. This project is open as a learning reference, and any feedback that helps make it cleaner or more reliable is appreciated.

### Reporting Issues & Feedback

If you run into a bug, notice a confusing setup step, or have an idea to improve the backend, feel free to open an **Issue** with clear details or steps to reproduce.

### How to Contribute (Pull Requests)

1. **Fork** the repository.
2. **Create a branch** for your change (`git checkout -b feat/your-feature-name`).
3. **Commit** your changes with clear, descriptive messages.
4. **Push** to your branch and open a **Pull Request** explaining what you changed and why.

### Frontend Repository

Since my main focus is backend development, the companion frontend is moving at a steadier pace—the mobile app is nearly complete, while the web version is planned for later.

If you are interested in seeing how this API connects to the client or want to explore/contribute there as well, check out **[Barofy-Frontend](https://github.com/hogiabao7725/Barofy-Frontend)**.

---

## License

This project is licensed under the [MIT License](LICENSE).
