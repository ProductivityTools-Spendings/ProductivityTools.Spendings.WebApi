# ProductivityTools.Spendings.WebApi

Spring Boot REST API for the **ProductivityTools Spendings** (Family Expenses) platform. It ingests raw bank and e-commerce notifications, parses and enriches transactions, reconciles bank statements, and serves analytics and reporting endpoints.

## Tech Stack

- **Java 21** & **Spring Boot 4** (Web MVC, JDBC, Security, OAuth2 Resource Server)
- **PostgreSQL** with **Flyway** schema migrations
- **Jsoup** for HTML e-mail and bank statement parsing
- **Gradle** build system
- **Firebase Authentication** (JWT validation with allow-listed verified e-mails)

## Core Features

- **E-mail Ingestion & Parsing**
  - Ingests raw mBank HTML attachments (`POST /api/emails/raw`) and Allegro HTML e-mails (`POST /api/allegro/emails/raw`).
  - Parses mBank notifications into transactions (`spendings`), account balances (`account_balances`), and card pre-authorizations (`card_authorizations`).
  - Parses Allegro notifications into purchases, items, refunds, and withdrawals, and links them to matching bank transactions.
  - Supports browsing, downloading, and deleting stored mBank raw e-mails (cascading derived records for clean re-import).
- **Enrichment & Categorization**
  - Maps accounts, categories, category groups, custom category colors, and account-based category rules.
  - Links card pre-authorizations to settled card bookings.
  - Detects and marks duplicate transactions and links expense/refund pairs.
  - Converts foreign-currency transactions to PLN using NBP D-1 exchange rates.
- **Bank Statement Reconciliation**
  - Parses uploaded mBank HTML statements (handling UTF-8 and ISO-8859-2 encodings).
  - Matches statement operations against e-mail-derived transactions, highlights discrepancies, and lets users link, import, or ignore operations.
- **Reporting & Hygiene**
  - Monthly spending by category and category group, drill-down transaction lists, cumulative daily spending, 12-month moving annual totals (MAT), cashflow, recurring payments, and data hygiene metrics.

## Configuration

All runtime secrets and environment-specific settings are supplied via environment variables (never committed to source control), including:
- Database connection URL and credentials
- Firebase project ID and allowed user e-mail list
- Allowed CORS origins and server port

## Local Development

```bash
# Run unit tests
./gradlew test

# Build executable JAR
./gradlew build
```

## Related Repositories

- **Architecture Overview:** [ProductivityTools-Spendings.github.io](https://github.com/ProductivityTools-Spendings/ProductivityTools-Spendings.github.io)
- **Frontend Web App:** [ProductivityTools.Spendings.WebApp](https://github.com/ProductivityTools-Spendings/ProductivityTools.Spendings.WebApp)
- **mBank Importer:** [ProductivityTools.Spendings.mBank](https://github.com/ProductivityTools-Spendings/ProductivityTools.Spendings.mBank)
- **Allegro Importer:** [ProductivityTools.Spendings.Allegro](https://github.com/ProductivityTools-Spendings/ProductivityTools.Spendings.Allegro)
