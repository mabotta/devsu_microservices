Feature: Administración de clientes

  Background:
    * url karate.properties['customers.baseUrl'] || 'http://localhost:8081'

  Scenario: Crear un cliente y consultar sus datos públicos
    * def uniqueId = 'K' + java.util.UUID.randomUUID().toString().replace('-', '').substring(0, 10)
    Given path 'api/v1/customers'
    And request
      """
      {
        "firstName": "Karate",
        "lastName": "Customer",
        "gender": "NO_ESPECIFICADO",
        "age": 28,
        "idNumber": "#(uniqueId)",
        "address": "Test Street",
        "phoneNumber": "5550101",
        "password": "secure-test-password"
      }
      """
    When method post
    Then status 201
    And match response.gender == 'NO_ESPECIFICADO'
    And match response.status == 'ACTIVO'
    And match response.password == '#notpresent'
    * def customerId = response.customerId
    Given path 'api/v1/customers', customerId
    When method get
    Then status 200
    And match response.customerId == customerId
