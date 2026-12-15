Feature: Estado de cuenta

  Background:
    * url karate.properties['customers.baseUrl'] || 'http://localhost:8081'

  Scenario: Consultar el estado de cuenta de un cliente existente
    Given path 'api/v1/customers'
    And param size = 100
    When method get
    Then status 200
    And assert response.content.length > 0
    * def customerId = response.content[0].customerId
    * url karate.properties['accounts.baseUrl'] || 'http://localhost:8082'
    Given path 'api/v1/statements'
    And param customerId = customerId
    And param startDate = '2020-01-01'
    And param endDate = '2030-12-31'
    When method get
    Then status 200
    And match response.customer.customerId == customerId
    And match response.accounts == '#[]'
