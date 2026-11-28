@ui @billpay
Feature: Bill payment
  As a ParaBank customer
  I want to pay my bills online
  So that I do not have to go to the bank

  Background:
    Given I am logged in as a new customer

  @smoke @regression
  Scenario: A customer pays an electricity bill
    When I pay a bill from my "main" account with:
      | name          | City Electricity |
      | street        | 1 Power Avenue   |
      | city          | Springfield      |
      | state         | IL               |
      | zipCode       | 62701            |
      | phone         | 5551234567       |
      | account       | 54321            |
      | verifyAccount | 54321            |
      | amount        | 75.25            |
    Then I see the confirmation "Bill Payment Complete"
    And the payment confirmation shows payee "City Electricity" and amount "$75.25"
    And the "main" account balance decreased by $75.25

  @regression
  Scenario: The payment is refused when the payee account numbers do not match
    When I pay a bill from my "main" account with:
      | name          | City Water  |
      | street        | 2 Lake Road |
      | city          | Springfield |
      | state         | IL          |
      | zipCode       | 62701       |
      | phone         | 5559876543  |
      | account       | 11111       |
      | verifyAccount | 22222       |
      | amount        | 30          |
    Then I see the bill pay error "The account numbers do not match."
    And the "main" account balance is unchanged
