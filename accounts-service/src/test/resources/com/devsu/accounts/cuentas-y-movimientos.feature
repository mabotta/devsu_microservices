Feature: Cuentas y movimientos

  Background:
    * url karate.properties['accounts.baseUrl'] || 'http://localhost:8082'

  Scenario: Registrar un depósito y recuperar el movimiento
    Given path 'api/v1/accounts'
    And param size = 100
    When method get
    Then status 200
    And assert response.content.length > 0
    * def accountId = response.content[0].accountId
    * def idempotencyKey = java.util.UUID.randomUUID().toString()
    Given path 'api/v1/transactions'
    And request { accountId: '#(accountId)', amount: 10.00, idempotencyKey: '#(idempotencyKey)' }
    When method post
    Then status 201
    And match response.transactionType == 'DEPOSITO'
    * def transactionId = response.transactionId
    Given path 'api/v1/transactions', transactionId
    When method get
    Then status 200
    And match response.transactionId == transactionId

  Scenario: Rechazar un retiro sin saldo suficiente
    Given path 'api/v1/accounts'
    And param size = 100
    When method get
    Then status 200
    * def accountId = response.content[0].accountId
    Given path 'api/v1/transactions'
    And request { accountId: '#(accountId)', amount: -999999999.00, idempotencyKey: '#(java.util.UUID.randomUUID().toString())' }
    When method post
    Then status 409
    And match response.code == 'INSUFFICIENT_FUNDS'
