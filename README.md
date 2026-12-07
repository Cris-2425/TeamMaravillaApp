# MichiCesta — Android

MichiCesta es una aplicación Android para gestionar listas de la compra, consultar recetas y añadir sus ingredientes a las listas. Está desarrollada en Kotlin con Jetpack Compose.

El proyecto parte de TeamMaravillaApp, desarrollada durante el ciclo de DAM. En esta versión se ha sustituido la API anterior por un backend propio con Spring Boot y MySQL, se ha mejorado la seguridad y la sincronización de datos y se ha renovado la interfaz.

**Curso:** 2026–2027 · IES de Teis (Vigo).

**Servidor:** [TeamMaravillaApiSpringBoot](https://github.com/Cris-2425/TeamMaravillaApiSpringBoot).

## Funcionalidades

- Registro, inicio y cierre de sesión; opción de recordar sesión.
- Creación, personalización, modificación y eliminación de listas de la compra.
- Gestión de productos, cantidades, estado de compra, búsqueda, filtros y modos de visualización.
- Consulta de recetas e incorporación de ingredientes a una lista.
- Recetas favoritas asociadas a la cuenta.
- Historial de listas consultadas y estadísticas de las listas actuales y del catálogo.
- Captura de fotografías de tiques y selección y recorte de la imagen de perfil.
- Temas Forest Day y Forest Night, selección automática según el sistema, interfaz en español e inglés e ilustraciones de Cupito.
- Manual de usuario integrado en PDF, adaptado al formato móvil y disponible sin conexión.
- Uso de datos locales sin conexión y sincronización posterior de listas, elementos y favoritos.

El catálogo inicial contiene 88 productos y 5 recetas. Las fotografías, las preferencias y el historial se gestionan localmente, al igual que las estadísticas.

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

La aplicación utiliza MVVM y sigue una arquitectura *offline-first*. La interfaz observa el estado de los ViewModels mediante StateFlow. Los repositorios gestionan el acceso a la API y a Room, que sirve como fuente local de datos para las listas y el catálogo.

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

Room almacena los productos, las recetas y sus ingredientes, las listas, los favoritos, la cuenta activa y los cambios pendientes de sincronización. Las migraciones de Room permiten actualizar el esquema sin borrar los datos existentes. Los datos antiguos sin propietario se mantienen separados de los de las cuentas registradas.

### Sincronización

Los cambios en las listas, sus productos y los favoritos se guardan primero en Room. WorkManager programa su envío cuando hay conexión y `SyncEngine` procesa las operaciones pendientes de la cuenta activa. De esta forma, es posible seguir utilizando las listas sin conexión.

Los identificadores UUID de las listas se generan en Android. Para facilitar los reintentos de sincronización, se envía la cantidad total de un producto en lugar de un incremento. La cola de operaciones y las revisiones locales evitan que una descarga sobrescriba cambios pendientes. La edición simultánea desde varios dispositivos todavía tiene limitaciones.

### Autenticación y seguridad

Tras iniciar sesión, la API devuelve un JWT que Android utiliza en las peticiones autenticadas. Si se activa la opción de recordar sesión, el token se cifra mediante AES-GCM con una clave de Android Keystore. Las contraseñas no se almacenan en el cliente.

La sesión y las operaciones pendientes se vinculan a la cuenta del usuario. `SessionLease` permite comprobar que las operaciones se sincronizan con la sesión correspondiente. Cuando caduca el token, es necesario volver a iniciar sesión para continuar la sincronización de los cambios pendientes.

La variante `debug` permite conexiones HTTP con el servidor local. En la variante `release` se bloquea el tráfico HTTP y se exige una URL HTTPS.

## Instalación y ejecución

### Requisitos

- Git, Android Studio y JDK 17 (o una versión compatible con AGP 8.13).
- Android SDK 36 y un emulador o dispositivo con Android 10 (API 29) o posterior.
- Docker con Docker Compose y motor Linux para ejecutar el servidor.
- Conexión a Internet para descargar las dependencias e imágenes iniciales.

### 1. Arrancar el servidor

Clonar el servidor y seleccionar la versión de entrega:

```powershell
git clone https://github.com/Cris-2425/TeamMaravillaApiSpringBoot.git
cd TeamMaravillaApiSpringBoot
git checkout V1.0_EntregaFinal
```

Seguir las instrucciones de configuración del [README de la API](https://github.com/Cris-2425/TeamMaravillaApiSpringBoot/blob/V1.0_EntregaFinal/README.md#puesta-en-marcha-con-docker-compose). Desde el directorio del servidor, una vez configurado `.env` con secretos propios:

```powershell
docker compose config --quiet
docker compose up -d --build
docker compose ps
```

Por defecto, la API se publica en `http://localhost:8080`. MySQL permanece en una red interna y sus datos se conservan en el volumen `mysql_data`. No utilizar `docker compose down -v` salvo que se quiera borrar deliberadamente la base de datos.

Si se habilita `API_DOCS_ENABLED=true`, la documentación interactiva está disponible en `http://localhost:8080/swagger-ui/index.html`.

### 2. Clonar el cliente Android

La entrega final se encuentra en `main` y se identifica con la etiqueta `V1.0_EntregaFinal`:

```powershell
git clone https://github.com/Cris-2425/TeamMaravillaApp.git
cd TeamMaravillaApp
git checkout V1.0_EntregaFinal
```

Abrir el directorio en Android Studio, sincronizar Gradle, seleccionar la variante `debug` y ejecutar en el emulador. La dirección predeterminada del servidor es `http://10.0.2.2:8080/`, que permite acceder al anfitrión desde el emulador de Android Studio.

También se puede compilar e instalar desde PowerShell, con un dispositivo conectado:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:installDebug
```

### 3. Dispositivo físico o puerto diferente

Para cambiar la dirección del servidor en la variante `debug`, utilizar la propiedad Gradle `SPRING_API_URL`. Se puede configurar localmente en `gradle.properties` o pasar mediante `-P`, sustituyendo la IP de ejemplo por la del equipo que ejecuta la API:

```powershell
.\gradlew.bat :app:installDebug -PSPRING_API_URL=http://192.168.1.100:8080/
```

La URL debe terminar en `/`. Para acceder desde otro equipo de la red local, ajustar `API_BIND_ADDRESS` en el `.env` del servidor a una interfaz accesible, comprobar el cortafuegos y recrear el servicio. No exponer el servidor HTTP de desarrollo a Internet.

Para la variante `release` se utiliza `SPRING_RELEASE_API_URL`, que requiere una dirección HTTPS. El valor predeterminado es un dominio de ejemplo. La aplicación se ejecuta en esta entrega mediante `debug` y el servidor local.

### 4. Primer uso

Registrar una cuenta e iniciar sesión desde la aplicación. En una instalación nueva del servidor estará disponible el catálogo inicial, pero será necesario crear una cuenta y sus listas.

## Identidad visual

La interfaz utiliza el diseño Forest Glass, con dos temas (Forest Day y Forest Night), fondos personalizables para las listas e ilustraciones de Cupito. Para crear una lista, primero se elige el nombre y el fondo y, después de guardarla, se añaden los productos.

Capturas de la aplicación en un emulador Pixel 7 con Android 16:

| Función | Forest Day | Forest Night |
| --- | :---: | :---: |
| Inicio de sesión | <img src="docs/michicesta/capturas/dia-login.webp" width="200" alt="Inicio de sesión, Forest Day"> | <img src="docs/michicesta/capturas/noche-login.webp" width="200" alt="Inicio de sesión, Forest Night"> |
| Inicio | <img src="docs/michicesta/capturas/dia-inicio.webp" width="200" alt="Inicio, Forest Day"> | <img src="docs/michicesta/capturas/noche-inicio.webp" width="200" alt="Inicio, Forest Night"> |
| Catálogo de recetas | <img src="docs/michicesta/capturas/dia-recetas.webp" width="200" alt="Catálogo de recetas, Forest Day"> | <img src="docs/michicesta/capturas/noche-recetas.webp" width="200" alt="Catálogo de recetas, Forest Night"> |
| Estadísticas | <img src="docs/michicesta/capturas/dia-estadisticas.webp" width="200" alt="Estadísticas, Forest Day"> | <img src="docs/michicesta/capturas/noche-estadisticas.webp" width="200" alt="Estadísticas, Forest Night"> |

### Gestión de listas

| Creación de una lista (Forest Day) | Detalle de una lista (Forest Night) |
| :---: | :---: |
| <img src="docs/michicesta/capturas/dia-crear-lista.webp" width="200" alt="Creación de una lista, Forest Day"> | <img src="docs/michicesta/capturas/noche-lista.webp" width="200" alt="Detalle de una lista, Forest Night"> |

Otras capturas: [preparación de una receta](docs/michicesta/capturas/dia-preparacion.webp) y [recetas favoritas](docs/michicesta/capturas/noche-favoritos.webp).

## Manual de usuario

- [Manual de usuario en formato A4 (12 páginas)](docs/michicesta/Manual_de_usuario_A4.pdf).
- [Manual adaptado a móviles (24 páginas)](app/src/main/assets/TeamMaravilla_Manual.pdf).

El manual está disponible sin conexión desde Perfil → Ayuda → Abrir manual offline. El visor permite pasar de página y desplazarse verticalmente por el documento.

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

Las pruebas cubren la gestión de sesión, la persistencia, las migraciones de Room, la sincronización, las peticiones HTTP y distintos componentes de la interfaz.

### Resultados de las pruebas

| Validación | Ejecutadas | Fallos | Omitidas | Evidencia |
| --- | ---: | ---: | ---: | --- |
| Android: pruebas JVM | 41 | 0 | 0 | [Informe](docs/michicesta/evidencias/android-unitarias.webp) |
| Android: pruebas instrumentadas | 76 | 0 | 0 | [Informe](docs/michicesta/evidencias/android-instrumentadas.webp) |
| Servidor: pruebas contra MySQL en Docker | 105 | 0 | 0 | [Resultado](docs/michicesta/evidencias/backend-pruebas.png) |
| **Total** | **222** | **0** | **0** | |

Las pruebas de Android se ejecutaron en Windows con Gradle 8.13 y un emulador Pixel 7 con Android 16. Las dos pruebas del visor PDF se repitieron tras actualizar el manual y ajustar el visor, sin fallos. Ambas forman parte de las 76 pruebas instrumentadas.

El análisis con `lintDebug` finalizó con 0 errores y 284 advertencias, relacionadas, entre otras cuestiones, con recursos sin utilizar, dependencias, recursos gráficos y el uso de HTTP en `debug`. [Informe de Lint](docs/michicesta/evidencias/android-lint.webp).

El 7 de diciembre se repitieron las pruebas de Android tras eliminar código en desuso. La compilación y las pruebas finalizaron correctamente. El análisis estático registró 292 advertencias y ningún error.
Las pruebas del servidor se ejecutaron contra una base de datos MySQL en un entorno Docker independiente.

Evidencias adicionales: [contenedores Docker](docs/michicesta/evidencias/docker.webp) y [Swagger UI](docs/michicesta/evidencias/swagger.webp).

Revisiones utilizadas en las pruebas: [Android](https://github.com/Cris-2425/TeamMaravillaApp/commit/37fce5dfb53cab9dea78ee8d39fa7ef82bae7e32) y [visor PDF](https://github.com/Cris-2425/TeamMaravillaApp/commit/0eac0321137ad515569631dca93bd40c4301b5eb).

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
- Resolución de conflictos al editar una lista desde varios dispositivos.
- Ajuste de los avisos de sincronización, que en algunas pantallas quedan parcialmente ocultos por la barra superior.
- Listas compartidas entre cuentas.
- Sincronización remota de fotografías y ampliación del catálogo.
- Validación de usabilidad con usuarios externos.

## Autoría

**Cristian R.** — Desarrollo de TeamMaravillaApp y MichiCesta.

**Rolando O.** — Colaboración en la documentación y el diseño inicial de TeamMaravillaApp.

Proyecto del ciclo de Desarrollo de Aplicaciones Multiplataforma (DAM), IES de Teis, curso 2026–2027.
