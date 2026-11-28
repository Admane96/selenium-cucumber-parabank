@ui @loan
Feature: Loan request
  As a ParaBank customer
  I want to apply for a loan online
  So that I get an immediate decision

  Background:
    Given I am logged in as a new customer

  @regression
  Scenario Outline: The loan decision depends on the down payment I can afford
    When I request a loan of <amount> with a down payment of <downPayment> from my "main" account
    Then the loan status is "<status>"

    Examples: Affordable down payment
      | amount | downPayment | status   |
      | 200    | 50          | Approved |

    Examples: Down payment higher than my balance
      | amount | downPayment | status |
      | 5000   | 1000000     | Denied |
