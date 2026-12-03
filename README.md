# MovePerú · App Cliente (Pasajero) — Caso 13 (Huancayo)

Aplicación Android nativa desarrollada en **Kotlin + Jetpack Compose + Material 3 + Room + Retrofit** bajo arquitectura **MVVM estricta**, conectada a la API REST en Node.js (Render + Neon PostgreSQL).

## Funcionalidades Completas (App Cliente)
- **Registro e Inicio de Sesión (`LoginScreen.kt` + `AuthRepository.kt`)**: Registro completo de nuevos pasajeros (`nombre`, `DNI`, `celular`, `usuario`, `contraseña`) con hash SHA-256 y sesión persistente Offline/Online.
- **Solicitud de Pedido / Viaje (`FormScreen.kt`)**: Validación origen distinto a destino (`RF-P01`), tarifa dinámica (`Económico` / `Confort`) y elección de pago (**QR Interoperable** o **Cuenta Banco Andino**).
- **Pago QR + Confirmación Bancaria (`DetailScreen.kt`)**: Código QR visual (`QrBancoAndinoBox`), generación de código de operación único (`BA-XXXXX`, `RN-01`) y diálogo obligatorio de confirmación de sobrecosto `> 15%` (`RN-02`).
- **Seguimiento en Vivo + Botón SOS (`DetailScreen.kt`)**: Actualización de ETA `ML-02` cada 5 s, enlace para compartir viaje y botón de emergencia **SOS de 3 segundos** (`RN-05`, reintento automático cada 15 s).

## Arquitectura MVVM
```mermaid
flowchart LR
    UI["Jetpack Compose Screens
(LoginScreen, FormScreen, DetailScreen)"] -->|Observa StateFlow| VM["ViewModels
(AuthViewModel, ViajeViewModel)"]
    VM -->|Corrutinas| REPO["Repositories
(AuthRepository, ViajeRepository)"]
    REPO -->|Offline-First| ROOM[("Room SQLite Local")]
    REPO -->|HTTPS JSON| API["API Node.js (Render + Neon)"]
```

## Capturas
![Flujo App Cliente Pasajero](docs/capturas/app_pasajero_flujo.png)
![Proyecto en Android Studio](docs/capturas/android_studio_mvvm.png)

## Cómo ejecutarlo (sin claves en el repositorio)
1. Clonar el repositorio y abrir la carpeta raíz en **Android Studio**.
2. Configurar la URL de tu API en `RetrofitClient.kt` o `build.gradle.kts` (`https://<tu-api-render>.onrender.com/api/` o `http://10.0.2.2:3000/api/` en local).
3. Ejecutar tests unitarios y compilar:
   ```bash
   ./gradlew :app-pasajero:testDebugUnitTest :app-pasajero:assembleDebug
   ```
