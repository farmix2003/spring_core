Feature: Gym CRM component and integration behaviour

  Scenario: Main service component exposes its health-check endpoint
    Given the main service test API is available
    When I request the main service greeting
    Then the main service returns the greeting

  Scenario: Main service component rejects an echo without a body
    Given the main service test API is available
    When I submit an empty echo request
    Then the main service rejects the missing request body

  Scenario: Workload service component returns an empty summary for an unknown trainer
    Given the workload service has no summary for "Unknown.Trainer"
    When I request the workload summary for "Unknown.Trainer"
    Then the workload service returns an empty summary for "Unknown.Trainer"

  Scenario: Main service sends training workload to the workload service
    Given a valid training workload event for "John.Doe" with duration 60
    When the workload service consumes the event
    Then the workload summary contains 60 minutes in July 2026
