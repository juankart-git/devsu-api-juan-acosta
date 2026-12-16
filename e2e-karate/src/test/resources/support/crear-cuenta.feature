Feature: Preparar cliente y cuenta de prueba

  Scenario: Crear cuenta cuando el evento del cliente haya sido procesado
    * def clienteCreado = call read('classpath:support/crear-cliente.feature')
    * def clienteId = clienteCreado.clienteId
    * def numeroCuenta = clienteCreado.uniqueId
    * def cuenta = { numeroCuenta: '#(numeroCuenta)', tipoCuenta: 'AHORROS', saldoInicial: 100, estado: true, clienteId: '#(clienteId)' }
    # Solo se reintenta el error esperado mientras llega el evento al servicio de cuentas.
    * configure retry = { count: 30, interval: 1000 }
    Given url cuentasBaseUrl
    And path 'cuentas'
    And request cuenta
    And retry until responseStatus != 400 || response.message != 'Cliente no existe o esta inactivo'
    When method post
    Then status 201
    And match response.numeroCuenta == numeroCuenta
    And match response.saldoDisponible == 100
