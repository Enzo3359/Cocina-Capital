# Cocina Capital

Aplicación móvil Android que conecta a personas con promociones gastronómicas de comercios locales mediante tickets digitales, validados en el local a través de un código QR. El backend está compuesto por tres microservicios propios en Spring Boot, desplegados en la nube.

**Asignatura:** DSY1105 — Desarrollo de Aplicaciones Móviles
**Institución:** Duoc UC — Ingeniería en Informática
**Grupo:** 6
**Evaluación:** Parcial 4 — Encargo (avance del EFT)

## Integrantes

- Enzo Moraga
- Dylan Elgueta
- Martín Roa

## Descripción del problema

Los comercios gastronómicos pequeños tienen dificultades para atraer clientes en horarios de baja demanda, y dependen de promociones informales difíciles de controlar: cupones impresos que se fotocopian, descuentos de palabra que no dejan registro o publicaciones en redes sociales sin seguimiento.

Cocina Capital resuelve esto con un circuito cerrado de tres actores:

- El **cliente** explora promociones cercanas, adquiere un ticket indicando cuántas personas asistirán y recibe un código QR único.
- El **personal del local** escanea ese QR y el sistema valida de forma atómica si el ticket es legítimo y si no fue usado antes.
- El **administrador** gestiona el catálogo de promociones: comercio, día y horario, consumo promedio por persona y porcentaje de descuento.

Cada ticket congela al momento de la compra el monto de la comisión y el monto del descuento, por lo que no cambian si la cuenta real del cliente en el local es distinta a la estimada.

**Modelo de negocio:** Cocina Capital cobra una comisión fija del **10%** sobre el consumo estimado (`cantidadPersonas × consumoPromedioPorPersona`) — eso es lo que el cliente paga en la app por el ticket. El **descuento** (un porcentaje que cada restaurante define para su promoción) es un monto distinto, en pesos, que el restaurante aplica directamente en el local al momento de pagar la cuenta real.

## Funcionalidades implementadas

### Autenticación y registro
- Registro de usuarios con validación por campo: nombre obligatorio, formato de correo mediante expresión regular, contraseña de mínimo 8 caracteres con al menos una letra y un dígito, confirmación coincidente y aceptación de términos.
- Verificación de correo duplicado contra la base de datos antes de crear la cuenta.
- Inicio de sesión con JWT (HS256): el token se guarda en memoria y se adjunta automáticamente a cada llamada a `ms-promociones` y `ms-tickets`.
- Tres roles diferenciados: `cliente`, `personal` y `administrador`. Toda cuenta nueva nace como `cliente`; el ascenso a `personal`/`administrador` es una operación manual sobre la base de datos, no un flujo de la app.

### Módulo cliente
- Listado de promociones con comercio, dirección, día/horario de validez y porcentaje de descuento.
- Cálculo de distancia en kilómetros entre la ubicación GPS del usuario y cada comercio, con ordenamiento de las promociones por cercanía.
- Adquisición de tickets indicando la cantidad de personas; el servidor calcula y congela el precio del ticket (comisión) y el monto del descuento.
- Compra offline: si no hay conexión al comprar, la compra se guarda localmente (DataStore) y se reintenta automáticamente con WorkManager en cuanto vuelve la conexión.
- Control de duplicados: un mismo usuario no puede tener dos tickets disponibles de la misma promoción (reforzado con un índice único parcial en la base de datos).
- Pantalla "Mis Tickets" con el código QR renderizado para cada ticket, más el código corto (8 caracteres) en texto como alternativa.
- Navegación entre secciones mediante barra inferior.

### Módulo personal del local
- Escaneo de códigos QR con la cámara del dispositivo (ML Kit Code Scanner).
- Validación del ticket contra el servidor de forma atómica, distinguiendo entre ticket inexistente, ya utilizado y válido, cada uno con su mensaje propio.
- Marcado automático del ticket como utilizado al validarlo correctamente, lo que impide un segundo canje (consulta SQL atómica en `ms-tickets`, sin condición de carrera).
- Ingreso manual del código como alternativa cuando no hay cámara disponible — por eso el código es corto (8 caracteres sin 0/O/1/I) en vez de un UUID.

### Módulo administrador
- Creación, edición y eliminación de promociones del catálogo (el borrado desactiva la promoción en vez de eliminarla físicamente, para no romper los tickets ya emitidos que la referencian).
- Búsqueda de la dirección del comercio en una API externa (OpenStreetMap/Nominatim) para obtener sus coordenadas automáticamente.
- Validación de los campos obligatorios antes de guardar, con retroalimentación visual por campo (mismos límites que valida el servidor).
- Persistencia inmediata de los cambios, reflejada en el listado del cliente mediante flujos reactivos (`StateFlow`).

## Endpoints utilizados

### API externa

| API | Endpoint | Uso |
|---|---|---|
| Nominatim (OpenStreetMap) | `GET https://nominatim.openstreetmap.org/search` | Convierte la dirección escrita por el administrador en coordenadas (latitud/longitud), consumida vía Retrofit |

