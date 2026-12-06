# MichiCesta — Android

MichiCesta es una aplicación Android para organizar listas de la compra y consultar recetas. Está desarrollada en Kotlin con Jetpack Compose y corresponde a la segunda iteración de TeamMaravillaApp, realizada para el módulo de Proyecto de Desarrollo de Aplicaciones Multiplataforma (DAM) del IES de Teis.

La aplicación conserva las funcionalidades de la primera versión y sustituye la API de pruebas por un servidor propio. Se ha mejorado la seguridad, la persistencia, la sincronización y la interfaz sin reconstruir el cliente desde cero.

**Curso:** 2026–2027 · IES de Teis (Vigo).

**Servidor:** [TeamMaravillaApiSpringBoot](https://github.com/Cris-2425/TeamMaravillaApiSpringBoot).

## Funcionalidades

- Registro, inicio y cierre de sesión; opción de recordar sesión.
- Creación, personalización, modificación y eliminación de listas de la compra.
- Gestión de productos, cantidades, estado de compra, búsqueda, filtros y modos de visualización.
- Consulta de recetas e incorporación de ingredientes a una lista.
- Recetas favoritas asociadas a la cuenta.
- Historial local de navegación por listas y estadísticas del catálogo y de las listas actuales.
- Captura de fotografías de tiques y selección y recorte de la imagen de perfil.
- Temas Forest Day y Forest Night, selección automática según el sistema, interfaz en español e inglés e ilustraciones de Cupito.
- Manual de usuario integrado en PDF, adaptado al formato móvil y disponible sin conexión.
- Uso de datos locales sin conexión y sincronización posterior de listas, elementos y favoritos.

El catálogo inicial del servidor contiene 88 productos y 5 recetas. Las fotografías, preferencias, historial y estadísticas conservan su tratamiento local; no se realiza una copia remota de todo el contenido del dispositivo.

## Tecnologías

| Tecnología | Versión o uso |
| --- | --- |
| Kotlin | 2.2.21 |
| Jetpack Compose y Material 3 | Interfaz declarativa |
| MVVM, StateFlow y corrutinas | Estado y lógica de presentación |
| Navigation Compose | 2.9.6 |
| Room | 2.8.2; esquema local v12 |
| Retrofit / OkHttp | 2.11.0 / 4.12.1 |
| Hilt | 2.56.2 |
| DataStore | 1.2.0 |
| Android Keystore | Protección de la sesión persistida |
| WorkManager | 2.10.5 |
| CameraX / uCrop / Coil | 1.3.4 / 2.2.11 / 2.7.0 |
| Gradle / Android Gradle Plugin | 8.13 / 8.13.0 |
| Android SDK | minSdk 29; compileSdk y targetSdk 36 |

## Arquitectura

Se utiliza MVVM con una arquitectura que prioriza el almacenamiento local (*offline-first*). Los ViewModels exponen el estado a la interfaz mediante StateFlow. Los repositorios coordinan el acceso local y remoto; Room es la fuente de datos de las listas y del catálogo que observa la interfaz.

```mermaid
flowchart TD
    UI[Jetpack Compose] <--> VM[ViewModels / StateFlow]
    VM <--> R[Repositorios]
    R <--> DB[(Room v12)]
    R --> Q[Registro de cambios pendientes en Room]
    Q --> W[WorkManager / SyncEngine]
    R <--> HTTP[Retrofit / OkHttp]
    W <--> HTTP
    HTTP <-->|REST / JSON / JWT| API[Spring Boot / Spring Security]
    API <--> MYSQL[(MySQL)]
```

La base local contiene productos, recetas, ingredientes, listas, elementos, favoritos, cuenta activa y las estructuras de seguimiento de la sincronización. Las migraciones explícitas conservan los datos existentes. Los datos antiguos sin propietario no se asignan automáticamente a la primera cuenta que inicia sesión.

### Sincronización

Las modificaciones de listas, elementos y favoritos se guardan en Room junto con su operación pendiente. WorkManager programa el trabajo sujeto a conectividad y `SyncEngine` procesa los cambios de la cuenta correspondiente. La interfaz puede mostrar los cambios antes de recibir confirmación del servidor.

Se emplean UUID generados en el cliente y operaciones que expresan el estado deseado, como una cantidad absoluta, para facilitar los reintentos. La revisión local y la cola de cambios permiten proteger modificaciones pendientes frente a las descargas remotas. No se garantiza la resolución de todos los conflictos entre dispositivos que editan simultáneamente.

### Autenticación y seguridad

La API valida las credenciales y emite un JWT. El cliente utiliza el token Bearer para acceder a las operaciones protegidas. Si se selecciona recordar sesión, el token persistido se protege mediante AES-GCM con una clave de Android Keystore; no se guardan contraseñas en el cliente.

La sesión y las operaciones pendientes están vinculadas a la cuenta. `SessionLease` permite comprobar que la sincronización utiliza la sesión adecuada. Cuando caduca el token, es necesario volver a autenticarse para reanudar las operaciones remotas; los cambios locales pendientes no se deben descartar por ese motivo.

La variante `debug` admite tráfico HTTP sin cifrar para conectar con el servidor local de pruebas. Esta excepción es propia de la configuración de depuración y genera una advertencia de Lint. La configuración general bloquea HTTP y la variante `release` exige una URL HTTPS. No se han implementado tokens de renovación ni un despliegue público de producción.

## Instalación y ejecución

### Requisitos

- Git y Android Studio con una JVM compatible con AGP 8.13 (JDK 17 o una JVM compatible superior).
- Android SDK 36 y un emulador o dispositivo con Android 10 (API 29) o posterior.
- Docker con Docker Compose y motor Linux, para ejecutar el servidor recomendado.
- Conexión a Internet para descargar las dependencias e imágenes iniciales.

### 1. Arrancar el servidor

Seguir las instrucciones de configuración del [README de la API](https://github.com/Cris-2425/TeamMaravillaApiSpringBoot/blob/main/README.md#puesta-en-marcha-con-docker-compose). Desde el directorio del servidor, una vez configurado `.env` con secretos propios:

```powershell
docker compose config --quiet
docker compose up -d --build
docker compose ps
```

Por defecto, la API se publica en `http://localhost:8080`. MySQL permanece en una red interna y sus datos se conservan en el volumen `mysql_data`. No utilizar `docker compose down -v` salvo que se quiera borrar deliberadamente la base de datos.

Si se habilita `API_DOCS_ENABLED=true`, la documentación interactiva está disponible en `http://localhost:8080/swagger-ui/index.html`.

### 2. Clonar el cliente Android

La entrega se prepara en la rama de integración `integration/spring-boot-auth-catalog`. La versión académica se identifica con la etiqueta `V1.0_EntregaFinal` una vez completado el cierre de GitHub. Para reproducir la entrega tras publicarse dicha etiqueta:

```powershell
git clone https://github.com/Cris-2425/TeamMaravillaApp.git
cd TeamMaravillaApp
git checkout V1.0_EntregaFinal
```

Durante el cierre, antes de publicar la etiqueta, se puede utilizar `git switch integration/spring-boot-auth-catalog` en lugar del último comando.

Abrir el directorio en Android Studio, sincronizar Gradle, seleccionar la variante `debug` y ejecutar en el emulador. La dirección predeterminada del servidor es `http://10.0.2.2:8080/`, que permite acceder al anfitrión desde el emulador de Android Studio.

También se puede compilar e instalar desde PowerShell, con un dispositivo conectado:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:installDebug
```

### 3. Dispositivo físico o puerto diferente

La propiedad Gradle `SPRING_API_URL` configura la URL de desarrollo. Se puede definir en `gradle.properties` localmente o pasar mediante `-P` (sustituir la dirección de ejemplo por la del anfitrión):

```powershell
.\gradlew.bat :app:installDebug -PSPRING_API_URL=http://192.168.1.100:8080/
```

La URL debe terminar en `/`. Para acceder desde otro equipo de la red local, ajustar `API_BIND_ADDRESS` en el `.env` del servidor a una interfaz accesible, comprobar el cortafuegos y recrear el servicio. No exponer el servidor HTTP de desarrollo a Internet.

La propiedad `SPRING_RELEASE_API_URL` configura la URL HTTPS de distribución. Su valor predeterminado es un dominio de ejemplo no operativo. Esta entrega se demuestra con la variante de desarrollo y el servidor local.

### 4. Primer uso

Registrar una cuenta de prueba e iniciar sesión. Una instalación nueva de MySQL en Docker no contiene las cuentas de la base local de desarrollo anterior. No es necesario instalar el JDK 21 del servidor ni MySQL directamente en el anfitrión si se utiliza Docker para el servidor. Android Studio sí necesita su JVM de compilación.

## Identidad visual

Forest Glass incorpora los temas Forest Day y Forest Night, fondos de listas, superficies de estilo translúcido e ilustraciones de Cupito. Se ha mantenido el recorrido de creación de listas en dos pasos: seleccionar nombre y fondo, guardar y añadir productos.

Las capturas siguientes corresponden a la aplicación ejecutada en el emulador Pixel 7 con Android 16, tras la etapa 35C.

| Función | Forest Day | Forest Night |
| --- | :---: | :---: |
| Inicio de sesión | <img src="docs/michicesta/capturas/dia-login.webp" width="200" alt="Inicio de sesión, Forest Day"> | <img src="docs/michicesta/capturas/noche-login.webp" width="200" alt="Inicio de sesión, Forest Night"> |
| Inicio | <img src="docs/michicesta/capturas/dia-inicio.webp" width="200" alt="Inicio, Forest Day"> | <img src="docs/michicesta/capturas/noche-inicio.webp" width="200" alt="Inicio, Forest Night"> |
| Nueva lista y detalle | <img src="docs/michicesta/capturas/dia-crear-lista.webp" width="200" alt="Nueva lista y detalle, Forest Day"> | <img src="docs/michicesta/capturas/noche-lista.webp" width="200" alt="Nueva lista y detalle, Forest Night"> |
| Catálogo de recetas | <img src="docs/michicesta/capturas/dia-recetas.webp" width="200" alt="Catálogo de recetas, Forest Day"> | <img src="docs/michicesta/capturas/noche-recetas.webp" width="200" alt="Catálogo de recetas, Forest Night"> |
| Estadísticas | <img src="docs/michicesta/capturas/dia-estadisticas.webp" width="200" alt="Estadísticas, Forest Day"> | <img src="docs/michicesta/capturas/noche-estadisticas.webp" width="200" alt="Estadísticas, Forest Night"> |

Otras capturas: [preparación de una receta](docs/michicesta/capturas/dia-preparacion.webp) y [recetas favoritas](docs/michicesta/capturas/noche-favoritos.webp). Las imágenes históricas permanecen en `docs/images/`.

## Manual de usuario

- [Manual de usuario en formato A4 (12 páginas)](docs/michicesta/Manual_de_usuario_A4.pdf).
- [Manual adaptado a móviles (24 páginas)](app/src/main/assets/TeamMaravilla_Manual.pdf).

En Android, se accede desde Perfil → Ayuda → Abrir manual offline. El visor funciona sin conexión, conserva la proporción de las páginas y permite avanzar, retroceder y desplazarse verticalmente.

<img src="docs/michicesta/capturas/manual.webp" width="230" alt="Manual móvil integrado en Android">

## Pruebas

Desde la raíz del proyecto Android, en PowerShell:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:lintDebug
.\gradlew.bat :app:assembleDebug
```

Con un emulador o dispositivo de pruebas conectado:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

Las pruebas comprueban, entre otros aspectos, la sesión, la persistencia, las migraciones, la sincronización sin conexión, los contratos HTTP y la regresión de componentes de interfaz.

### Resultados de la validación del 6 de diciembre de 2026

| Validación | Ejecutadas | Fallos | Omitidas | Evidencia |
| --- | ---: | ---: | ---: | --- |
| Android: pruebas JVM | 41 | 0 | 0 | [Informe](docs/michicesta/evidencias/android-unitarias.webp) |
| Android: pruebas instrumentadas | 76 | 0 | 0 | [Informe](docs/michicesta/evidencias/android-instrumentadas.webp) |
| Servidor: pruebas contra MySQL en Docker | 105 | 0 | 0 | [Resultado](docs/michicesta/evidencias/backend-pruebas.png) |
| **Total** | **222** | **0** | **0** | |

Las pruebas Android se validaron tras la etapa 35C en Windows, con Gradle 8.13 y un emulador Pixel 7 con Android 16. Después de la regresión se incorporó el manual definitivo y se ajustó el visor; sus dos pruebas específicas se ejecutaron de nuevo según la validación local, sin sumarlas al total.

El análisis estático `lintDebug` finalizó correctamente, con 0 errores y 284 advertencias en el informe de la etapa 35C. Las advertencias incluyen recursos sin utilizar, recursos gráficos, dependencias, redacción y la excepción HTTP de desarrollo. [Informe de Lint](docs/michicesta/evidencias/android-lint.webp).

El servidor se comprobó de nuevo mediante su entorno aislado de Docker: 105 pruebas, 0 errores, 0 fallos y 0 omitidas. Véanse también las evidencias del [despliegue Docker](docs/michicesta/evidencias/docker.webp) y de [Swagger UI](docs/michicesta/evidencias/swagger.webp).

Las pruebas automatizadas no sustituyen una validación de usabilidad con usuarios externos. No se contabilizan ejecuciones repetidas como nuevos casos.

## Estructura del proyecto

```text
app/src/
├── main/
│   ├── java/com/example/teammaravillaapp/
│   │   ├── component/       # Componentes reutilizables de Compose
│   │   ├── data/
│   │   │   ├── local/       # Room, DAO, entidades y persistencia
│   │   │   ├── remote/      # Retrofit y contratos de red
│   │   │   ├── repository/  # Coordinación de datos
│   │   │   ├── seed/        # Datos iniciales
│   │   │   ├── session/     # Cuenta y sesión
│   │   │   └── sync/        # Cola de cambios y sincronización
│   │   ├── di/             # Inyección de dependencias
│   │   ├── model/          # Modelos
│   │   ├── navigation/     # Rutas y navegación
│   │   ├── page/           # Pantallas y ViewModels
│   │   ├── ui/             # Tema e interfaz
│   │   └── util/           # Utilidades
│   ├── assets/             # Manual PDF
│   └── res/                # Recursos gráficos y configuración
├── test/                   # Pruebas JVM
└── androidTest/            # Pruebas instrumentadas
```

## Limitaciones y posibles mejoras

- Publicación del servidor con HTTPS, copias de seguridad y monitorización.
- Renovación segura de tokens y limitación de intentos de autenticación en el servidor.
- Resolución de conflictos de sincronización entre dispositivos y mejora de la presentación de los avisos de sincronización: en algunas pantallas pueden quedar parcialmente ocultos por la barra superior.
- Listas compartidas entre cuentas.
- Sincronización remota de fotografías y ampliación del catálogo.
- Validación de usabilidad con usuarios externos.

No se incluyen suscripciones ni pagos comerciales en esta versión académica.

## Autoría

**Cristian R.** — Desarrollo de la aplicación Android y de su segunda iteración, MichiCesta, para el módulo de Proyecto de DAM del IES de Teis (2026–2027).

**Colaboración inicial:** Rolando O. — documentación de los componentes y del diseño inicial de TeamMaravillaApp durante Programación Multimedia y Dispositivos Móviles.

Los nombres técnicos originales del repositorio y de los paquetes se mantienen para conservar la continuidad del proyecto.

## Condiciones de uso

La rama de integración contenía la declaración siguiente: «Este proyecto se distribuye para fines educativos. Uso libre y modificación permitida bajo reconocimiento de autoría». El README histórico de `main` contiene una declaración diferente. Esta actualización documental deja constancia de ambas y no pretende resolver su discrepancia ni establecer nuevas condiciones de licencia.

---

Proyecto académico. Revisión funcional de referencia con el manual integrado: `0eac0321137ad515569631dca93bd40c4301b5eb`. Servidor: `d0764f12ff01fecb870a3ef5889ff936698629ff`.
