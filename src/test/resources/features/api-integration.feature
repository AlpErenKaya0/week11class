Feature: External API Integration

  # TEST_CASE_ID: API_INTEGRATION_001
  Scenario: User views external API data
    Given a user is logged in with username "apiuser"
    When the user requests external API data
    Then the system should return GitHub user data

  # TEST_CASE_ID: API_INTEGRATION_001
  Scenario: External API integration endpoint returns data
    When the system calls the external GitHub API endpoint
    Then it should receive valid user data with login, id, and avatar_url

  # TEST_CASE_ID: API_INTEGRATION_001
  Scenario: Dashboard displays API data section
    Given a user is logged in with username "apiuser"
    When the user accesses the dashboard
    Then the API data section should be visible