### Microservicios propios

| Microservicio | Puerto | Endpoint | Rol requerido |
|---|---|---|---|
| ms-usuarios | 8081 | `POST /api/usuarios/registro` | público |
| ms-usuarios | 8081 | `POST /api/usuarios/login` | público |
| ms-promociones | 8082 | `GET /api/promociones` | cualquier usuario autenticado |
| ms-promociones | 8082 | `POST /api/promociones` | administrador |
| ms-promociones | 8082 | `PUT /api/promociones/{id}` | administrador |
| ms-promociones | 8082 | `DELETE /api/promociones/{id}` | administrador |
| ms-tickets | 8083 | `POST /api/tickets/comprar` | cliente |
| ms-tickets | 8083 | `GET /api/tickets/mis-tickets` | cualquier usuario autenticado |
| ms-tickets | 8083 | `POST /api/tickets/validar` | personal o administrador |

`ms-tickets` además llama internamente a `ms-promociones` (reenviando el JWT del usuario) para obtener los datos de la promoción al momento de comprar.

## Recursos nativos del dispositivo

La aplicación integra dos recursos nativos:

| Recurso | Implementación | Uso en la aplicación |
|---|---|---|
| **Cámara** | ML Kit Code Scanner (`play-services-code-scanner`) | Escaneo de los códigos QR de los tickets en la pantalla de validación del personal |
| **Ubicación GPS** | Fused Location Provider (`play-services-location`) | Obtención de la posición del usuario para calcular y ordenar las promociones por distancia |

El permiso de ubicación se solicita en tiempo de ejecución mediante `rememberLauncherForActivityResult`, aceptando tanto precisión aproximada como precisa. El escáner de ML Kit ejecuta su interfaz dentro de Google Play Services, en un proceso separado, por lo que la aplicación nunca accede directamente al flujo de la cámara y no requiere declarar el permiso `CAMERA` en el manifiesto.

## Arquitectura

### Android — MVVM

```
com.proyecto.cocinacapital
├── model/          Entidades de dominio (Usuario, Promocion, Ticket, Ubicacion)
├── network/        Retrofit: interfaces de API, DTOs, manejo de errores, token de sesión
├── repository/     Única puerta de entrada a la red; expone el estado como StateFlow
├── viewmodel/      Estado de UI, validación de formularios y reglas de negocio
├── view/           Composables de Jetpack Compose (screen/ y components/)
├── navigation/     NavHost y definición de rutas
├── offline/        Cola de compras pendientes (DataStore) cuando no hay conexión
├── work/           Worker de WorkManager que reintenta las compras encoladas
└── util/           Funciones auxiliares sin estado (distancia, QR, códigos)
```

**Decisiones de diseño relevantes:**

- **La lógica de validación está centralizada en los ViewModels**, no en los composables. La interfaz solo observa el `UiState` y lo refleja: no decide nada.
- **El estado se expone como `StateFlow`** y se consume con `collectAsState()`.
- **Los composables nunca llaman a la red directamente.** El flujo es siempre `View → ViewModel → Repository → API (Retrofit)`.
- **La sesión activa se maneja en un `SesionViewModel` compartido**, que el resto de los ViewModels consulta.

### Backend — 3 microservicios independientes (Spring Boot 4.2 / Java 21)

| Microservicio | Responsabilidad | Base de datos |
|---|---|---|
| `ms-usuarios` | Registro, login, emisión del JWT, roles | PostgreSQL propia |
| `ms-promociones` | CRUD de promociones (solo administrador) | PostgreSQL propia |
| `ms-tickets` | Compra y validación de tickets, cálculo de montos | PostgreSQL propia |

Los tres validan el JWT con el mismo secreto compartido; solo `ms-usuarios` lo emite. Cada uno corre en su propio contenedor Docker con su propia base de datos — no comparten tablas ni esquema.

## Pruebas unitarias

| Módulo | Pruebas | Herramientas |
|---|---|---|
| App Android (ViewModel / Repository) | 50 | JUnit4, MockK, kotlinx-coroutines-test |
| `ms-usuarios` | 13 | JUnit5, Mockito |
| `ms-promociones` | 22 | JUnit5, Mockito |
| `ms-tickets` | 23 | JUnit5, Mockito |

**Total: 108 pruebas automatizadas**, todas en verde.

Las pruebas de Android cubren la lógica de los `ViewModel` (validación de formularios, manejo de errores de red, compra offline) y de los `Repository` (mapeo de DTOs, actualización del estado en memoria), simulando el backend con mocks en vez de llamarlo de verdad.

## Despliegue y prueba de carga

El backend (los 3 microservicios + sus 3 bases de datos) está desplegado en una instancia **AWS EC2** (Amazon Linux, t3.medium) mediante Docker Compose.

