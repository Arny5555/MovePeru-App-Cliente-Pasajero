# Journey 1: MovePerú · Pasajero — Solicitud de Viaje, Sobrecosto RN-02 y Alerta SOS

1. Abre la app **MovePerú · Pasajero** y espera la pantalla de inicio.
2. Inicia sesión con usuario `lucia` y contraseña `1234` (o verifica acceso rápido).
3. En la pantalla de Solicitar Viaje, selecciona origen `Plaza Constitución, Huancayo Centro`.
4. Selecciona destino `Ciudad Universitaria UNCP, El Tambo`.
5. Selecciona vehículo `Económico` y método de pago `Cuenta Banco Andino (****2284)`.
6. Toca `Solicitar Viaje`.
7. En la pantalla de pago, prueba cobrar un monto con incremento `> 15%` sobre la tarifa estimada.
8. En el diálogo de sobrecosto **RN-02**, toca `Confirmar cargo en Banco Andino`.
9. Mantén presionado el botón **SOS** durante `3 segundos`.

# Verificar
- Se impide solicitar viaje si `origen == destino`.
- El cobro `> 15%` exige confirmación explícita (`RN-02`) antes de generar el código `BA-XXXXX` (`RN-01`).
- La alerta SOS se envía en `< 5 s` (`RNF-01`) y aparece inmediatamente en **Central de Flota** y **Neon Cloud**.
