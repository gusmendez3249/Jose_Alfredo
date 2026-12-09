## Videos de Demostración

<p align="center">
  <!-- Video Presidencia -->
  <a href="https://drive.google.com/file/d/1dLFeqdP5TnHkWoP2MHVgiJjMQGENU93T/view?usp=sharing" target="_blank">
    <img width="45%" src="https://github.com/user-attachments/assets/c293ed36-3619-4b3c-909d-5f65cc7f6f1a" alt="Ver Video Presidencia" />
  </a>
  &nbsp;&nbsp;&nbsp;&nbsp;
  <!-- Video Exposición -->
  <a href="https://drive.google.com/file/d/12nPtrItlh9Xz9OyqE5wiD0VzrLD60jWl/view?usp=sharing" target="_blank">
    <img width="45%" src="https://github.com/user-attachments/assets/e2107fb9-f226-4423-8b4b-d3b74d1a1240" alt="Ver Video Exposición" />
  </a>
</p>
<p align="center">
  <i>▶️ Haz clic en las imágenes para reproducir los videos en Google Drive.</i>
</p>

# 🎺 FestivalTrack — Plataforma Multiplataforma del Festival José Alfredo Jiménez

> **FestivalTrack** es un ecosistema multiplataforma integral diseñado para la gestión, promoción, compra de boletos digitales, consulta cultural y transmisión en vivo en tiempo real del **Festival José Alfredo Jiménez** en Dolores Hidalgo, Cuna de la Independencia Nacional, Guanajuato.

---

## 🔎 Para revisar el proyecto

| Qué | Dónde |
| :--- | :--- |
| **Versión a revisar** | Rama `main` y la Release más reciente ([Releases](../../releases)). El trabajo en curso está en `develop` |
| Seguridad y manejo de secretos | [SECURITY.md](./SECURITY.md) |
| Servicios en la nube y APIs de terceros | [APIs.md](./APIs.md) |
| Pruebas de seguridad e integración (cómo correrlas y resultados) | [docs/pruebas/seguridad.md](./docs/pruebas/seguridad.md) |
| Evidencias de las mejoras de seguridad | [evidencias/seguridad](./evidencias/seguridad/README.md) |
| Proceso Scrum (sprints, dailies, burndown) | [docs/scrum](./docs/scrum/README.md) |
| CI | Pestaña **Actions**: `Backend CI`, `Android CI`, `Web CI` |

### Estructura del repositorio

| Carpeta | Contenido |
| :--- | :--- |
| `app/` | App móvil Android (Kotlin + Compose), incluido el modo automóvil (`auto/`) y la realidad aumentada |
| `tv/` | App para Android TV (programa, transmisión en vivo) |
| `wear/` | App para Wear OS (próximos eventos, rutas con OSRM) |
| `shared/` | Librería común de Android: cliente REST (`data/remote`), base local Room y modelos |
| `festivaltrack-backend/` | API REST en NestJS + Prisma (integración con Neon y la API de Claude) |
| `festivaltrack-web/` | Portal web en React + Vite |
| `docs/`, `evidencias/` | Documentación, pruebas, Scrum y capturas |

### Requisitos

| Herramienta | Versión |
| :--- | :--- |
| Android Studio | Ladybug o superior, con JDK 21 |
| Android SDK | compileSdk 35, minSdk 30 (AGP 8.7.3) |
| Node.js | 20 LTS o superior (el CI usa 20) |
| PostgreSQL | Una base en Neon (o PostgreSQL 15+ local) |

### Inicio rápido