Se probó su comportamiento bajo carga con **k6 (Grafana Cloud)**, simulando hasta 150 usuarios virtuales concurrentes haciendo el flujo completo (registro, ver promociones, comprar ticket): **0 errores**, tiempo de respuesta p95 de **92 ms**, sin que ningún contenedor se acercara a su límite de CPU o memoria.

## Tecnologías

| Componente | Versión / Detalle |
|---|---|
| Lenguaje (app) | Kotlin 2.2.10 |
| Interfaz | Jetpack Compose + Material 3 |
| Arquitectura app | MVVM |
| Red | Retrofit 2.11.0 + OkHttp 4.12.0 |
| Trabajo en segundo plano | WorkManager (reintento de compras offline) |
| Persistencia local | DataStore Preferences (cola de compras pendientes) |
| Backend | Spring Boot 4.2.0 / Java 21 / Maven |
| Base de datos backend | PostgreSQL 16 (una instancia por microservicio) |
| Autenticación | JWT (HS256) |
| Contenedores | Docker + Docker Compose |
| Infraestructura | AWS EC2 (Amazon Linux 2023) |
| Prueba de carga | k6 / Grafana Cloud |
| Generación de QR | ZXing Core 3.5.4 |
| Lectura de QR | ML Kit Code Scanner 16.1.0 |
| Ubicación | Google Play Services Location |
| Android Gradle Plugin | 9.3.3 |
| `minSdk` / `targetSdk` | 31 / 36 |

## Requisitos previos

- Android Studio en una versión compatible con AGP 9.3.3.
- JDK 21 (incluido en Android Studio como `jbr-21`).
- Android SDK Platform 37 instalado desde el SDK Manager.
- Dispositivo físico o emulador con **Android 12 o superior** y Google Play Services, y conexión a internet (la app se conecta a un backend remoto).

> **Nota sobre el emulador:** el escaneo de QR usa ML Kit Code Scanner, que depende de Google Play Services. En un emulador sin imagen de Play Store esa función no está disponible. Para probar el escaneo se requiere un dispositivo físico.

## Pasos para ejecutar

1. **Clonar el repositorio**

   ```bash
   git clone https://github.com/Enzo3359/Cocina-Capital.git
   ```

2. **Abrir el proyecto en Android Studio**

   `File → Open` y seleccionar la carpeta raíz del proyecto. Esperar a que termine la sincronización de Gradle.

3. **Instalar el SDK 37** si Android Studio lo solicita

   `Tools → SDK Manager → SDK Platforms → Android API 37 → Apply`

4. **Backend:** por defecto la app apunta al servidor desplegado en AWS. Si se quiere correr el backend localmente en vez de usar el de AWS, hay que levantar los 3 microservicios con Docker Compose y apuntar la app a `10.0.2.2` (emulador) agregando `apiHost=10.0.2.2` en `~/.gradle/gradle.properties` — esa propiedad nunca se versiona en el repositorio porque depende de la máquina de cada desarrollador.

5. **Ejecutar**

   Seleccionar el dispositivo o emulador en el selector y presionar `Run` (Shift + F10).

## Credenciales de prueba

Cuentas ya creadas en el backend desplegado:

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | `admin@cocinacapital.cl` | `admin123` |
| Personal del local | `personal@cocinacapital.cl` | `personal123` |
| Cliente | *Crear mediante el formulario de registro* | — |

## Cómo probar el flujo completo del QR

1. Registrarse como cliente desde el formulario de registro (o usar una cuenta ya creada).
2. En la pantalla de inicio, elegir una promoción y comprar un ticket indicando la cantidad de personas.
3. Entrar a "Mis Tickets" y ubicar el código QR generado (o el código corto en texto).
4. Cerrar sesión e ingresar con las credenciales de `personal`.
5. Pulsar "Escanear ticket" y apuntar la cámara al QR, o ingresar el código manualmente. El resultado esperado es **"Ticket válido"**.
6. Validar el mismo código una segunda vez. El resultado esperado es un error indicando que ya fue utilizado, lo que confirma que el cambio de estado se persistió correctamente en el servidor.

## APK firmado

El APK de release se firma con un keystore propio (`app/cocina-capital.jks`), configurado en `app/build.gradle.kts` (bloque `signingConfigs`). Se genera con `Build → Generate Signed Bundle / APK` en Android Studio, o con:

```bash
./gradlew assembleRelease
```

El archivo resultante queda en `app/release/app-release.apk`.

**Captura del APK firmado:**

![Carpeta con el APK generado](capturas/apk-archivo.png)

![Verificación de la firma con apksigner](capturas/apk-firmado.png)

## Planificación del trabajo

La distribución de tareas del equipo está documentada en Trello:

https://trello.com/invite/b/6aca9f5c2d6f6c6b4a05eed1/ATTI9f501f7cd3d78c33f04067fc71dc85e099C1B0AB/cocina-capital

## Estado del proyecto

Los tres microservicios, la app Android y su integración completa están implementados, probados (108 pruebas automatizadas) y desplegados en AWS. Para la entrega final del EFT se contemplan las retroalimentaciones recibidas en esta evaluación.
