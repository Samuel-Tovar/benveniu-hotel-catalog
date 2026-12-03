# Benveniu Hotel

Aplicación Android desarrollada en **Kotlin con Jetpack Compose** para la asignatura **Aplicativos Móviles**.

**Versión:** Tercer corte — proyecto final académico.

## Descripción y objetivo

Benveniu Hotel permite consultar habitaciones, calcular el costo de una estadía y gestionar reservas. Integra almacenamiento local, servicios REST, registro y autenticación local de huéspedes, información meteorológica, un sensor físico y captura de evidencias fotográficas. Su objetivo es aplicar los conocimientos de desarrollo móvil a un caso de uso hotelero, mediante una arquitectura organizada y una interfaz en tonos café, beige y dorado.

## Evolución del proyecto

| Corte | Funcionalidades |
|---|---|
| Primero | Catálogo, filtros, ordenamiento, selección de noches, cálculo de precios, navegación y temas claro/oscuro. |
| Segundo | CRUD local de reservas, cancelación, historial, Room, Repository y ViewModel. |
| Tercero | Refactorización de interfaz, mejora del formulario, registro e inicio de sesión multiusuario, CRUD REST, clima, sensor de luz, cámara y manejo de errores. |

## Pantallas y funcionalidades

- **Inicio de sesión y registro:** acceso con cuentas de demostración o cuentas nuevas, registro con nombre, apellido, correo y contraseña, y cierre de sesión.
- **Inicio:** bienvenida e información meteorológica de Pereira, con actualización manual.
- **Habitaciones:** catálogo de habitaciones Individual, Doble, Matrimonial, Familiar, Suite Junior y Suite Presidencial; filtros, ordenamiento y selección de noches.
- **Mis reservas:** creación, consulta, edición, cancelación, historial, eliminación y sincronización remota. Cada usuario consulta sus propias reservas.
- **Evidencias fotográficas:** captura y consulta de fotografías asociadas a una reserva y a su usuario.
- **Tema:** selección manual o adaptación automática mediante el sensor de luz ambiental.

## Correcciones del segundo corte

- Separación de la interfaz de MainActivity en pantallas y componentes reutilizables.
- La creación de reservas aprovecha la duración seleccionada en el catálogo.
- Selección de fecha de entrada mediante calendario y cálculo automático de la fecha de salida según las noches, sin solicitar información redundante.

## Tecnologías y arquitectura

Kotlin, Jetpack Compose, Material Design 3, Navigation Compose, Room/SQLite, DAO, Repository, ViewModel, Flow/StateFlow, Retrofit, MockAPI, Open-Meteo, Android SensorManager, CameraX y Gradle.

La aplicación sigue una organización por capas basada en MVVM:

- **Interfaz:** MainActivity, HotelCatalogApp, pantallas y componentes Compose.
- **Estado y lógica:** HotelViewModel y ClimaViewModel.
- **Datos:** HotelRepository, HabitacionEntity, ReservaEntity, UsuarioEntity, HabitacionDao, ReservaDao, UsuarioDao y HotelDatabase.
- **Servicios remotos:** ReservasApi y ClimaApi.
- **Sesión:** SessionStore y SessionRoot.
- **Hardware:** SensorReader, CameraPanel y EvidenciaDialog.

Flujo de reservas: interfaz → ViewModel → Repository → Room / API REST.

## API REST de reservas

Servicio propio de demostración configurado mediante MockAPI y consumido con Retrofit.

URL base: `https://6b10c77c1d9340df4e95f7ba.mockapi.io/api/v1/`

