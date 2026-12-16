# Analisis de calidad con SonarQube

El proyecto usa SonarScanner for Gradle para analizar conjuntamente los dos microservicios bajo la clave `devsu-bank`. El analisis importa el informe JaCoCo de pruebas unitarias de cada servicio. Karate es un build incluido independiente: sus pruebas E2E no aportan cobertura a las JVM de los servicios.

Se puede usar un servidor SonarQube existente o levantar el servidor local opcional descrito abajo. Nunca registrar contrasenas ni tokens en el repositorio, pasarlos en la linea de comandos ni compartirlos en capturas o informes.

## Servidor local opcional

`docker-compose.sonar.yml` crea SonarQube Community Build y un PostgreSQL dedicado, con volumenes persistentes y el puerto 9000 publicado solo en localhost. No modifica la base de datos de la aplicacion. Requiere Podman Compose o Docker Compose, espacio en disco y memoria suficiente. SonarQube necesita varios GB de RAM; si se ejecuta junto con las aplicaciones, se recomienda asignar al menos 6 GB a la maquina Podman/WSL. Cambiar recursos de la maquina puede requerir detenerla y, con ello, detener todos sus contenedores.

En PowerShell, desde la raiz del proyecto, puede utilizarse esta funcion para introducir secretos sin que aparezcan en pantalla ni en el historial:

```powershell
function Set-SecretEnvironmentVariable([string]$Name, [string]$Prompt) {
    $secure = Read-Host $Prompt -AsSecureString
    $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
    try {
        [Environment]::SetEnvironmentVariable($Name, [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr), 'Process')
    } finally {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr)
    }
}

Set-SecretEnvironmentVariable 'SONAR_DB_PASSWORD' 'Contrasena nueva para PostgreSQL de SonarQube'
podman compose -p devsu-sonar -f docker-compose.sonar.yml up -d
```

Los secretos quedan como variables de entorno de la sesion y son accesibles a los procesos/contenedores que los necesitan. Guarda la contrasena de PostgreSQL en un gestor seguro: deberas volver a introducir **la misma** al reiniciar el stack con su volumen existente. No uses `down -v` si deseas conservar los resultados y la configuracion.

Espera unos minutos y abre <http://127.0.0.1:9000>. En el primer inicio de SonarQube local, inicia sesion con `admin` / `admin` y cambia inmediatamente la contrasena. Crea un proyecto local con la clave `devsu-bank` y genera un token con permiso de analisis desde la interfaz de SonarQube. Copialo solo a la sesion de PowerShell; no lo compartas.

## Ejecutar el analisis

Con el servidor accesible y un token valido, ejecuta en PowerShell (tambien funciona en una sesion nueva):

```powershell
$token = Read-Host 'Token de SonarQube' -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($token)
try {
    $env:SONAR_TOKEN = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr)
} finally {
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr)
}
$env:SONAR_HOST_URL = 'http://127.0.0.1:9000'
.\gradlew.bat sonar
```

Para un servidor existente cambia `SONAR_HOST_URL` por su URL HTTPS y usa un token con permisos sobre `devsu-bank`; no necesitas el Compose local. `sonar` ejecuta previamente las pruebas y genera los dos XML JaCoCo. Si el servidor esta caido o el token es invalido, el analisis falla y no se publica ningun informe. Tras enviar el analisis, espera a que el servidor procese la tarea en segundo plano.

En la interfaz del proyecto consulta **Issues** para problemas y **Measures** para cobertura y mantenibilidad, incluida la deuda tecnica. Segun la version y el modo de calidad del servidor, los code smells pueden aparecer como issues de mantenibilidad. Los resultados y el Quality Gate dependen de las reglas y la configuracion de SonarQube; no equivalen a los umbrales locales de JaCoCo. Para que Gradle espere el Quality Gate y falle si este no pasa, ejecuta `.\gradlew.bat sonar '-Dsonar.qualitygate.wait=true'`.

Al terminar, elimina el token de la sesion con `Remove-Item Env:\SONAR_TOKEN`. El proyecto y los datos del servidor permanecen en sus volumenes.

