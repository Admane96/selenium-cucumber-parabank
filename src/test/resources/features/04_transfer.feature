@ui @transfer
Feature: Transfer funds between my accounts
  As a ParaBank customer
  I want to move money between my own accounts
  So that each account has the funds I need

  Background:
    Given I am logged in as a new customer
    And I have a second account named "savings"

  @smoke @regression
  Scenario: A transfer debits one account and credits the other by the same amount
    When I transfer $50.00 from my "main" account to my "savings" account
    Then I see the confirmation "Transfer Complete!"
    And the confirmation shows $50.00 from "main" to "savings"
    And the "main" account balance decreased by $50.00
    And the "savings" account balance increased by $50.00
    And the "savings" account history contains a "Funds Transfer Received" of $50.00
