# Test Cases Explained

This document describes every automated test in this project: **what** it checks, **how** it works,
and **why** it matters.

**In numbers:** 34 test cases, 56 executions per run.
22 Cucumber scenarios run on 2 browsers (Chrome, Firefox) = 44 executions, plus 12 API tests.

---

## Contents

1. [How the tests are built](#1-how-the-tests-are-built)
2. [UI scenarios (Cucumber + Selenium)](#2-ui-scenarios-cucumber--selenium)
3. [API tests (REST Assured + TestNG)](#3-api-tests-rest-assured--testng)
4. [Test environment and CI](#4-test-environment-and-ci)
5. [Problems met and how they were solved](#5-problems-met-and-how-they-were-solved)

---

## 1. How the tests are built

**BDD with Gherkin.** Each feature file describes one business capability with a user story
("As a… I want… So that…") and scenarios written in plain English with `Given / When / Then`.
They use `Background` (steps shared by every scenario of a feature), `Scenario Outline` with
`Examples` (one scenario, several data sets), vertical **data tables** (form data) and **tags**
(`@smoke`, `@regression`, `@ui`, and one tag per feature) to select what to run.

**Step definitions and dependency injection.** Steps are implemented in Java classes grouped by domain.
They share the scenario state (current user, accounts, balances, browser) through a `TestContext`
object injected by **PicoContainer**. A new context is created for every scenario, so scenarios are
isolated even when they run in parallel.

**Page Object Model with explicit waits.** Every page is a class (`pages/`). ParaBank loads most data
with AJAX, so the base page offers helpers that wait for the right condition: a dropdown that contains
the wanted option, a result that is visible **and** filled, a visible title among several hidden ones.
No implicit wait and no `Thread.sleep`.

**Test data through HTTP.** ParaBank has no API to create customers, so the setup posts the
registration form over HTTP with REST Assured. A new unique customer is ready in milliseconds, then its
first account is fetched with the API and remembered as the `"main"` account.

**Back-end verification.** Money scenarios read balances through the REST API before and after the
action and compare the difference with the amount, using `BigDecimal` (never `double` for money).

**Evidence on failure.** A hook attaches a screenshot and the current URL to the report when a scenario
fails. Every HTTP request and response of the API client is attached to the Allure report.

---

## 2. UI scenarios (Cucumber + Selenium)

### Feature: Customer registration (9 scenarios)

**A visitor registers with valid information** – *@smoke @regression*
Fills the 11 fields of the registration form with a unique generated customer and submits it.
Checks the "Welcome <username>" title, the "created successfully" message and that the user is logged
in. It then logs in through the API and verifies that first name, last name, street, city and phone
number were stored exactly as typed.
*Why it matters:* account opening is the entry point of every customer; checking the stored data
proves the form does not lose or alter information.

**Registration is refused when the passwords do not match** – *@regression*
Submits a confirmation password different from the password and expects "Passwords did not match."
next to the confirmation field. *Why it matters:* prevents customers locking themselves out.

**Registration is refused when the username is already taken** – *@regression*
A customer is created through HTTP, then the UI registration is attempted with the same username.
Expects "This username already exists." *Why it matters:* usernames must be unique to log in.

**Mandatory fields are checked on submit** – *Scenario Outline, 6 examples, @regression*
Submits an empty form and checks the error message of six mandatory fields (first name, last name,
address, SSN, username, password). *Why it matters:* shows server-side validation and how one
Scenario Outline replaces six nearly identical scenarios.

### Feature: Login and logout (4 scenarios)

The `Background` creates a customer and opens the home page for every scenario.

**A customer logs in and logs out** – *@smoke @regression*
Logs in, checks the "Log Out" link and the "Accounts Overview" page, logs out and checks that the login
form is displayed again. *Why it matters:* the most used path of the application.

**Login is refused with invalid credentials** – *Scenario Outline, 3 examples, @regression*
Wrong password for an existing user, unknown user, and empty fields. The first two must show
"The username and password could not be verified." and the empty case
"Please enter a username and password." The placeholder `<mine>` in the table is replaced at runtime by
the username of the customer created for the scenario.
*Why it matters:* checks security messages, and that an empty form is handled differently from wrong
credentials.

### Feature: Accounts overview and new accounts (3 scenarios)

**The overview shows my account with the same balance as the back-end** – *@smoke @regression*
Opens the overview, waits for the AJAX table, reads the balance shown for the main account and
compares it with the balance returned by the API. *Why it matters:* a customer must see the real
amount of money; a display or rounding bug here is critical.

**A customer opens a new CHECKING / SAVINGS account** – *Scenario Outline, 2 examples, @regression*
Opens a new account of each type, funded from the main account, checks "Account Opened!", reads the new
account number, verifies through the API that it exists with the right type and belongs to the right
customer, and that it appears in the overview. *Why it matters:* one scenario, two account types,
verified end to end.

### Feature: Transfer funds (1 scenario)

The `Background` logs in a new customer and creates a second account named `"savings"` through the API.

**A transfer debits one account and credits the other by the same amount** – *@smoke @regression*
Transfers $50.00 from main to savings, checks "Transfer Complete!" and the confirmation details (amount,
source and destination account numbers), then verifies through the API that the main account
decreased by exactly 50.00, the savings account increased by exactly 50.00, and that the savings
history contains a "Funds Transfer Received" of 50.00.
*Why it matters:* money must never be created or lost; this is the core rule of a banking application.

### Feature: Bill payment (2 scenarios)

**A customer pays an electricity bill** – *@smoke @regression*
The payee is described in a readable **data table** (name, address, phone, account, amount). The
scenario checks "Bill Payment Complete", the payee name and amount in the confirmation, and that the
account balance decreased by exactly $75.25.

**The payment is refused when the payee account numbers do not match** – *@regression*
The account number and its confirmation differ. Expects "The account numbers do not match." and
checks through the API that the balance is unchanged.
*Why it matters:* a typo in a payee account sends money to the wrong person; the confirmation field
exists to prevent it, and no money must leave the account.

### Feature: Loan request (2 scenarios)

**The loan decision depends on the down payment I can afford** – *Scenario Outline, 2 Examples tables*
A $200 loan with a $50 down payment is "Approved"; a $5,000 loan with a $1,000,000 down payment is
"Denied". The two examples tables have descriptive names ("Affordable down payment", "Down payment
higher than my balance") so the report explains the business rule.
*Why it matters:* tests both sides of a decision rule, which is where bugs hide.

### Feature: Update contact information (1 scenario)

**A customer updates address and phone number** – *@regression*
Waits for the profile form to be pre-filled (AJAX), changes street, city and phone, checks
"Profile Updated", and verifies the new values through the API.
*Why it matters:* the UI confirmation alone does not prove the data was saved.

---

## 3. API tests (REST Assured + TestNG)

The API tests use the ParaBank REST services (`/services/bank`) with JSON responses mapped to Java
records. One customer is created for the class; tests that move money create their own accounts so
they do not depend on each other.

| ID | Test | What is checked |
|---|---|---|
| API-01 | Login with valid credentials | 200, JSON content type, customer id, first name and city |
| API-02 | Login refused (data provider: wrong password, unknown user) | Error status and "Invalid username and/or password" |
| API-03 | Customer details | First name, last name, street, phone and SSN match the registration |
| API-04 | New customer's account | One CHECKING account, owned by the customer, positive balance |
| API-05 | Open account (data provider: CHECKING, SAVINGS) | Right type, right owner, listed in the customer's accounts |
| API-06 | Transfer | Exact debit and credit, "Funds Transfer Sent" (Debit) and "Received" (Credit) in both histories |
| API-07 | Bill payment | Payee name and account in the response, balance debited by the exact amount |
| API-08 | Loan approved | `approved = true`, a new account of type LOAN is created |
| API-09 | Loan denied | `approved = false` with an explanation message |
| API-10 | Unknown account | Error status (not 200) and "Could not find account" |

*Why these tests matter:* API tests are faster and more stable than UI tests, so the business rules
(transfers, loans, payments) are covered here first; the UI scenarios then focus on the user journeys.
They run before the UI jobs in CI: if the API fails, the UI jobs do not start.

---

## 4. Test environment and CI

**Private ParaBank in Docker.** In CI, each job starts its own `parasoft/parabank` container and waits
until it answers before running the tests. The public demo site is shared, slow at times, and its
database is reset by other users; a private container makes results reliable and reproducible.

**Pipeline.** API tests first, then UI scenarios on Chrome and Firefox in parallel jobs, then the
Allure report is published on GitHub Pages. The pipeline runs on every push and pull request and every
weekday morning. A `Jenkinsfile` provides the same pipeline for teams using Jenkins
(parameters for browser and Cucumber tags, cron trigger, JUnit and Allure publication).

---

## 5. Problems met and how they were solved

**Empty database in the Docker container (HTTP 500 on registration).**
*Symptom:* on the first CI run, the project compiled and ParaBank started, but every test failed in
its setup: creating a customer returned an HTTP 500 server error.
*Analysis:* a ParaBank freshly started in Docker comes with an empty database. On the public demo
site, the database is already initialised, which is why the same code would work there.
*Solution:* the test framework initialises the database once (the equivalent of the "Initialize"
button of the ParaBank admin page) before creating any data. As a safety rule, this is only done when
the tests target `localhost`, so the shared public demo can never be reset by mistake.
The registration request was also made more realistic: like a browser, it first opens the form to get
a session cookie, then submits it. Finally, the error message was improved: if the setup fails, it now
shows the text of the page returned by the server, so the root cause is visible immediately in the CI
logs instead of a bare status code.

**Race condition between parallel scenarios.**
*Symptom:* after the first fix, 21 scenarios out of 22 passed. Only "A visitor registers with valid
information" failed, at the step checking the welcome message, while the following steps were skipped.
*Analysis:* the database initialisation was triggered by the API data setup. This scenario is the only
one that registers the customer through the UI, without calling the API. As scenarios run in parallel
threads, it could reach the registration form **before** another thread had initialised the database,
or while it was being initialised. The failure depended on thread timing: a typical race condition.
*Solution:* the initialisation was moved to a Cucumber `@BeforeAll` hook, which runs exactly once
before any scenario starts. The method is also `synchronized` and guarded by a flag, so even if it is
called from several places, it runs only once per test run.
*Lesson:* when tests run in parallel, shared environment preparation must happen in a single, explicit
step before the tests, never as a side effect of the first test that happens to need it.

**Choosing a private environment over the public demo.**
*Context:* the public ParaBank demo is shared by many users, can be slow, and its data is regularly
reset. Tests relying on it would fail for reasons unrelated to the application quality.
*Solution:* each CI job starts its own ParaBank container and waits until it answers before running
the tests. Results are now reproducible: a red test means a real problem, not a busy public server.