```bash
# 1. Backend
cd festivaltrack-backend
cp .env.example .env          # llena los valores (ver SECURITY.md); nunca subas el .env
npm ci
npx prisma generate
npx prisma migrate deploy
npm run seed                  # crea el admin con SEED_ADMIN_EMAIL / SEED_ADMIN_PASSWORD
npm run start:dev             # http://localhost:3001/api/v1

# 2. Pruebas del backend (no necesitan base de datos)
npx jest --ci

# 3. App Android: abre la carpeta raíz en Android Studio y ejecuta el módulo "app".
#    En el emulador se conecta sola a 10.0.2.2:3001. Para el backend de Railway:
./gradlew :app:assembleDebug -PfestivaltrackApiUrl=https://<tu-servicio>.up.railway.app/api/v1/

# 4. Compra de boletos desde la TV: el QR de la TV abre la web en el celular.
#    Levanta la web visible en la red y dile a la app dónde está:
cd festivaltrack-web && npm run dev -- --host          # http://<IP de tu PC>:5173
#    En local.properties:  festivaltrack.webUrl=http://<IP de tu PC>:5173
#    (o -PfestivaltrackWebUrl=https://<web publicada>). Sin configurar usa festivaltrack.deviceHost:5173,
#    salvo que la API sea la de Render: entonces usa https://festivaltrack-web.onrender.com.
#    TV contra Render:  ./gradlew :tv:assembleDebug -PfestivaltrackApiUrl=https://festivaltrack-backend.onrender.com/api/v1
#    El backend debe aceptar ese origen: FRONTEND_URL=http://<IP de tu PC>:5173 en su .env.
```

