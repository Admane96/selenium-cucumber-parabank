@ui @login
Feature: Login and logout
  As a ParaBank customer
  I want to log in securely
  So that only I can access my accounts

  Background:
    Given a customer already exists
    And I am on the home page

  @smoke @regression
  Scenario: A customer logs in and logs out
    When I log in with my username and password
    Then I am logged in
    And I see the "Accounts Overview" page
    When I log out
    Then I see the login form again

  @regression
  Scenario Outline: Login is refused with invalid credentials
    When I log in with username "<username>" and password "<password>"
    Then I see the login error "<error>"

    Examples:
      | username        | password       | error                                           |
      | <mine>          | WrongPass123   | The username and password could not be verified. |
      | no.such.user.qa | AnyPass123     | The username and password could not be verified. |
      |                 |                | Please enter a username and password.           |
