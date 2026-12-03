# AGENTS.md — MovePerú S.A.C. · Caso 13 (Huancayo)

Eres un desarrollador Android/Multiplataforma con experiencia en Kotlin, Jetpack Compose, Flutter, Node.js, Neon PostgreSQL, Colab ML y Power BI.

## Arquitectura (obligatoria)
- MVVM estricto en Android (`:app-pasajero`, `:app-conductor`, `:app-central`):
  - `model` / `data/local` / `data/remote`: cálculos, entidades Room, DTOs y acceso API REST.
  - `viewmodel`: estado reactivo con `StateFlow` (`MutableStateFlow` + `update { it.copy(...) }`).
  - `ui/screens`: pantallas en Jetpack Compose sin lógica de negocio (solo observan con `collectAsStateWithLifecycle()`).
- Producción Cloud: las apps y el CRM Web se comunican con la API REST (Node.js / Render o `api/server.py`) y nunca exponen credenciales en el repositorio.
- Desarrollo de BD: usar rama `dev` en Neon (`dev_moveperu`) vía Neon MCP antes de aplicar cambios en `main`.

## Estilo
- Nombres de variables, clases de dominio y comentarios en español.
- Comentarios breves explicando el qué y el porqué (especialmente en reglas `RN-01` a `RN-08`).

## Reglas de trabajo
- Antes de editar, muestra el plan y los archivos que vas a tocar.
- Después de cada cambio: compila y ejecuta los tests unitarios (`./gradlew test`).
- No cambies `applicationId`, `versionCode`, Bundle IDs ni la firma de release.
- No agregues dependencias sin preguntar.
- Revisa `.aiexclude` antes de leer archivos sensibles.

## Valores de control (no deben cambiar)
- Tarifa viaje `MV-88120`: S/ 14.50 → Comisión MovePerú 20% = `S/ 2.90` | Neto Conductor 80% = `S/ 11.60` (`RN-03`).
- Sobrecosto `RN-02`: si `(tarifaFinal - tarifaEstimada) / tarifaEstimada > 0.15` (15%), exigir confirmación explícita del pasajero.
- Simulador `ML-04` (8 min espera, 1 conductor libre, S/ 16.50, lluvia intensa, 2 cancelaciones previas) → probabilidad = `62.7%` (`> 60%`, ALTO RIESGO).
- Anomalía `ML-03` (`MV-88120`, desvío `1.8 km > 1.5 km`, detenido `4 min > 3 min`) → puntaje Isolation Forest = `0.91`.
- Liquidación nocturna `RN-04` (corte `23:00`): `S/ 195.00` bruto → `S/ 39.00` comisión (20%) → `S/ 156.00` neto (`BA-50990`).
- Crédito vehicular Banco Andino (`CR-0063`): `S/ 3,900.00/mes`, `1,920 viajes`, autorización explícita `RN-07` y Ley N° 29733 `RN-08`.
