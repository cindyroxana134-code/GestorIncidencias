 Gestor de Incidencias lo<img width="720" height="1600" alt="87c89891-aada-49b4-bf5b-c96772db8e18" src="https://github.com/user-attachments/assets/9c5b98f4-222e-4a04-9727-8d16aed7e2a6" />
<img width="720" height="1600" alt="bde97d9d-4cfa-4473-acef-05c51d4d9a92" src="https://github.com/user-attachments/assets/1696f4f2-e256-4a00-ac9b-7a5bfa84fbd2" />
<img width="720" height="1600" alt="67ce07ea-6214-4719-9467-de9e5957844f" src="https://github.com/user-attachments/assets/e4d4086f-afb8-4912-a1a8-648c5a5535b6" />


Aplicación móvil Android conectada a una API REST desarrollada en ASP.NET Core con C# y SQL Server.

 Arquitectura

La solución está organizada en cuatro capas:

- Dominio: entidades y reglas principales del negocio.
- Aplicación:servicios y validaciones.
- Infraestructura: acceso a datos y persistencia.
- Presentación: API REST, controladores y autenticación.

La aplicación Android utiliza Kotlin, Jetpack Compose y Retrofit.

 Requisitos

- .NET SDK 10.
- SQL Server.
- Android Studio.
- Un dispositivo Android o emulador.

 Configuración de la base de datos

Crear una base de datos llamada `GestorIncidenciasDB` en SQL Server.

Configurar la cadena de conexión local mediante la configuración de usuario de .NET. No publicar contraseñas ni claves secretas en GitHub.

Ejecutar la API

Desde la carpeta raíz del proyecto:

```
dotnet restore
dotnet run --project GestorIncidencias.API -- --urls "http://0.0.0.0:5231"
```

La documentación Swagger estará disponible en:

`http://localhost:5231/swagger`

Usuario de prueba

- Correo: `demo@gestor.com`
- Contraseña: `Prueba2026!`

La aplicación crea el usuario de demostración mediante la inicialización de la base de datos, utilizando la configuración local.

## Ejecutar Android

1. Abrir la carpeta `Android` desde Android Studio.
2. Esperar a que Gradle termine la sincronización.
3. Conectar un dispositivo Android o iniciar un emulador.
4. Ejecutar la aplicación.

Para conectar un dispositivo físico por USB mientras la API se ejecuta en la computadora, configurar el reenvío del puerto:

```
adb reverse tcp:5231 tcp:5231
```

La URL configurada en Android es:

`http://127.0.0.1:5231/`

Funcionalidades

- Inicio de sesión con JWT.
- Listado de incidencias.
- Creación de incidencias.
- Edición de incidencias.
- Cambio de estado entre `Abierta` y `Resuelta`.
- Eliminación con confirmación.
- Validación de campos.
- Protección de operaciones mediante token.

Endpoints principales

| Método | Endpoint                       | Función                  |
| ------ | ------------------------------ | ------------------------ |
| POST   | `/api/Auth/login`              | Iniciar sesión           |
| GET    | `/api/Incidencias`             | Listar incidencias       |
| GET    | `/api/Incidencias/{id}`        | Consultar una incidencia |
| POST   | `/api/Incidencias`             | Crear incidencia         |
| PUT    | `/api/Incidencias/{id}`        | Actualizar incidencia    |
| PATCH  | `/api/Incidencias/{id}/estado` | Cambiar estado           |
| DELETE | `/api/Incidencias/{id}`        | Eliminar incidencia      |

Las operaciones protegidas requieren el encabezado:

`Authorization: Bearer {token}`

Pruebas

1. Iniciar la API.
2. Iniciar sesión desde Android con el usuario de prueba.
3. Consultar el listado.
4. Crear una incidencia.
5. Editar su título o descripción.
6. Cambiar su estado.
7. Eliminarla y confirmar la operación.
8. Probar un endpoint protegido sin token y verificar que responde `401 Unauthorized`.

 JWT y OAuth 2.0

JWT (JSON Web Token) es un formato de token que permite transmitir información de autenticación y autorización. En este proyecto se utiliza para proteger los endpoints de la API.

OAuth 2.0 es un protocolo de autorización que permite conceder acceso limitado a recursos sin compartir directamente las credenciales del usuario. JWT puede utilizarse como formato de token dentro de sistemas que implementan OAuth 2.0.

Seguridad

Las claves JWT, contraseñas y cadenas de conexión deben configurarse localmente y no deben incluirse en el repositorio público.

Autor

Proyecto académico: Gestor de Incidencias.

