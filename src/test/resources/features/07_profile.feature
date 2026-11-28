@ui @profile
Feature: Update contact information
  As a ParaBank customer
  I want to keep my contact details up to date
  So that the bank can reach me

  @regression
  Scenario: A customer updates address and phone number
    Given I am logged in as a new customer
    When I update my contact information to:
      | street | 42 New Street |
      | city   | Chicago       |
      | phone  | 5550009999    |
    Then I see the confirmation "Profile Updated"
    And my profile in the back-end has street "42 New Street", city "Chicago" and phone "5550009999"
