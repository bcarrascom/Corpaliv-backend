# CorpalivApp

Aplicación móvil para **CORPALIV | Alba Lab**, organización que trabaja por la inclusión
social y laboral de personas con discapacidad múltiple. La app reúne en un solo lugar los
programas de inclusión, el catálogo de productos y servicios con impacto social y un
formulario para registrar la intención de colaborar (donación, alianza, voluntariado,
compra de productos o capacitación). Cada persona entra con su cuenta y ve lo que su rol
le permite: el equipo de vinculación gestiona las solicitudes recibidas y el administrador
mantiene el catálogo y las cuentas.

Proyecto de la asignatura **DSY1105 Desarrollo de Aplicaciones Móviles** (Duoc UC).

## Integrantes

- Bruno Carrasco
- Fernanda Céspedes

**Planificación:** [tablero de Trello](https://trello.com/b/qDxczHgM/corpaliv-fernandacespedes-brunocarrasco)
con las tareas repartidas y el enlace a cada pull request.

## Estructura del repositorio

```
├── CorpalivApp/                  App Android (Kotlin + Jetpack Compose, MVVM)
│   ├── app/src/main/...          Código de la app
│   ├── app/src/test/...          Pruebas unitarias de la app
│   ├── keystore/corpaliv.jks     Llave de firma del APK
│   └── keystore.properties       Configuración de la firma
├── Backend/
│   ├── ms-productos/             Microservicio de productos y servicios (puerto 8081)
│   ├── ms-programas/             Microservicio de programas de inclusión (puerto 8082)
│   ├── ms-colaboraciones/        Microservicio de solicitudes de colaboración (puerto 8083)
│   ├── ms-usuarios/              Microservicio de cuentas, sesión y roles (puerto 8084)
│   ├── sql/crear-bases.sql       Script de respaldo para crear las bases de datos
│   ├── iniciar-microservicios.bat  Arranca los cuatro microservicios
│   ├── compose.yaml, Dockerfile  Alternativa: backend completo con Docker
│   └── ms-*/src/test/...         Pruebas unitarias de cada microservicio
├── apk/CorpalivApp-release.apk   APK firmado (release)
└── docs/                         Capturas y evidencias
```

## Tecnologías

| Parte | Tecnologías |
|---|---|
| App | Kotlin, Jetpack Compose, Material 3, ViewModel + StateFlow (MVVM), Retrofit 3, Gson, OkHttp, DataStore, Room |
| Microservicios | Java 17, Spring Boot 4.2, Spring Web, Spring Data JPA, Bean Validation, BCrypt (`spring-security-crypto`), RestClient, Maven Wrapper |
| Base de datos | MySQL de XAMPP (MariaDB), una base por microservicio |
| API externa | [Open-Meteo](https://open-meteo.com) (clima actual, sin clave) |
| Pruebas | App: JUnit 4, MockK, kotlinx-coroutines-test, JaCoCo · Backend: JUnit 5, Mockito, JaCoCo |

## Roles y permisos

La app tiene **4 roles**. Al registrarse, toda persona queda como **Colaborador**; el
administrador puede cambiar el rol de cada cuenta.

| Rol | Qué puede hacer |
|---|---|
| **Visitante** (sin cuenta) | Ver programas, catálogo, clima de la sede y datos de contacto. Registrarse o iniciar sesión. |
| **Colaborador** | Lo del visitante + enviar solicitudes de colaboración y ver, editar y eliminar **las suyas**. Editar su perfil y su contraseña. |
| **Equipo de vinculación** | Lo del colaborador + **Panel de vinculación**: ver todas las solicitudes y cambiar su estado. |
| **Administrador** | Lo anterior + **CRUD de productos**, **usuarios y roles** (cambiar el rol de una cuenta o eliminarla) y eliminar cualquier solicitud. |

Los permisos se revisan **en la app** (cada pantalla muestra solo lo que el rol permite) y
**en los microservicios**: la app envía el id de la sesión en el encabezado `X-Usuario-Id`
y cada microservicio le pregunta a `ms-usuarios` el rol de esa cuenta antes de una acción
protegida. Si no hay sesión responde **401**, si el rol no alcanza **403** y si `ms-usuarios`
no responde **503**.

**Cuentas de ejemplo** (datos ficticios, se crean al arrancar `ms-usuarios`; clave `Corpaliv2026`):

| Correo | Rol |
|---|---|
| `admin@corpaliv.cl` | Administrador |
| `vinculacion@corpaliv.cl` | Equipo de vinculación |
| `camila.rojas@ejemplo.cl` | Colaborador |

## Funcionalidades

**Cuenta**
- **Registro** e **inicio de sesión** con validación por campo. La contraseña se guarda
  cifrada con BCrypt (mínimo 8 caracteres, con letras y números).
- **Recuperación de contraseña:** se pide un código de 6 dígitos que vence en 10 minutos y
  llega como **notificación** (simula el correo; si no hay permiso de notificaciones, se
  muestra en pantalla).
- **Perfil:** foto de perfil (tomada con la **cámara** o elegida de la **galería**), ver el
  rol, editar nombre y organización, cambiar la contraseña y cerrar sesión.
- La sesión queda guardada en el teléfono: al volver a abrir la app sigue iniciada.

**Para donantes, empresas y colaboradores**
- **Inicio** con el propósito de CORPALIV y tarjetas según el rol de la sesión.
- **Programas de inclusión** desde `ms-programas`, con **favoritos** (estrella) guardados en el
  teléfono con Room.
- **Catálogo de productos y servicios** desde `ms-productos`: categoría, precio en pesos
  ("Precio a convenir" para servicios), disponibilidad y detalle expandible.
- **Formulario "Colabora con nosotros"** con validación por campo (nombre, organización,
  correo, tipo de colaboración, cantidad de personas, fecha con calendario y aceptación).
  Se rellena con los datos de la cuenta, se envía a `ms-colaboraciones` y se confirma con
  una **notificación**.
- **Contacto directo:** llamar, escribir un correo o abrir el mapa de la sede.
- **Clima actual en la sede** desde la API externa Open-Meteo.
- **Mis solicitudes:** las solicitudes de la cuenta, con su estado, **edición** y **eliminación**.

**Para el equipo de vinculación**
- **Panel de vinculación:** todas las solicitudes recibidas y cambio de estado
  (Pendiente, Contactado o Cerrada).

**Para el administrador**
- **Administrar productos:** crear, editar y eliminar productos y servicios del catálogo con
  un formulario validado (nombre, descripción, precio opcional, categoría y disponibilidad).
- **Usuarios y roles:** ver todas las cuentas, cambiar su rol y eliminarlas (la propia
  cuenta no se puede cambiar ni eliminar).

**Recursos nativos del teléfono**

| Recurso | Dónde se usa | Permiso |
|---|---|---|
| **Cámara** (`TakePicture` + `FileProvider`) | Foto de perfil en "Mi perfil" | `CAMERA`, se pide la primera vez que se toca "Tomar foto". Si se niega, la app explica cómo activarlo. |
| **Galería** (Photo Picker de Android) | Foto de perfil en "Mi perfil" | Ninguno: la persona elige una sola foto y la app recibe solo esa. |
| **Notificaciones** | Confirmación de solicitud enviada y código de recuperación | `POST_NOTIFICATIONS` (Android 13 o superior). |
| **Teléfono, correo y mapa** (intents) | Contacto directo en "Colabora con nosotros" | Ninguno: abren la app correspondiente del teléfono. |
| **Red local** | Conexión con los microservicios del PC | `ACCESS_LOCAL_NETWORK` (Android 17), se pide al abrir la app. |

**Identidad visual:** ícono y logo propios (un sol del alba, por Alba Lab) dibujados en
vector, colores de la marca y pantalla de inicio con el ícono.

**Manejo de errores:** cada pantalla muestra un estado de carga, un mensaje claro si no hay
conexión o el servidor responde con error (incluido el mensaje que envía el microservicio,
como "Esta acción es solo para administradores") y un botón **Reintentar**.

### Capturas

| Inicio | Iniciar sesión | Mi perfil (foto) |
|---|---|---|
| ![Inicio](docs/capturas/inicio.png) | ![Iniciar sesión](docs/capturas/login.png) | ![Mi perfil](docs/capturas/perfil.png) |

| Programas (favoritos) | Catálogo | Colabora con nosotros |
|---|---|---|
| ![Programas](docs/capturas/programas.png) | ![Catálogo](docs/capturas/catalogo.png) | ![Formulario](docs/capturas/colaborar.png) |

| Mis solicitudes | Panel de vinculación | Administrar productos |
|---|---|---|
| ![Mis solicitudes](docs/capturas/solicitudes.png) | ![Panel](docs/capturas/panel.png) | ![Administrar productos](docs/capturas/admin_productos.png) |

| Usuarios y roles |
|---|
| ![Usuarios y roles](docs/capturas/usuarios.png) |

## Arquitectura

**App (MVVM):**
```
Pantalla (Compose) ──► ViewModel (StateFlow) ──► Repository ──► ApiService (Retrofit) ──► microservicio / API externa
                                                     ├────────► SesionLocal (DataStore) ──► sesión guardada en el teléfono
                                                     └────────► ProgramaFavoritoDao (Room) ──► favoritos guardados en el teléfono
```
- Las pantallas solo muestran el estado y avisan las acciones al ViewModel.
- Los ViewModels validan, llaman al repositorio y manejan los errores de red.
- Los repositorios aíslan de dónde vienen los datos (red o almacenamiento local). `ProgramaRepository`
  junta las dos fuentes: los programas desde la red y los favoritos desde Room.
- Los roles son una **clase sellada** `Rol` con una subclase por rol: cada una sobrescribe
  solo los permisos que tiene (herencia y polimorfismo). La interfaz pregunta
  `rol.puedeAdministrar()` sin saber qué rol es.

**Microservicios (en capas):**
```
Controller (endpoints REST) ──► Service (lógica) ──► Repository (Spring Data JPA) ──► MySQL
     └──► VerificadorPermisos ──► ClienteUsuarios (RestClient) ──► ms-usuarios
```
- Cada microservicio tiene su propia base de datos (`corpaliv_productos`,
  `corpaliv_programas`, `corpaliv_colaboraciones`, `corpaliv_usuarios`).
- Los errores se responden en JSON con un mensaje claro: **400** datos no válidos (con el
  mensaje de cada campo), **401** sin sesión, **403** sin permiso, **404** id inexistente y
  **409** correo ya registrado.
- Los errores son una jerarquía de clases: una clase base abstracta (`ExcepcionNegocio`,
  `ExcepcionPermiso`) y una subclase por caso, que define su propio código HTTP. Un solo
  manejador los atiende a todos (polimorfismo).

### Almacenamiento local y externo

| Dónde | Qué se guarda | Por qué ahí |
|---|---|---|
| **Externo:** microservicios + MySQL | Productos, programas, solicitudes y cuentas | Son datos compartidos: lo que envía un colaborador lo ve el equipo de vinculación en otro teléfono. Tienen que estar en un servidor. |
| **Local:** DataStore (`SesionLocal`) | La sesión: id, nombre, correo, organización y rol de la cuenta | Es dato de este teléfono: permite abrir la app con la sesión iniciada sin volver a pedir la contraseña. La contraseña nunca se guarda en el teléfono. |
| **Local:** almacenamiento interno (`AlmacenFotos`) | La foto de perfil, en `fotos/perfil_<id>.jpg` (una por cuenta, achicada a ~512 px) | Es una imagen personal de este teléfono: no hace falta subirla al servidor. Va en la carpeta privada de la app, que otras apps no pueden leer. |
| **Local:** Room (`ProgramaFavorito` + `ProgramaFavoritoDao`) | Los ids de los programas marcados como favoritos | Es una preferencia de este teléfono. El DAO devuelve un `Flow`: cuando cambia la tabla, la estrella se actualiza sola. |

## Endpoints

### Microservicios propios

Las rutas marcadas con 🔒 exigen el encabezado `X-Usuario-Id` con el id de la cuenta.

**ms-productos** · `http://localhost:8081`

| Método | Ruta | Descripción | Quién |
|---|---|---|---|
| GET | `/api/productos` | Lista todos los productos y servicios | Todos |
| GET | `/api/productos/{id}` | Obtiene uno por id | Todos |
| POST | `/api/productos` 🔒 | Crea un producto (201) | Administrador |
| PUT | `/api/productos/{id}` 🔒 | Actualiza un producto | Administrador |
| DELETE | `/api/productos/{id}` 🔒 | Elimina un producto (204) | Administrador |

**ms-programas** · `http://localhost:8082`

| Método | Ruta | Descripción | Quién |
|---|---|---|---|
| GET | `/api/programas` | Lista todos los programas | Todos |
| GET | `/api/programas/publicados` | Lista los programas publicados y activos | Todos |
| GET | `/api/programas/{id}` | Obtiene uno por id | Todos |
| POST | `/api/programas` 🔒 | Crea un programa | Administrador |
| PUT | `/api/programas/{id}` 🔒 | Actualiza un programa | Administrador |
| DELETE | `/api/programas/{id}` 🔒 | Elimina un programa | Administrador |

**ms-colaboraciones** · `http://localhost:8083`

| Método | Ruta | Descripción | Quién |
|---|---|---|---|
| GET | `/api/colaboraciones` 🔒 | Lista todas las solicitudes (la más nueva primero) | Vinculación y administrador |
| GET | `/api/colaboraciones?correo={correo}` 🔒 | Lista las solicitudes de un correo | El dueño del correo o el equipo |
| GET | `/api/colaboraciones/{id}` 🔒 | Obtiene una por id | El dueño o el equipo |
| POST | `/api/colaboraciones` 🔒 | Crea una solicitud con el correo de la cuenta; parte "Pendiente" (201) | Cualquier cuenta |
| PUT | `/api/colaboraciones/{id}` 🔒 | Edita los datos (no cambia el estado) | El dueño |
| PATCH | `/api/colaboraciones/{id}/estado` 🔒 | Cambia el estado: `{ "estado": "Contactado" }` | Vinculación y administrador |
| DELETE | `/api/colaboraciones/{id}` 🔒 | Elimina una solicitud (204) | El dueño o el administrador |

**ms-usuarios** · `http://localhost:8084`

| Método | Ruta | Descripción | Quién |
|---|---|---|---|
| POST | `/api/usuarios/registro` | Crea una cuenta como Colaborador (201; 409 si el correo existe) | Todos |
| POST | `/api/usuarios/login` | Inicia sesión y devuelve la cuenta (401 si los datos no coinciden) | Todos |
| GET | `/api/usuarios/{id}` | Obtiene una cuenta (la usan los otros microservicios para saber el rol) | Todos |
| PUT | `/api/usuarios/{id}` 🔒 | Edita nombre y organización | La propia cuenta |
| PUT | `/api/usuarios/{id}/contrasena` 🔒 | Cambia la contraseña pidiendo la actual (204) | La propia cuenta |
| POST | `/api/usuarios/recuperacion` | Genera un código de recuperación de 6 dígitos (vence en 10 minutos) | Todos |
| POST | `/api/usuarios/recuperacion/confirmar` | Cambia la contraseña con el código (204) | Todos |
| GET | `/api/usuarios` 🔒 | Lista todas las cuentas | Administrador |
| PATCH | `/api/usuarios/{id}/rol` 🔒 | Cambia el rol: `{ "rol": "VINCULACION" }` | Administrador (no el propio) |
| DELETE | `/api/usuarios/{id}` 🔒 | Elimina una cuenta (204) | Administrador (no la propia) |

Desde el emulador, la app usa `10.0.2.2` en lugar de `localhost` (es la dirección del PC
vista desde el emulador).

### API externa

**Open-Meteo** · `https://api.open-meteo.com`

| Método | Ruta | Uso en la app |
|---|---|---|
| GET | `/v1/forecast?latitude=-33.45&longitude=-70.66&current=temperature_2m,weather_code,wind_speed_10m&timezone=America/Santiago` | Clima actual en la sede (temperatura, estado del tiempo y viento) |

## Pasos para ejecutar

### Requisitos
- **JDK 17** (revisar con `java -version`). Maven no hace falta: cada microservicio trae Maven Wrapper.
- **XAMPP** con MySQL (MariaDB).
- **Android Studio 2026.2 o más nuevo** (el proyecto usa AGP 9.4 y compila con el JDK 25 de
  JetBrains que trae Android Studio), con el SDK de Android 37 y un emulador.
- Conexión a internet la primera vez (se descargan las dependencias).

### 1. Base de datos
1. Abrir el **XAMPP Control Panel** y presionar **Start** en **MySQL**.
2. No hace falta crear nada: cada microservicio crea su base de datos y sus tablas al
   arrancar, y carga datos de ejemplo. Si fallara, ejecutar `Backend/sql/crear-bases.sql`
   en phpMyAdmin.
3. Se usa el usuario `root` sin contraseña (el de XAMPP por defecto). Si el MySQL tiene
   otra clave, definir las variables de entorno `DB_USER` y `DB_PASSWORD` antes de arrancar.

### 2. Microservicios
Opción rápida: doble clic en **`Backend/iniciar-microservicios.bat`**. Se abre una ventana
por microservicio.

Opción manual, una terminal por microservicio:
```powershell
cd Backend\ms-usuarios
.\mvnw.cmd spring-boot:run
```
(repetir en `ms-productos`, `ms-programas` y `ms-colaboraciones`). Conviene arrancar
`ms-usuarios` primero: los demás le preguntan el rol de cada cuenta.

Cada ventana debe terminar con `Started ...Application`. Para comprobarlo, abrir en el
navegador http://localhost:8081/api/productos, http://localhost:8082/api/programas y
http://localhost:8084/api/usuarios/1. (`/api/colaboraciones` pide sesión: sin el
encabezado responde 401, que también confirma que está arriba).

### 3. App
1. En Android Studio: **File → Open** → carpeta **`CorpalivApp`**. Esperar el Gradle Sync.
2. Elegir el emulador y presionar **▶ Run**.
3. En Android 17, aceptar el permiso de **dispositivos cercanos / red local**: sin él,
   Android bloquea la conexión con los microservicios del PC. Aceptar también el de
   **notificaciones** (confirmación de solicitudes y código de recuperación).
4. Tocar **Ingresar** y entrar con una de las cuentas de ejemplo, o crear una cuenta nueva.

Para usar un teléfono físico, cambiar `10.0.2.2` por la IP del PC en
`data/remote/ApiConfig.kt` y en `res/xml/network_security_config.xml` (el PC y el
teléfono deben estar en la misma red Wi-Fi).

### 4. Instalar el APK firmado (sin compilar)
```powershell
adb uninstall com.example.corpalivapp
adb install apk\CorpalivApp-release.apk
```

### Si algo falla

| Síntoma | Solución |
|---|---|
| Gradle Sync: `jlink executable ... does not exist` | Gradle tomó un Java 25 sin `jlink` (por ejemplo, el de la extensión Java de VS Code). En **Settings → Build Tools → Gradle → Advanced**, elegir **Vendor: JetBrains**. Si no hay un JDK 25 de JetBrains, Gradle lo descarga solo (necesita internet). |
| La app muestra "No se pudo conectar con el servidor" | Revisar que los microservicios estén arriba y que el permiso de **dispositivos cercanos** esté concedido (Ajustes → Apps → Corpaliv → Permisos). |
| Microservicio: `Communications link failure` | MySQL está apagado: **Start** en XAMPP y volver a arrancar el microservicio. |
| Microservicio: `Access denied for user 'root'` | El MySQL tiene clave: `$env:DB_PASSWORD="la-clave"` y arrancar desde esa misma terminal. |
| `adb install` falla con `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | Hay instalada una versión con otra firma (debug): `adb uninstall com.example.corpalivapp` y volver a instalar. |

## Ejecutar el backend con Docker (alternativa)

Abre Docker Desktop con contenedores Linux, o usa Docker Engine con el plugin Docker Compose.
Desde la raíz del repositorio, ejecuta:

```powershell
cd Backend
docker compose up --build -d
docker compose ps
```

Compose compila los cuatro microservicios con Java 17 e inicia MariaDB con una base por
servicio. Dentro de Docker, los microservicios encuentran a `ms-usuarios` por su nombre
(`USUARIOS_URL`). Comprueba que responden en los mismos puertos (8081 a 8084) y abre la app
como en el paso **3. App**.

Para ver los logs o detener los contenedores, ejecuta desde `Backend`:

```powershell
docker compose logs -f
docker compose down
```

Sal de la vista de logs con Ctrl+C. El volumen de MariaDB conserva los datos al
ejecutar `docker compose down`. Usa esta configuración y sus credenciales para
desarrollo local.

## Pruebas unitarias

### App

201 pruebas sobre la lógica de la app: validadores (colaboración, cuenta y producto),
traductor del clima, roles, repositorios y ViewModels (éxito, sin conexión y error HTTP con
el mensaje del servidor) y foto de perfil. La API, la sesión local y el almacenamiento de
fotos se reemplazan por *mocks* con MockK, así que las pruebas no necesitan los microservicios.

```powershell
cd CorpalivApp
.\gradlew.bat reporteCobertura
```
Reporte: `CorpalivApp/app/build/reports/jacoco/reporteCobertura/html/index.html`.
Cobertura de la lógica (ViewModels, repositorios, validación, clima y roles): **99% de líneas**.

![Cobertura](docs/cobertura.png)

### Microservicios

Pruebas con JUnit 5 y Mockito del **Service** (reglas de negocio) y de los **permisos por
rol** de cada microservicio. El repositorio, el cliente HTTP hacia `ms-usuarios` y el cifrador
de contraseñas se reemplazan por *mocks*: no se usa la base de datos ni se levanta Spring.

| Microservicio | Pruebas | Cobertura (service y permisos) |
|---|---|---|
| ms-productos | 15 | 100% |
| ms-programas | 16 | 100% |
| ms-colaboraciones | 17 | 100% |
| ms-usuarios | 22 | 100% |

```powershell
cd Backend\ms-usuarios
.\mvnw.cmd test "-Dtest=*Test"
```
Reporte: `target/site/jacoco/index.html` dentro de cada microservicio. Sin el filtro
(`.\mvnw.cmd test`) también corre `contextLoads`, que levanta el microservicio completo y
necesita MySQL encendido.

#### Pruebas de Programas

`ProgramaServiceTest` contiene nueve pruebas unitarias con JUnit y Mockito para el
listado, la búsqueda por ID, la creación, la actualización y la eliminación.
`VerificadorPermisosTest` agrega siete pruebas de los permisos por rol (las mismas reglas
que en ms-productos).

```powershell
cd Backend\ms-programas
.\mvnw.cmd test "-Dtest=*Test"
```

## APK firmado

- APK: [`apk/CorpalivApp-release.apk`](apk/CorpalivApp-release.apk)
- Llave: [`CorpalivApp/keystore/corpaliv.jks`](CorpalivApp/keystore/corpaliv.jks) (alias `corpaliv`, válida por 25 años)
- Configuración: [`CorpalivApp/keystore.properties`](CorpalivApp/keystore.properties) y
  `signingConfigs` en [`CorpalivApp/app/build.gradle.kts`](CorpalivApp/app/build.gradle.kts)

Pasos con que se generó:
1. Android Studio → **Build → Generate Signed App Bundle or APK → APK** → **Create new...**
   para crear la llave `corpaliv.jks`.
2. `signingConfigs.release` en `app/build.gradle.kts` lee `keystore.properties` y firma el
   APK de release; R8 lo optimiza y `keepRules/rules.keep` conserva los modelos JSON.
3. `.\gradlew.bat assembleRelease` genera el APK firmado.
4. Se verificó con `apksigner verify --print-certs` y se probó en el emulador.

**Firma del APK** (`apksigner verify --print-certs`):

![Firma del APK](docs/firma-apk.png)

**Llave** (`keytool -list -v -keystore corpaliv.jks`):

![Llave jks](docs/llave-jks.png)

> La llave y sus contraseñas se incluyen en el repositorio porque la evaluación lo pide.
> En un proyecto real nunca se suben: se guardan fuera del repositorio.
