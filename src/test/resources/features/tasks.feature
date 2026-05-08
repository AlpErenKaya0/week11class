Feature: Task Management

  # TEST_CASE_ID: TASK_CREATE_001
  Scenario: User creates a new task
    Given a user is logged in with username "testuser"
    When the user creates a task with title "Buy Groceries" and description "Milk, Eggs, Bread"
    Then the task should appear in the active tasks list

  # TEST_CASE_ID: TASK_CREATE_001
  Scenario: User creates task without description
    Given a user is logged in with username "testuser"
    When the user creates a task with title "Study Mathematics"
    Then the task should appear in the active tasks list

  # TEST_CASE_ID: TASK_READ_001
  Scenario: User views active tasks
    Given a user is logged in with username "testuser"
    And the user has created tasks "Task 1", "Task 2", "Task 3"
    When the user views active tasks
    Then all active tasks should be displayed

  # TEST_CASE_ID: TASK_UPDATE_001
  Scenario: User marks task as completed
    Given a user is logged in with username "testuser"
    And the user has created a task "Complete Project"
    When the user marks the task as completed
    Then the task should appear in the completed tasks list

  # TEST_CASE_ID: TASK_DELETE_001
  Scenario: User deletes a task
    Given a user is logged in with username "testuser"
    And the user has created a task "Delete Me"
    When the user deletes the task
    Then the task should no longer appear in the list

  # TEST_CASE_ID: TASK_READ_001
  Scenario: User views completed tasks
    Given a user is logged in with username "testuser"
    And the user has completed tasks "Completed Task 1", "Completed Task 2"
    When the user views completed tasks
    Then all completed tasks should be displayed
