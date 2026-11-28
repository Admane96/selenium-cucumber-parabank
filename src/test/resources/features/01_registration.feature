@ui @registration
Feature: Customer registration
  As a new visitor of ParaBank
  I want to open an online banking account
  So that I can manage my money online

  @smoke @regression
  Scenario: A visitor registers with valid information
    Given I am on the registration page
    When I register with valid personal information
    Then I see a welcome message with my username
    And I am logged in
    And my customer profile is stored with the information I entered

  @regression
  Scenario: Registration is refused when the passwords do not match
    Given I am on the registration page
    When I register with a confirmation password that does not match
    Then the field "repeatedPassword" shows the error "Passwords did not match."

  @regression
  Scenario: Registration is refused when the username is already taken
    Given a customer already exists
    And I am on the registration page
    When I register again with the same username
    Then the field "customer.username" shows the error "This username already exists."

  @regression
  Scenario Outline: Mandatory fields are checked on submit
    Given I am on the registration page
    When I submit the registration form without filling it
    Then the field "<field>" shows the error "<message>"

    Examples:
      | field                    | message                  |
      | customer.firstName       | First name is required.  |
      | customer.lastName        | Last name is required.   |
      | customer.address.street  | Address is required.     |
      | customer.ssn             | Social Security Number is required. |
      | customer.username        | Username is required.    |
      | customer.password        | Password is required.    |
