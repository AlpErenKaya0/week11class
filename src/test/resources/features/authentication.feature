Feature: User Authentication

  # TEST_CASE_ID: AUTH_LOGIN_001
  Scenario: User logs in with valid credentials
    Given the user has an account with username "testuser" and password "password123"
    When the user logs in with username "testuser" and password "password123"
    Then the user should be authenticated successfully

  # TEST_CASE_ID: AUTH_LOGIN_001
  Scenario: User logs in with invalid password
    Given the user has an account with username "testuser" and password "password123"
    When the user logs in with username "testuser" and password "wrongpassword"
    Then the user should receive an authentication error

  # TEST_CASE_ID: AUTH_LOGIN_001
  Scenario: User logs in with non-existent account
    Given no user exists with username "nonexistent"
    When the user logs in with username "nonexistent" and password "anypassword"
    Then the user should receive an authentication error

  # TEST_CASE_ID: AUTH_REGISTER_001
  Scenario: User registers with valid information
    Given no user exists with username "newuser"
    When the user registers with username "newuser", email "newuser@example.com", fullName "New User", password "password123"
    Then the user should be registered successfully

  # TEST_CASE_ID: AUTH_REGISTER_001
  Scenario: User registers with duplicate username
    Given a user exists with username "existinguser"
    When the user registers with username "existinguser", email "other@example.com", fullName "Other User", password "password123"
    Then the user should receive a registration error

  # TEST_CASE_ID: AUTH_REGISTER_001
  Scenario: User registers with short password
    Given no user exists with username "testuser2"
    When the user tries to register with password "123"
    Then the user should receive a registration error

  # TEST_CASE_ID: AUTH_REGISTER_001
  Scenario: User registers with mismatched passwords
    Given no user exists with username "testuser3"
    When the user tries to register with password "password123" and confirmPassword "password456"
    Then the user should receive a registration error
