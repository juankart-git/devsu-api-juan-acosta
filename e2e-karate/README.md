# Pruebas end-to-end con Karate

Este build incluido prueba las API reales de clientes y cuentas, PostgreSQL y la sincronizacion de clientes mediante RabbitMQ. Es independiente de las pruebas unitarias y de sus umbrales de cobertura.

## Requisitos

- Java 21 y acceso a Maven Central para descargar las dependencias.
- PostgreSQL, RabbitMQ y ambos microservicios levantados y listos para recibir peticiones.
- Una base de datos de pruebas: los escenarios crean datos con identificadores unicos. No se eliminan cuentas ni movimientos porque la API no expone operaciones de borrado para ellos. No ejecutar contra produccion.

## Ejecutar

Desde la raiz del repositorio:

```powershell
.\gradlew.bat :e2e-karate:test
```

Las URL predeterminadas son `http://localhost:8081` y `http://localhost:8082`. Pueden configurarse con variables de entorno:

```powershell
$env:CLIENTES_BASE_URL = "http://localhost:8081"
$env:CUENTAS_BASE_URL = "http://localhost:8082"
.\gradlew.bat :e2e-karate:test
```

Tambien se admiten las propiedades de Gradle/JVM `-DclientesBaseUrl=...` y `-DcuentasBaseUrl=...`; tienen prioridad sobre las variables de entorno. La tarea siempre se vuelve a ejecutar porque depende de servicios externos.

## Escenarios

- Crear, consultar y actualizar un cliente; rechazar un cliente duplicado con HTTP 409.
- Crear una cuenta, depositar y consultar el reporte; rechazar un retiro sin saldo con HTTP 422 y comprobar que el saldo no cambio.

Cada escenario crea sus propios datos. Al crear la cuenta se reintenta, durante un maximo de 30 intentos con un segundo de intervalo, solo el error que indica que el evento del cliente todavia no se ha procesado. Los demas errores fallan inmediatamente.

Los informes se generan dentro de este modulo:

- Gradle/JUnit: `build/reports/tests/test/index.html`
- Karate: `build/karate-reports/karate-summary.html`
