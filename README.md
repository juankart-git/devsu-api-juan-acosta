# Sistema Bancario Reactivo - Devsu

Implementacion de 2 microservicios reactivos con Java 21, Spring Boot 4, WebFlux funcional (Router/Handler), R2DBC y RabbitMQ, siguiendo un enfoque de arquitectura hexagonal.

Repositorio: <https://github.com/juankart-git/devsu-api-juan-acosta>

```powershell
git clone https://github.com/juankart-git/devsu-api-juan-acosta.git
```

## Microservicios


- `ms-cliente-persona` (puerto `8081`): CRUD de clientes/personas y publicacion de eventos de cliente.
- `ms-cuenta-movimientos` (puerto `8082`): CRU de cuentas/movimientos, validacion de saldo y reportes.

## Stack

- Java 21
- Gradle 8+
- Spring Boot 4.0
- Spring WebFlux + Spring Data R2DBC
- PostgreSQL
- RabbitMQ
- Testcontainers + WebTestClient + StepVerifier + Mockito

## Arquitectura (resumen)

Cada microservicio separa:

- **Domain**: `model`, `ports`, `usecases` (sin anotaciones de framework).
- **Application**: implementacion de casos de uso y `resources`.
- **Infrastructure**: `entry-points` (Router/Handler), `driven-adapters` (persistencia y mensajeria) y `helpers`.

La comunicacion entre microservicios se realiza por eventos RabbitMQ (`cliente.changed`) para consistencia eventual del espejo de clientes en `ms-cuenta-movimientos`.

## Estructura

- `ms-cliente-persona/application/src/...`
- `ms-cliente-persona/domain/src/...`
- `ms-cliente-persona/infrastructure/driven-adapters/...`
- `ms-cliente-persona/infrastructure/entry-points/...`
- `ms-cliente-persona/infrastructure/helpers/...`
- `ms-cuenta-movimientos/application/src/...`
- `ms-cuenta-movimientos/domain/src/...`
- `ms-cuenta-movimientos/infrastructure/driven-adapters/...`
- `ms-cuenta-movimientos/infrastructure/entry-points/...`
- `ms-cuenta-movimientos/infrastructure/helpers/...`
- `BaseDatos.sql`
- `docker-compose.yml`
- `postman_collection.json`

## Pruebas y cobertura

```powershell
Set-Location "C:\Projects\Scaffold\devsu-api-juan-acosta"
.\gradlew.bat :ms-cliente-persona:check :ms-cuenta-movimientos:check
```

`check` ejecuta las pruebas unitarias y verifica por separado que cada modulo supere el 80 % de cobertura de lineas y de ramas, incluyendo todas sus clases de produccion. JaCoCo genera informes HTML y XML en:

- `ms-cliente-persona/build/reports/jacoco/test/html/index.html`
- `ms-cuenta-movimientos/build/reports/jacoco/test/html/index.html`

Las pruebas de integracion se ejecutan por separado y no cuentan para la cobertura unitaria:

```powershell
.\gradlew.bat :ms-cliente-persona:integrationTest
```

La prueba con Testcontainers se omite si no hay un entorno Docker compatible disponible.

### Pruebas end-to-end con Karate

Requisitos: Java 21, acceso a Maven Central y ambos microservicios, PostgreSQL y RabbitMQ levantados. Ejecutar contra una base de pruebas, nunca contra produccion: los escenarios crean datos propios y no borran cuentas ni movimientos.

Desde la raiz del proyecto:

```powershell
.\gradlew.bat :e2e-karate:test
```

Por defecto se usan `http://localhost:8081` y `http://localhost:8082`. Para otras direcciones, configurar antes de ejecutar:

```powershell
$env:CLIENTES_BASE_URL = "http://localhost:8081"
$env:CUENTAS_BASE_URL = "http://localhost:8082"
```

Al finalizar, abrir los informes en un navegador:

```powershell
Start-Process "e2e-karate/build/karate-reports/karate-summary.html"
Start-Process "e2e-karate/build/reports/tests/test/index.html"
```

El primero muestra el resumen y el detalle de los escenarios Karate; el segundo muestra los resultados de Gradle/JUnit. Para mas opciones y los escenarios cubiertos, ver [e2e-karate/README.md](e2e-karate/README.md).

### Analisis con SonarQube

SonarQube analiza ambos microservicios e importa la cobertura JaCoCo de sus pruebas unitarias. Las pruebas E2E de Karate son independientes y no aportan cobertura a los servicios.

