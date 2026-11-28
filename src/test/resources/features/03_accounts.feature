@ui @accounts
Feature: Accounts overview and new accounts
  As a ParaBank customer
  I want to see my accounts and open new ones
  So that I can organise my money

  Background:
    Given I am logged in as a new customer

  @smoke @regression
  Scenario: The overview shows my account with the same balance as the back-end
    When I open the accounts overview
    Then my main account is listed with the balance returned by the API

  @regression
  Scenario Outline: A customer opens a new <type> account
    When I open a new "<type>" account funded from my main account
    Then I see the confirmation "Account Opened!"
    And the new account exists in the back-end with type "<type>"
    And the new account is listed in my accounts overview

    Examples:
      | type     |
      | CHECKING |
      | SAVINGS  |
