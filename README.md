# ParaBank – Selenium + Cucumber (BDD) + REST Assured

[![Selenium Cucumber Tests](../../actions/workflows/tests.yml/badge.svg)](../../actions/workflows/tests.yml)

BDD test automation of **ParaBank**, a realistic online banking application, with
**Java 21, Selenium 4, Cucumber 7, TestNG and REST Assured**.

> Portfolio project by **Amine Admane** – QA / Test Automation.
> Live test report (Allure): [amineadmane.fr/parabank-selenium-cucumber](https://amineadmane.fr/selenium-cucumber-parabank/)

---

## What this project demonstrates

| Skill | Where to look |
|---|---|
| **BDD with Gherkin** | [`features/`](src/test/resources/features) – business-readable scenarios: `Background`, `Scenario Outline`, `Examples`, data tables, tags |
| **Selenium 4 + Page Object Model** | [`pages/`](src/test/java/com/amineadmane/parabank/pages) – explicit waits only, AJAX-aware helpers |
| **Dependency injection** | PicoContainer shares a fresh `TestContext` between step classes for each scenario |
| **API testing with REST Assured** | [`ParaBankApiTest`](src/test/java/com/amineadmane/parabank/apitests/ParaBankApiTest.java) – 12 tests, TestNG data providers |
| **UI ↔ back-end verification** | UI scenarios check balances, accounts and profiles through the REST API |
| **Fast test data setup** | New customers are created over HTTP in milliseconds, not through the UI |
| **Money handled correctly** | `BigDecimal` everywhere, balance deltas checked before/after each transaction |
| **Parallel execution** | Scenarios run in parallel threads, fully isolated |
| **Cross-browser** | Chrome and Firefox (Edge supported) – drivers managed by Selenium Manager |
| **Docker** | CI starts a private ParaBank container for each job: stable and isolated |
| **CI/CD** | [GitHub Actions](.github/workflows/tests.yml) and an equivalent [Jenkinsfile](Jenkinsfile) |
| **Reporting** | Cucumber HTML report + Allure (with screenshots on failure and every HTTP call) |
| **Documentation** | [`docs/TEST_CASES_EXPLAINED.md`](docs/TEST_CASES_EXPLAINED.md) – every test explained |

## Test coverage

**34 test cases – 56 executions per run** (UI scenarios × 2 browsers).

| Suite | Cases | Content |
|---|---|---|
| Registration | 9 | Valid signup checked in the back-end, password mismatch, duplicate username, 6 mandatory fields |
| Login | 4 | Login/logout, 3 invalid credential combinations |
| Accounts | 3 | Overview balance = API balance, open CHECKING and SAVINGS accounts |
| Transfer | 1 | Debit and credit of the exact amount, transaction history |
| Bill pay | 2 | Payment debits the account, mismatched account numbers refused |
| Loan | 2 | Approved vs denied depending on down payment |
| Profile | 1 | Contact information update verified in the back-end |
| API (REST Assured) | 12 | Auth, customers, accounts, transfers, bill pay, loans, error handling |

## Example scenario

```gherkin
Scenario: A transfer debits one account and credits the other by the same amount
  When I transfer $50.00 from my "main" account to my "savings" account
  Then I see the confirmation "Transfer Complete!"
  And the confirmation shows $50.00 from "main" to "savings"
  And the "main" account balance decreased by $50.00
  And the "savings" account balance increased by $50.00
  And the "savings" account history contains a "Funds Transfer Received" of $50.00
```

## Project structure

```
src/test/
├── java/com/amineadmane/parabank/
│   ├── api/          # REST Assured client (also used for test data and back-end checks)
│   ├── apitests/     # API test class (TestNG)
│   ├── config/       # Configuration (base URL, browser, headless)
│   ├── context/      # TestContext shared by step classes (PicoContainer)
│   ├── data/         # Unique test user factory
│   ├── driver/       # WebDriver factory
│   ├── model/        # JSON models (records): Customer, Account, Transaction, LoanResponse
│   ├── pages/        # Page Object Model
│   ├── runners/      # Cucumber + TestNG runner (parallel)
│   └── steps/        # Step definitions and hooks
└── resources/features/   # Gherkin feature files
```

## Run it locally

Requirements: JDK 21, Maven, Chrome or Firefox. Docker is optional but recommended.

```bash
# Option 1 – private ParaBank in Docker (recommended)
docker compose up -d
mvn test -Dbase.url=http://localhost:8080/parabank

# Option 2 – public demo site (default)
mvn test

# Useful options
mvn test -Dsuite=testng-api.xml                  # API tests only
mvn test -Dsuite=testng-ui.xml                   # UI scenarios only
mvn test -Dcucumber.filter.tags="@smoke"         # only smoke scenarios
mvn test -Dbrowser=firefox -Dheadless=false      # watch Firefox run the tests
mvn test -Dthreads=4                             # more parallel threads
```

Reports: `target/cucumber-report/index.html` and `allure serve target/allure-results`.

## CI pipeline

```
push / PR / weekday schedule
        │
        ▼
API tests  (ParaBank in Docker)
        │
   ┌────┴─────┐
   ▼          ▼
UI Chrome  UI Firefox   (ParaBank in Docker, scenarios in parallel)
   └────┬─────┘
        ▼
Allure report → GitHub Pages
```

## Design decisions

- **Why Cucumber?** Scenarios are written in business language, so product owners and manual testers can read, review and propose them. The feature files are living documentation of the expected behaviour.
- **Why a private ParaBank in Docker for CI?** The public demo is shared and its data is reset by other users. A container per job gives a clean, predictable environment and no load on the public site.
- **Why check the back-end from UI scenarios?** A green confirmation message does not prove the money moved. Each money scenario checks balances through the API before and after.
- **Why no implicit wait?** Mixing implicit and explicit waits causes unpredictable timeouts. Every wait is explicit and targeted, which keeps tests fast and stable on an AJAX-heavy application.