1. Disponer de un servidor SonarQube accesible y de un token con permisos de analisis para el proyecto `devsu-bank`. Para levantar un servidor local con Docker o Podman, configurar su contrasena de base de datos, crear el proyecto y generar el token, seguir [docs/sonarqube.md](docs/sonarqube.md).
2. Desde la raiz del proyecto, introducir el token sin mostrarlo en pantalla y ejecutar el analisis:

   ```powershell
   $token = Read-Host 'Token de SonarQube' -AsSecureString
   $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($token)
   try {
	   $env:SONAR_TOKEN = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr)
   } finally {
	   [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr)
   }
   $env:SONAR_HOST_URL = 'http://127.0.0.1:9000' # Cambiar si se usa otro servidor
   .\gradlew.bat sonar
   Remove-Item Env:\SONAR_TOKEN
   ```

La tarea ejecuta previamente las pruebas unitarias y genera los informes XML de JaCoCo. Una vez enviado el analisis, esperar a que el servidor lo procese y abrir `SONAR_HOST_URL` (localmente, <http://127.0.0.1:9000>). En el proyecto `devsu-bank`, consultar **Issues** para problemas, **Measures** para cobertura y mantenibilidad, y el **Quality Gate** para el estado del analisis. El Quality Gate depende de las reglas del servidor y no equivale a los umbrales locales de JaCoCo.

Para que Gradle espere el resultado del Quality Gate y falle si no se cumple, usar `.\gradlew.bat sonar '-Dsonar.qualitygate.wait=true'` en lugar del comando anterior. No registrar tokens ni contrasenas en el repositorio.

## Levantar con Docker Compose

```powershell
Set-Location "C:\Projects\Scaffold\devsu-api-juan-acosta"
docker compose up --build
```

## Levantar con Podman Compose

```powershell
Set-Location "C:\Projects\Scaffold\devsu-api-juan-acosta"
podman compose up --build
```

Servicios esperados:

- PostgreSQL: `localhost:5432`
- RabbitMQ AMQP: `localhost:5672`
- RabbitMQ UI: `http://localhost:15672` (`guest`/`guest`)
- API clientes: `http://localhost:8081`
- API cuentas/movimientos: `http://localhost:8082`

## Endpoints principales

### `ms-cliente-persona`

- `POST /clientes`
- `GET /clientes`
- `GET /clientes/{clienteId}`
- `PUT /clientes/{clienteId}`
- `DELETE /clientes/{clienteId}`

### `ms-cuenta-movimientos`

- `POST /cuentas`
- `GET /cuentas`
- `GET /cuentas/{numeroCuenta}`
- `PUT /cuentas/{numeroCuenta}`
- `POST /movimientos`
- `GET /movimientos`
- `PUT /movimientos/{id}`
- `GET /reportes?cliente={clienteId}&fechaInicio=YYYY-MM-DD&fechaFin=YYYY-MM-DD`

## Regla de negocio clave

Si un retiro deja saldo negativo, la API responde `422 Unprocessable Entity` con mensaje exacto:

- `Saldo no disponible`

## Datos semilla

`BaseDatos.sql` crea tablas y carga:

- 3 clientes
- cuentas base (incluida cuenta adicional `585545`)
- movimientos del escenario de prueba

## Coleccion Postman

Importar `postman_collection.json` para probar:

1. Crear cliente
2. Crear cuenta
3. Crear movimiento
4. Consultar reporte

## Build por microservicio (opcional)

```powershell
Set-Location "C:\Projects\Scaffold\devsu-api-juan-acosta"
.\gradlew.bat :ms-cliente-persona:bootJar
.\gradlew.bat :ms-cuenta-movimientos:bootJar
```

## Documentacion OpenAPI
Cada microservicio expone su especificacion (springdoc, endpoints funcionales con `@RouterOperation`):
| Servicio | Swagger UI | OpenAPI JSON |
|---|---|---|
| `ms-cliente-persona` | http://localhost:8081/swagger-ui.html | http://localhost:8081/v3/api-docs |
| `ms-cuenta-movimientos` | http://localhost:8082/swagger-ui.html | http://localhost:8082/v3/api-docs |
## Coleccion Postman
`postman_collection.json` incluye todas las operaciones por microservicio (variables `baseUrlClientes` y `baseUrlCuentas`),
los casos del enunciado (clientes, cuentas, movimientos, retiro sin saldo, reporte) y enlaces a la documentacion OpenAPI.
## Podman (Windows)
```powershell
# Podman requiere WSL >= 2.5.1 (ejecutar como administrador)
wsl --update
$env:Path += ";$env:LOCALAPPDATA\Programs\Podman"
podman machine init
podman machine start
podman compose up --build
```
## Arranque local sin contenedores (perfil `local`, H2 en memoria)
Solo para desarrollo: RabbitMQ no estara disponible (la publicacion/consumo de eventos fallara y reintentara).
```powershell
$env:SPRING_PROFILES_ACTIVE="local"
.\gradlew.bat :ms-cliente-persona:bootRun
.\gradlew.bat :ms-cuenta-movimientos:bootRun
```