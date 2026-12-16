Feature: Gestion de clientes

  @positivo
  Scenario: Crear, consultar y actualizar un cliente
    * def creado = call read('classpath:support/crear-cliente.feature')
    Given url clientesBaseUrl
    And path 'clientes', creado.clienteId
    When method get
    Then status 200
    And match response contains { clienteId: '#(creado.clienteId)', nombre: 'Cliente E2E', identificacion: '#(creado.uniqueId)', estado: true }
    And match response.contrasena == '#notpresent'

    * def actualizacion = creado.cliente
    * set actualizacion.nombre = 'Cliente E2E Actualizado'
    Given url clientesBaseUrl
    And path 'clientes', creado.clienteId
    And request actualizacion
    When method put
    Then status 200
    And match response contains { clienteId: '#(creado.clienteId)', nombre: 'Cliente E2E Actualizado' }

    Given url clientesBaseUrl
    And path 'clientes', creado.clienteId
    When method get
    Then status 200
    And match response.nombre == 'Cliente E2E Actualizado'

  @negativo
  Scenario: Rechazar un cliente duplicado sin modificar el original
    * def creado = call read('classpath:support/crear-cliente.feature')
    Given url clientesBaseUrl
    And path 'clientes'
    And request creado.cliente
    When method post
    Then status 409
    And match response contains { status: 409, path: '/clientes', message: 'Ya existe un cliente con el clienteId indicado' }

    Given url clientesBaseUrl
    And path 'clientes', creado.clienteId
    When method get
    Then status 200
    And match response.nombre == 'Cliente E2E'