**Variables de entorno:** la lista completa (cuáles son públicas y cuáles secretas) está en [SECURITY.md § 2](./SECURITY.md#2-inventario-de-secretos). El repositorio solo incluye `.env.example` con valores ficticios.

---

## 📌 Resumen General del Sistema

La solución permite conectar a organizadores, visitantes presenciales, espectadores remotos y usuarios de Smart TV / Wearables mediante una arquitectura desacoplada y sincronizada en tiempo real.

```
                                  ┌─────────────────────────────┐
                                  │      PORTAL WEB ADMIN/USER  │
                                  │    (React + Vite + TS)      │
                                  └──────────────┬──────────────┘
                                                 │
                                                 │ HTTP / REST (3001)
                                                 ▼
┌─────────────────────────┐       ┌─────────────────────────────┐       ┌─────────────────────────┐
│     APLICACIÓN MÓVIL    │       │       BACKEND CENTRAL       │       │    APLICACIÓN SMART TV  │
│  (Android / Kotlin UI)  │◄─────►│    (NestJS + Prisma ORM)    │◄─────►│   (Android TV / Compose)│
│  - Usuarios & Admins    │ REST  │     PostgreSQL en Neon      │ REST  │  - Transmisión RTSP     │
└────────────┬────────────┘       └─────────────────────────────┘       └─────────────────────────┘
             │                                                                       ▲
             │                       RTSP Stream (Puerto 1935)                       │
             └───────────────────────────────────────────────────────────────────────┘
```

---

## 📱 Módulos del Sistema

| Módulo | Tipo | Descripción General | Documentación y Paso a Paso |
| :--- | :--- | :--- | :--- |
| **[`app/`](./app/README.md)** | Móvil (Android) | Aplicación nativa para usuarios (boletos, mapa, audio, live stream) y administradores (cámara RTSP, escáner QR, CRUD de eventos). | [📄 Guía Completa y Código `app`](./app/README.md) |
| **[`tv/`](./tv/README.md)** | Smart TV (Android TV) | Experiencia en pantalla grande con reproducción de stream RTSP, chat comunitario con control remoto (D-Pad) y galerías. | [📄 Guía Completa y Código `tv`](./tv/README.md) |
| **[`wear/`](./wear/README.md)** | Wearable (WearOS) | Aplicación para reloj inteligente optimizada para pantallas circulares con agenda y notificaciones del festival. | [📄 Guía Completa y Código `wear`](./wear/README.md) |
| **[`shared/`](./shared/README.md)** | Librería Kotlin | Capa de datos compartida entre Android (Retrofit API, DTOs, Room Database, Repositorio Offline-First). | [📄 Guía Completa y Código `shared`](./shared/README.md) |
| **[`festivaltrack-backend/`](./festivaltrack-backend/README.md)** | Backend REST | API REST desarrollada en NestJS con Prisma ORM, autenticación JWT con bcrypt y base de datos PostgreSQL en la nube (Neon). | [📄 Guía Completa y Código `backend`](./festivaltrack-backend/README.md) |
| **[`festivaltrack-web/`](./festivaltrack-web/README.md)** | Portal Web (React) | Aplicación web interactiva para exploración de catálogo, compra en línea de boletos, visualización del directo y administración. | [📄 Guía Completa y Código `web`](./festivaltrack-web/README.md) |

---

## 🖥️ Pantallas y Vistas Principales del Sistema

### 1. Aplicación Móvil (`app/`)
- **`LoginScreen` & `RegisterScreen`**: Autenticación segura basada en JWT. Distingue automáticamente entre roles `USER` y `ADMIN`.
- **`DashboardScreen`**: Portada principal con banner del monumento en Dolores Hidalgo, próximos eventos, reproductor de audio e información cultural.
- **`TicketsScreen` & `CheckoutScreen`**: Selección de categoría (*General, VIP*), cálculo de total en MXN, formulario con encriptación SSL simulada y emisión de boleto digital con código QR.
- **`TicketSuccessScreen`**: Confirmación visual de compra exitosa con QR almacenable.
- **`UserLiveStreamScreen`**: Reproducción de la señal en vivo en tiempo real con chat interactivo.
- **`AdminLiveStreamScreen`**: Panel donde el administrador usa la cámara física del smartphone para transmitir video en formato RTSP en el puerto `1935`.
- **`AdminScannerScreen`**: Escáner de cámara para validar códigos QR en el acceso del recinto y prevenir reutilización.
- **`AdminManageScreen` & `AdminCreateEventScreen`**: CRUD completo para publicar, actualizar o cancelar eventos en la agenda.
- **`ArScannerScreen` & `ArHistoryScreen`**: Reconocimiento de sitios históricos con la cámara (CameraX): la foto se identifica en el backend y se muestra la tarjeta del sitio con descripción, galería y audio; incluye el historial de sitios visitados.
- **`GalleryScreen`**: Galería interactiva como foro de la comunidad: publicar experiencias y fotos, me gusta, comentarios, filtros y vista en mosaico.
- **`ElegirDestinoScreen`**: Pantalla 7 del modo automóvil: escenarios y sitios con distancia y tiempo estimado; **Navegar** envía la ruta al auto.

### 1.1 Modo automóvil (Android Auto, `app/.../auto/`)
- **Pantalla 8 · `NavegacionAutoScreen`**: destino, distancia, tiempo restante, lectura por voz y **Iniciar navegación** hacia Google Maps / Waze en el auto.
- **Pantalla 9 · `AlertaSalidaScreen`**: próximos eventos con "Sal ya" / "Sal en X min", leído por voz.
- **Pantalla 10 · `InicioAutoScreen`**: Home del auto con audio en curso, ruta activa y resumen AR del día.
- Se prueba con el **Desktop Head Unit**; pasos en [app/README.md](./app/README.md#modo-automóvil-android-auto).

### 2. Aplicación Smart TV (`tv/`)
- **`TvMainScreen`**: Inicio con el próximo concierto (o la transmisión en curso) y carrusel de conciertos, cada uno con su imagen.
- **`TvLiveStreamScreen`**: Pantalla dividida (68% reproductor ExoPlayer RTSP + 32% chat del concierto con refresco cada 3 segundos).
- **`TvScheduleScreen`, `TvBiografiaScreen`, `TvMapaScreen`, `TvGalleryScreen`, `TvComunidadScreen`, `TvBoletosScreen`**: Programación, biografía y música, mapa de sedes con QR de la ruta, galería, comunidad y boletos con QR.
- **`TvLoginScreen` & `TvSettingsScreen`**: Inicio de sesión **con el celular** (la TV muestra un código y un QR; se confirma en la web `/vincular-tv` o en la app, Perfil → Vincular TV), con correo y contraseña o como invitado; la sesión se guarda cifrada. Ajustes con el servidor, la transmisión y la cuenta.
- Compra de boletos y registro con **QR** que abre la web en el celular. Detalle de cada pantalla y su código en [tv/README.md](./tv/README.md).

### 3. Portal Web (`festivaltrack-web/`)
- **`Home.tsx`**: Portada responsive con Hero animado, tarjetas de eventos en vivo y barra lateral de chat público en tiempo real.
- **`Events.tsx`**: Catálogo filtrable de todos los conciertos y serenatas.
- **`Checkout.tsx` & `MyTickets.tsx`**: Proceso de compra web e historial de boletos adquiridos guardados en la cuenta del usuario.
- **`MapRoute.tsx`**: Mapa geográfico e interactivo con la ubicación de escenarios en Dolores Hidalgo.

---

## 👥 Credenciales de Prueba por Defecto

| Rol | Correo Electrónico | Contraseña | Permisos y Acceso |
| :--- | :--- | :--- | :--- |
| **Administrador** | El definido en `SEED_ADMIN_EMAIL` (por defecto `admin@festivaltrack.test`) | La que pongas en `SEED_ADMIN_PASSWORD` de tu `.env` local (no se publica) | Emisión de streaming por cámara, escaneo QR, CRUD de eventos, gestión total. |
| **Usuario Espectador** | *(Cualquier nuevo registro)* | *(Elegida por el usuario)* | Compra de entradas, chat comunitario, reproductor musical y transmisión. |

> 🔐 El repositorio no publica contraseñas. La cuenta de administrador la crea `npm run seed` con los valores de tu `.env` local. Las reglas de manejo de secretos están en [SECURITY.md](./SECURITY.md).

---

## 🛠️ Tecnologías y Stack Técnico Global

- **Android Móvil / TV / Wear**: Kotlin, Jetpack Compose (MVVM con ViewModel y StateFlow), Compose TV, ExoPlayer (Media3 RTSP), Retrofit 2, Room DB, Accompanist Permissions, OSMDroid.
- **Realidad aumentada**: CameraX en la app; reconocimiento visual con IA en el backend detrás de la interfaz `ReconocedorVisual`.
- **Android Auto**: Car App Library (`androidx.car.app`) con plantillas `ListTemplate` y `PaneTemplate`; Text-to-Speech para los avisos.
- **Backend API**: Node.js, NestJS, TypeScript, Prisma ORM, Passport JWT, Bcrypt.
- **Base de Datos**: PostgreSQL Serverless (Neon Cloud Database).
- **Web App**: React 19, Vite, TypeScript, Dark Gold Design System CSS3.
- **Protocolo de Video Streaming**: RTSP (Real-Time Streaming Protocol) en puerto `1935`.
- **CI y Scrum**: GitHub Actions (Backend CI, Android CI y burndown diario); evidencias de los sprints en [`docs/scrum/`](./docs/scrum/README.md).

---

## 🚀 Guías de Instalación y Ejecución Paso a Paso

Para desplegar y ejecutar cada módulo paso a paso con su código documentado, consulta su documento correspondiente:

1. [📄 Guía Paso a Paso Backend NestJS + PostgreSQL](./festivaltrack-backend/README.md)
2. [📄 Guía Paso a Paso App Móvil Android](./app/README.md)
3. [📄 Guía Paso a Paso App Smart TV Android](./tv/README.md)
4. [📄 Guía Paso a Paso Portal Web React](./festivaltrack-web/README.md)
5. [📄 Guía Paso a Paso Librería Shared](./shared/README.md)
6. [📄 Guía Paso a Paso Módulo WearOS](./wear/README.md)

## Evidencia Modulo Móvil

<p align="center">
  <img width="22%" src="https://github.com/user-attachments/assets/397fcb0e-1236-46b4-99c5-cb054c3302cd" />&nbsp;&nbsp;
  <img width="22%" src="https://github.com/user-attachments/assets/c1efb6e5-76c3-423b-bc55-bcac175be64a" />&nbsp;&nbsp;
  <img width="22%" src="https://github.com/user-attachments/assets/4ddf2be9-a215-4a2b-b85a-ccb3d9764d3e" />&nbsp;&nbsp;
  <img width="22%" src="https://github.com/user-attachments/assets/65468143-07b2-4893-bec6-efdcc07fdb3c" />
  <br><br>
  <img width="22%" src="https://github.com/user-attachments/assets/4ad0b104-938d-4d5b-bfee-b1c558b7c3f9" />&nbsp;&nbsp;
  <img width="22%" src="https://github.com/user-attachments/assets/220addd5-7eea-4a5d-bd68-cf92fe373c78" />&nbsp;&nbsp;
  <img width="22%" src="https://github.com/user-attachments/assets/ee424e38-0866-4da7-8cce-f2c7b02d67fc" />&nbsp;&nbsp;
  <img width="22%" src="https://github.com/user-attachments/assets/b5b351e4-6153-4e5b-8091-50f604320275" />
  <br><br>
  <img width="22%" src="https://github.com/user-attachments/assets/caa75b59-616b-478c-834e-18db20ed40b3" />&nbsp;&nbsp;
  <img width="22%" src="https://github.com/user-attachments/assets/9c16d7c7-fb4e-4d58-b331-db464f5a4675" />&nbsp;&nbsp;
  <img width="22%" src="https://github.com/user-attachments/assets/dd97d986-2aa6-4139-91dc-552ed7c58a08" />&nbsp;&nbsp;
  <img width="22%" src="https://github.com/user-attachments/assets/b6351086-fdaa-4a28-b5fb-1e302afa21f7" />
  <br><br>
  <img width="22%" src="https://github.com/user-attachments/assets/f208c15e-ec54-4b35-84a9-5b0646f57032" />
</p>

## Evidencia Modulo Wearable

<p align="center">
  <img width="28%" src="https://github.com/user-attachments/assets/a921311b-74f2-4bda-945d-7e5931467a42" />&nbsp;&nbsp;
  <img width="28%" src="https://github.com/user-attachments/assets/38bcefcf-7db3-4744-830d-bd1fad621563" />&nbsp;&nbsp;
  <img width="28%" src="https://github.com/user-attachments/assets/0d3a0533-6899-4ef7-946b-b0383d1ad678" />
  <br><br>
  <img width="28%" src="https://github.com/user-attachments/assets/6afab30e-2cfc-4773-9d5e-8e54d4d0f4a5" />&nbsp;&nbsp;
  <img width="28%" src="https://github.com/user-attachments/assets/26b47a6c-cdef-4886-bdcf-e707ebe97b87" />
</p>

## Evidencia Modulo Smart TV

<p align="center">
  <img width="45%" src="https://github.com/user-attachments/assets/1ecb50ae-1741-4c3d-945a-8302fef61e8a" />&nbsp;&nbsp;
  <img width="45%" src="https://github.com/user-attachments/assets/164daac9-406e-4b8a-ba22-cdd9af7297a6" />
  <br><br>
  <img width="45%" src="https://github.com/user-attachments/assets/1e471c0a-14b2-45cf-ab0f-e7a90d997436" />&nbsp;&nbsp;
  <img width="45%" src="https://github.com/user-attachments/assets/e7cbca18-8abb-4776-bee5-bc79cefbe1b0" />
  <br><br>
  <img width="45%" src="https://github.com/user-attachments/assets/2d9834c5-eb9f-4d50-a3de-848d1a55036d" />&nbsp;&nbsp;
  <img width="45%" src="https://github.com/user-attachments/assets/abf56b3c-7e0c-4974-9ec2-30d360b8ee7d" />
</p>

## Cartas de Validación Firmadas por Docente y Cliente

<div align="center">
  <img width="49%" alt="Carta Docente" src="https://github.com/user-attachments/assets/b41fd886-47af-4654-a23e-3da182a2a29b" />
  <img width="49%" alt="Carta Cliente" src="https://github.com/user-attachments/assets/d35a5cca-0819-49d4-b265-08cf3c491a4e" />
</div>

### Carta de Validación y Aprobación del Beneficiario

Carta firmada por el beneficiario (Dirección de Archivo General, Municipio de Dolores Hidalgo) y el docente el 8 de diciembre de 2026. Dictamen: **aprobado**.

<p align="center">
  <img width="32%" alt="Carta del beneficiario, página 1" src="./evidencias/carta-beneficiario/pagina-1.jpg" />
  <img width="32%" alt="Carta del beneficiario, página 2" src="./evidencias/carta-beneficiario/pagina-2.jpg" />
  <img width="32%" alt="Carta del beneficiario, página 3" src="./evidencias/carta-beneficiario/pagina-3.jpg" />
</p>



