Feature: Preparar un cliente de prueba aislado

  Scenario: Crear cliente
    * def uniqueId = ('' + java.util.UUID.randomUUID()).replace(/-/g, '')
    * def clienteId = 'e2e-' + uniqueId
    * def cliente = { clienteId: '#(clienteId)', nombre: 'Cliente E2E', genero: 'F', edad: 30, identificacion: '#(uniqueId)', direccion: 'Direccion de prueba', telefono: '3001234567', contrasena: 'clave-e2e', estado: true }
    Given url clientesBaseUrl
    And path 'clientes'
    And request cliente
    When method post
    Then status 201
    And match response.clienteId == clienteId
