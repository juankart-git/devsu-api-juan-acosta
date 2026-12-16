Feature: Cuentas, movimientos y reportes

  @positivo
  Scenario: Crear una cuenta, depositar y consultar su reporte
    * def creada = call read('classpath:support/crear-cuenta.feature')
    Given url cuentasBaseUrl
    And path 'movimientos'
    And request { tipoMovimiento: 'DEPOSITO', valor: 25, numeroCuenta: '#(creada.numeroCuenta)' }
    When method post
    Then status 201
    And match response contains { numeroCuenta: '#(creada.numeroCuenta)', tipoMovimiento: 'DEPOSITO', valor: 25, saldo: 125 }

    Given url cuentasBaseUrl
    And path 'cuentas', creada.numeroCuenta
    When method get
    Then status 200
    And match response contains { clienteId: '#(creada.clienteId)', numeroCuenta: '#(creada.numeroCuenta)', saldoDisponible: 125 }

    Given url cuentasBaseUrl
    And path 'reportes'
    And param cliente = creada.clienteId
    And param fechaInicio = '2000-01-01'
    And param fechaFin = '2100-12-31'
    When method get
    Then status 200
    And match response == '#[1]'
    And match response[0] contains { numeroCuenta: '#(creada.numeroCuenta)', movimiento: 25, saldoDisponible: 125 }

  @negativo
  Scenario: Rechazar un retiro sin saldo y conservar el balance
    * def creada = call read('classpath:support/crear-cuenta.feature')
    Given url cuentasBaseUrl
    And path 'movimientos'
    And request { tipoMovimiento: 'RETIRO', valor: -1000, numeroCuenta: '#(creada.numeroCuenta)' }
    When method post
    Then status 422
    And match response contains { status: 422, path: '/movimientos', message: 'Saldo no disponible' }

    Given url cuentasBaseUrl
    And path 'cuentas', creada.numeroCuenta
    When method get
    Then status 200
    And match response.saldoDisponible == 100