Recurso: [reservas](https://6b10c77c1d9340df4e95f7ba.mockapi.io/api/v1/reservas).

| Método | Ruta relativa | Operación |
|---|---|---|
| GET | `/reservas` | Consultar y sincronizar reservas. |
| POST | `/reservas` | Crear una reserva. |
| PUT | `/reservas/{id}` | Editar o cancelar una reserva. |
| DELETE | `/reservas/{id}` | Eliminar una reserva remota. |

Campos: `id`, `usuarioId`, `habitacionId`, `nombreHuesped`, `fechaEntrada`, `fechaSalida`, `estado`.

Room conserva las reservas localmente. Si falla la conexión, la aplicación informa del error y permite consultar los datos previamente almacenados. Las reservas locales antiguas no se suben automáticamente al servicio remoto.

## API externa: Open-Meteo

Servicio independiente de información meteorológica para Pereira, Colombia.

- Documentación: https://open-meteo.com/en/docs
- Servicio GET: `https://api.open-meteo.com/v1/forecast`
- Uso: consultar temperatura y condiciones meteorológicas actuales para ayudar al huésped a planificar sus actividades.
- La interfaz permite actualizar los datos y presenta estados de carga y error.

## Registro y autenticación local

El huésped puede crear una cuenta desde la pantalla de inicio de sesión, ingresando nombre, apellido, correo electrónico, contraseña y confirmación. Se valida el formato del correo, la longitud de la contraseña (8 a 128 caracteres), la coincidencia de ambas contraseñas y la ausencia de correos duplicados.

Los nuevos usuarios se almacenan en Room con un identificador UUID. Las contraseñas de las cuentas nuevas se derivan mediante PBKDF2-HMAC-SHA1 (1 300 000 iteraciones, 256 bits) con una sal aleatoria individual de 16 bytes; no se almacenan en texto plano. La sesión se conserva mediante SharedPreferences.

La base de datos utiliza la versión 4. La migración de 3 a 4 añade la tabla `usuarios` y un índice único para el correo, conservando las reservas existentes. Las cuentas de demostración mantienen sus identificadores originales.

## Usuarios de prueba

| Usuario | Correo | Contraseña |
|---|---|---|
| Huésped 1 | `huesped1@benveniu.com` | `Hotel123` |
| Huésped 2 | `huesped2@benveniu.com` | `Hotel456` |

Son credenciales predefinidas exclusivamente académicas, no contraseñas de producción. No es obligatorio utilizarlas: cualquier huésped puede registrar una cuenta local. La sesión se conserva localmente y las reservas y fotografías se separan por usuario dentro de la aplicación.

## Instalación

### Requisitos

- Android Studio y Android SDK configurados.
- Dispositivo Android API 24 o superior (según los requisitos documentados del proyecto).
- Conexión a Internet para los servicios remotos.
- Cámara y sensor de luz ambiental para probar las funciones de hardware.

### Clonar y compilar

```powershell
git clone -b tercer-corte https://github.com/Samuel-Tovar/benveniu-hotel-catalog.git
cd benveniu-hotel-catalog
.\gradlew.bat assembleDebug
```

También se puede abrir el proyecto en Android Studio, sincronizar Gradle y ejecutar la aplicación en un dispositivo conectado.

El APK se genera en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Transferir el APK al teléfono y autorizar la instalación desde la fuente correspondiente si Android lo solicita. Es un APK de depuración destinado a evaluación académica.

## Guía de pruebas

### Reservas, API REST y Room

1. Iniciar sesión como Huésped 1.
2. Explorar el catálogo, aplicar filtros, seleccionar noches y crear una reserva.
3. Comprobar la fecha de salida automática y la aparición de la reserva en Activas.
4. Editar la reserva y verificar los cambios en MockAPI.
5. Para probar GET, modificar el nombre de un huésped desde el panel autorizado de MockAPI y pulsar **Actualizar reservas** en la aplicación.
6. Cerrar y abrir la aplicación; verificar que las reservas permanecen.
7. Cancelar la reserva, consultar Historial y eliminarla. Verificar el cambio remoto.
8. Desactivar Internet e intentar reservar: debe aparecer un error sin perder los datos locales. Restablecer la conexión y volver a intentar.

### Inicio de sesión y separación de usuarios

1. Intentar iniciar sesión con credenciales incorrectas.
2. Crear una reserva con Huésped 1 y cerrar sesión.
3. Iniciar sesión como Huésped 2 y comprobar que no aparecen las reservas ni fotografías del usuario anterior.
4. Regresar a Huésped 1 y verificar sus datos.

### Registro de nuevos huéspedes

1. Cerrar sesión y seleccionar la opción de registro.
2. Introducir nombre, apellido, un correo ficticio válido y una contraseña de al menos ocho caracteres. Confirmar la contraseña.
3. Comprobar el rechazo de correos inválidos, contraseñas cortas, confirmaciones distintas y correos duplicados.
4. Crear la cuenta e iniciar sesión; verificar el nombre en la cabecera.
5. Crear una reserva y capturar fotografías.
6. Reiniciar la aplicación y comprobar la persistencia de la cuenta y sus datos.
7. Cambiar a las cuentas de prueba y comprobar que conservan sus propios datos.

Las pruebas de registro, migración y regresión fueron reportadas como satisfactorias en el teléfono de desarrollo.

### Clima

1. Abrir Inicio y comprobar la información meteorológica de Pereira.
2. Pulsar **Actualizar clima**.
3. Desactivar Internet y actualizar nuevamente; comprobar el mensaje de error y recuperar la conexión.

### Sensor físico de iluminación

1. Activar el tema automático en un teléfono con sensor de luz.
2. Cubrir el sensor: por debajo de 50 lux debe activarse el tema oscuro.
3. Iluminar el sensor: por encima de 150 lux debe activarse el tema claro.
4. Entre ambos umbrales se conserva el tema anterior para evitar cambios repetitivos.
5. Desactivar el modo automático y comprobar el cambio manual de tema.

### Cámara y evidencias

1. Abrir una reserva y seleccionar **Evidencias fotográficas**.
2. Conceder el permiso de cámara y comprobar la vista previa.
3. Capturar varias fotografías y comprobar que aparecen en la galería de la reserva.
4. Cerrar completamente la aplicación, volver a abrirla y comprobar que las fotografías permanecen.
5. Cambiar de usuario y verificar la separación de evidencias.
6. Denegar el permiso de cámara y comprobar que la aplicación no se cierra.

### Robustez

Se realizaron pruebas funcionales en un teléfono Android: pérdida y recuperación de conexión, credenciales incorrectas, separación de usuarios, validación del nombre del huésped, pulsaciones repetidas al confirmar reservas, salida y retorno durante el uso de cámara, persistencia y cambios de tema. Todas estas pruebas fueron reportadas como satisfactorias durante el desarrollo.

## Capturas de pantalla

Capturas reales de la versión final en el dispositivo de pruebas.

### Acceso y registro

Inicio de sesión | Registro
--- | ---
<img src="screenshots/login.png" width="260" alt="Inicio de sesión"> | <img src="screenshots/registro.png" width="260" alt="Registro">

### Inicio y reservas

Clima de Pereira | Formulario de reserva
--- | ---
<img src="screenshots/inicio.png" width="260" alt="Clima de Pereira"> | <img src="screenshots/formulario_reserva.png" width="260" alt="Formulario de reserva">

Calendario | Historial
--- | ---
<img src="screenshots/calendario.png" width="260" alt="Calendario"> | <img src="screenshots/historial.png" width="260" alt="Historial">

### Cámara y evidencias

Vista previa | Prueba de cámara
--- | ---
<img src="screenshots/camara.png" width="260" alt="Vista previa"> | <img src="screenshots/camara_prueba.png" width="260" alt="Prueba de cámara">

Captura guardada | Galería
--- | ---
<img src="screenshots/captura_fotografica.png" width="260" alt="Captura guardada"> | <img src="screenshots/evidencias.png" width="260" alt="Galería">

Las capturas no sustituyen las pruebas de sincronización, persistencia ni respuesta del sensor.

## Limitaciones conocidas

- Las cuentas nuevas existen únicamente en el dispositivo donde se registran. No hay verificación de titularidad del correo ni recuperación de contraseña por correo.
- Autenticación local de demostración, sin servidor de identidad ni autorización remota segura. Las cuentas de prueba tienen credenciales predefinidas. MockAPI no debe utilizarse con datos personales reales.
- Las fotografías se almacenan en el dispositivo, no se sincronizan entre teléfonos y no se eliminan automáticamente al borrar una reserva.
- Las operaciones remotas y la actualización meteorológica requieren Internet; no existe una cola de escritura offline garantizada.
- Las pruebas físicas se realizaron en el dispositivo de desarrollo; falta validar otros modelos y el comportamiento en equipos sin sensor de luz.

## Repositorio y contexto académico

[Benveniu Hotel — GitHub](https://github.com/Samuel-Tovar/benveniu-hotel-catalog)

- `master`: versión del segundo corte.
- `tercer-corte`: versión final del proyecto.

Proyecto desarrollado para la asignatura Aplicativos Móviles como evolución de las entregas anteriores.
