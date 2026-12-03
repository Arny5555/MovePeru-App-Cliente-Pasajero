// Top-level build file for MovePerú - Caso 13 (Arny Ruben Saravia Chavez)
// Incluye las 3 aplicaciones móviles del sistema:
// 1. :app-pasajero  -> App Pasajero (del parcial, ampliada con pagos QR/Banco Andino, seguimiento, compartir viaje y emergencia)
// 2. :app-conductor -> App Conductor (del parcial, ampliada con ganancias, liquidación nocturna, zonas de demanda ML-01, emergencia y crédito vehicular)
// 3. :app-central   -> App Central de Flota (nueva: mapa de flota en vivo, alertas de emergencia, viajes anómalos ML-03, liquidación diaria y tablero BI/ML-04)
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlinAndroid) apply false
    alias(libs.plugins.kotlin.compose) apply false
    id("com.google.devtools.ksp") version "2.3.6" apply false
}
