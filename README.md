# events

Microservicio por capas para reserva de entradas a eventos, con endpoints publicos y endpoints protegidos mediante AWS Cognito como OAuth2 Resource Server.

## Requisitos

- JDK 21
- Gradle wrapper incluido en el proyecto
- Postman para probar endpoints y generar evidencias

En esta maquina, el JDK 21 disponible esta en:

```powershell
C:\Users\Diego\.jdks\ms-21.0.11
```

Para ejecutar comandos desde PowerShell usando ese JDK:

```powershell
$env:JAVA_HOME='C:\Users\Diego\.jdks\ms-21.0.11'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
```

## Ejecutar tests

```powershell
.\gradlew.bat test
```

Los tests unitarios de services estan en:

```text
src/test/kotlin/com/pucetec/events/services/
```

## Ejecutar la aplicacion

```powershell
.\gradlew.bat bootRun
```

La API queda disponible en:

```text
http://localhost:8080
```

## Seguridad

La regla de seguridad es:

- Publico: `GET /api/events` y `GET /api/events/{id}`
- Privado: todo lo demas requiere `Authorization: Bearer <access_token>`

El `issuer-uri` configurado es el User Pool de prueba del homework:

```text
https://cognito-idp.us-east-1.amazonaws.com/us-east-1_yzwNALI2A
```

## Obtener token Cognito

Abrir en el navegador:

```text
https://us-east-1yzwnali2a.auth.us-east-1.amazoncognito.com/login?client_id=3gv2oqe4niko3s47srn1kitsk6&response_type=code&scope=email+openid+phone&redirect_uri=https%3A%2F%2Fd84l1y8p4kdic.cloudfront.net
```

Despues del login, copiar el valor de `code` desde la URL de redireccion:

```text
https://d84l1y8p4kdic.cloudfront.net/?code=...
```

Canjear ese code por tokens usando el request `Cognito - Exchange code for token` de la coleccion Postman.

Luego copiar el `access_token` en la variable `access_token` de la coleccion.

## Flujo recomendado en Postman

Importar:

```text
events.postman_collection.json
```

Ejecutar en este orden:

1. `Public - List events`, sin token. Debe responder `200`.
2. `Private - Create reservation without token should return 401`, sin token. Debe responder `401`.
3. Obtener token con Cognito.
4. Guardar el token en la variable `access_token`.
5. `Private - Create event`, con token. Debe responder `201`.
6. `Private - Create attendee`, con token. Debe responder `201`.
7. `Private - Create reservation`, con token. Debe responder `201`.

## Evidencias requeridas

Colocar las capturas finales en la carpeta:

```text
evidencias/
```

Capturas pedidas por el homework:

1. `GET /api/events` publico respondiendo `200` sin token.
2. `POST /api/reservations` privado sin token respondiendo `401 Unauthorized`.
3. `POST /api/reservations` privado con token valido respondiendo `200` o `201`.
4. Obtencion del token desde Cognito Hosted UI o respuesta de `/oauth2/token`.
5. Reporte de cobertura de IntelliJ mostrando `services` en `Line 100% / Branch 100%`.
