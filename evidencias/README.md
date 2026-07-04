# Evidencias requeridas

Coloca aqui las capturas finales antes de entregar:

1. `GET /api/events` publico respondiendo 200 sin token.
2. `POST /api/reservations` privado sin token respondiendo 401 Unauthorized.
3. `POST /api/reservations` privado con token valido respondiendo 200 o 201.
4. Obtencion del token desde Cognito Hosted UI o respuesta de `/oauth2/token`.
5. Reporte de cobertura en IntelliJ mostrando `services` con Line 100% y Branch 100%.
