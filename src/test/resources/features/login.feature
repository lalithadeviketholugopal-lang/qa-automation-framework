# Feature: Login Functionality
# Project: OrangeHRM Demo
# Author: Lalitha Devi Gopal
# Last Updated: 2026

Feature: Login Functionality
  As a registered user
  I want to log in to the OrangeHRM application
  So that I can access my dashboard and manage HR tasks

  Background:
    Given I am on the OrangeHRM login page

  #Positive Scenarios

  @smoke @regression
  Scenario: Successful login with valid credentials
    When I enter username "Admin" and password "admin123"
    And I click the login button
    Then I should be redirected to the dashboard
    And the dashboard header should display "Dashboard"

  @smoke @regression
  Scenario: Successful logout after login
    Given I am logged in as "Admin" with password "admin123"
    When I click the user dropdown
    And I click Logout
    Then I should be redirected to the login page

  #Negative Scenarios

  @regression @negative
  Scenario: Login fails with invalid credentials
    When I enter username "wrong_user" and password "wrong_pass"
    And I click the login button
    Then I should see the error message "Invalid credentials"
    And I should remain on the login page

  @regression @negative
  Scenario: Login fails with empty fields
    When I leave the username and password fields empty
    And I click the login button
    Then I should remain on the login page

  @regression @negative
  Scenario: Login fails with valid username but wrong password
    When I enter username "Admin" and password "WrongPass@99"
    And I click the login button
    Then I should see the error message "Invalid credentials"

  #Data-Driven Scenarios 

  @regression
  Scenario Outline: Login with multiple user credentials
    When I enter username "<username>" and password "<password>"
    And I click the login button
    Then the login outcome should be "<outcome>"

    Examples:
      | username    | password   | outcome |
      | Admin       | admin123   | success |
      | wrong_user  | wrong_pass | failure |
      | Admin       | wrongPass  | failure |
      |             |            | failure |
