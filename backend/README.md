# API REST — Pastelería Mil Sabores

Backend con **Spring Boot 4.1**, **Spring Data JPA (Hibernate)** y base de datos **H2**.
Incluye CRUD de **clientes**, **productos** y **pedidos**, autenticación con **JWT**
(Spring Security) y documentación interactiva con **Swagger UI**.

## Requisitos

- JDK 17 o superior
- Maven 3.9 o superior (o abrir la carpeta en IntelliJ / VS Code / Eclipse)

No hay que instalar ninguna base de datos: H2 viene incluida.

## Ejecutar

```bash
cd backend
mvn spring-boot:run
```

- API: http://localhost:8080/api
- **Swagger UI** (probar y leer la documentación): http://localhost:8080/swagger-ui.html
- Especificación OpenAPI (JSON): http://localhost:8080/v3/api-docs
- Consola de la base de datos: http://localhost:8080/h2-console

Para entrar a la consola de H2 usa:

| Campo | Valor |
|---|---|
| JDBC URL | `jdbc:h2:file:./data/pasteleria` |
| User Name | `sa` |
| Password | *(vacío)* |

> La consola está pensada solo para desarrollo. Si cambias la carpeta desde donde ejecutas
> la aplicación, la ruta `./data` cambia con ella.

### Dónde se guardan los datos

Con `jdbc:h2:file:./data/pasteleria` los datos quedan en la carpeta `data/` (archivo
`pasteleria.mv.db`) y **se conservan al reiniciar**. Para empezar de cero, detén la
aplicación y borra la carpeta `data/`.

Si prefieres que los datos se pierdan al apagar, en `application.properties` cambia la URL por:

```properties
spring.datasource.url=jdbc:h2:mem:pasteleria;DB_CLOSE_DELAY=-1
```

### Datos iniciales

Al arrancar con las tablas vacías se cargan los **16 productos** del catálogo y las
**4 cuentas** de prueba del frontend. Con una base nueva, los ids quedan así:

| Clientes | id | Productos | id |
|---|---|---|---|
| admin@gmail.com (ADMINISTRADOR) | 1 | TC001 … TC002 | 1 – 2 |
| cliente@gmail.com | 2 | TT001 … TT002 | 3 – 4 |
| alumno@duoc.cl (descuento DUOC) | 3 | PI001 … PI002 | 5 – 6 |
| mayor@gmail.com (descuento FELICES50) | 4 | PSA001 … PSA002 | 7 – 8 |
| | | PT001 … PT002 | 9 – 10 |
| | | PG001 … PG002 | 11 – 12 |
| | | PV001 … PV002 | 13 – 14 |
| | | TE001 … TE002 | 15 – 16 |

## Endpoints

### Autenticación · `/api/auth`

| Método | Ruta | Qué hace |
|---|---|---|
| POST | `/api/auth/login` | Comprueba correo y contraseña. Devuelve el **token JWT** y los datos del cliente (200), o error 401 |
| POST | `/api/auth/registro` | Crea una cuenta como **CLIENTE** y devuelve el token (201). Siempre se crea como CLIENTE, aunque se envíe otro tipo |

```json
{ "correo": "alumno@duoc.cl", "password": "duoc1" }
```

Respuesta (200):

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9....",
  "tipoToken": "Bearer",
  "expiraEnSegundos": 7200,
  "id": 3,
  "nombre": "Daniela",
  "correo": "alumno@duoc.cl",
  "tipoUsuario": "CLIENTE"
}
```

(La respuesta incluye además `run`, `apellidos`, `fechaNacimiento`, `region`, `comuna` y `direccion`.)

## Seguridad con JWT

1. El cliente inicia sesión en `/api/auth/login` y recibe un **token** firmado con HMAC-SHA256.
2. En cada petición protegida envía la cabecera `Authorization: Bearer <token>`.
3. El servidor verifica la firma, el emisor y la fecha de expiración. Si algo falla responde **401**.
   Si el token es válido pero el rol no alcanza, responde **403**.

El token lleva el correo (`sub`), el id del cliente (`uid`) y su tipo de usuario (`rol`). Nunca
lleva la contraseña. **No hay sesiones en el servidor** (es *stateless*): para "cerrar sesión" basta
con que el frontend borre el token.

### Quién puede hacer qué

| Recurso | Sin token | CLIENTE | VENDEDOR | ADMINISTRADOR |
|---|:-:|:-:|:-:|:-:|
| Login, registro, Swagger | ✅ | ✅ | ✅ | ✅ |
| Ver productos (`GET /api/productos/**`) | ✅ | ✅ | ✅ | ✅ |
| Crear / editar / eliminar productos | ❌ | ❌ | ❌ | ✅ |
| Listar, crear, editar y eliminar clientes | ❌ | ❌ | ❌ | ✅ |
| Ver un cliente (`GET /api/clientes/{id}`) | ❌ | solo el suyo | ❌ | ✅ |
| Crear un pedido | ❌ | solo a su nombre | ✅ | ✅ |
| Ver pedidos | ❌ | solo los suyos | todos | todos |
| Cambiar el estado de un pedido | ❌ | ❌ | ✅ | ✅ |
| Eliminar un pedido | ❌ | ❌ | ❌ | ✅ |

### Configuración

En `application.properties`:

| Propiedad | Para qué sirve |
|---|---|
| `app.jwt.secret` | Clave con la que se firman los tokens (**mínimo 32 caracteres**). Se lee de la variable de entorno `JWT_SECRET` |
| `app.jwt.emisor` | Nombre del emisor que se escribe y se exige en el token |
| `app.jwt.expiracion-minutos` | Cuánto dura un token (por defecto 120) |

> El valor por defecto de `app.jwt.secret` es **solo para desarrollo**. En un servidor real hay que
> definir `JWT_SECRET` con una clave larga y secreta, y no subirla a GitHub.
> Si se cambia la clave, todos los tokens emitidos antes dejan de ser válidos.

### Probar con Swagger UI

1. Abre http://localhost:8080/swagger-ui.html
2. En **Autenticación → POST /api/auth/login** pulsa *Try it out* y *Execute* (por ejemplo con
   `admin@gmail.com` / `admin1`).
3. Copia el valor de `token` de la respuesta.
4. Pulsa el botón **Authorize** (arriba a la derecha), pega el token **sin** la palabra `Bearer` y confirma.
5. Los endpoints con candado ya se pueden probar. Si el token vence, repite desde el paso 2.

### Clientes · `/api/clientes`

| Método | Ruta | Qué hace |
|---|---|---|
| GET | `/api/clientes` | Lista todos |
| GET | `/api/clientes/{id}` | Obtiene uno |
| POST | `/api/clientes` | Crea (201) |
| PUT | `/api/clientes/{id}` | Actualiza |
| DELETE | `/api/clientes/{id}` | Elimina (204) |

### Productos · `/api/productos`

| Método | Ruta | Qué hace |
|---|---|---|
| GET | `/api/productos` | Lista todos |
| GET | `/api/productos?categoria=Productos Veganos` | Filtra por categoría |
| GET | `/api/productos/{id}` | Obtiene uno por id |
| GET | `/api/productos/codigo/{codigo}` | Obtiene uno por código (ej. `TC001`) |
| POST | `/api/productos` | Crea (201) |
| PUT | `/api/productos/{id}` | Actualiza |
| DELETE | `/api/productos/{id}` | Elimina (204) |

### Pedidos · `/api/pedidos`

| Método | Ruta | Qué hace |
|---|---|---|
| GET | `/api/pedidos` | Lista todos (más recientes primero) |
| GET | `/api/pedidos?clienteId=3` | Pedidos de un cliente |
| GET | `/api/pedidos/{id}` | Obtiene uno |
| POST | `/api/pedidos` | Crea (201) |
| PUT | `/api/pedidos/{id}/estado` | Cambia el estado |
| DELETE | `/api/pedidos/{id}` | Elimina (204) |

En el archivo `api-ejemplos.http` hay una petición lista para cada endpoint (funciona con la
extensión *REST Client* de VS Code o con IntelliJ).

## Ejemplos

**Crear un pedido** — `POST /api/pedidos`

```json
{
  "clienteId": 3,
  "items": [
    { "productoId": 13, "cantidad": 1 }
  ]
}
```

Respuesta (201). El cliente 3 es estudiante DUOC, así que recibe 20 %:

```json
{
  "id": 1,
  "clienteId": 3,
  "clienteNombre": "Daniela Estudiante",
  "fecha": "2026-11-10T12:30:00",
  "estado": "PENDIENTE",
  "subtotal": 50000,
  "descuentoPorcentaje": 20,
  "montoDescuento": 10000,
  "total": 40000,
  "items": [
    { "productoId": 13, "codigo": "PV001", "nombre": "Torta Vegana de Chocolate",
      "cantidad": 1, "precioUnitario": 50000, "subtotal": 50000 }
  ]
}
```

**Cambiar el estado** — `PUT /api/pedidos/1/estado`

```json
{ "estado": "PAGADO" }
```

**Crear un cliente** — `POST /api/clientes`

```json
{
  "run": "12.345.678-5",
  "nombre": "Nora",
  "apellidos": "Prueba",
  "correo": "nora@gmail.com",
  "fechaNacimiento": "1995-04-10",
  "region": "Valparaíso",
  "comuna": "Quilpué",
  "direccion": "Calle 1 #123",
  "password": "abcd"
}
```

La contraseña se guarda cifrada con BCrypt y **nunca** se devuelve en las respuestas.

## Reglas de negocio

- **Stock:** no se puede pedir más unidades que las disponibles. Al crear el pedido el stock baja.
- **Descuentos:** FELICES50 da 50 % si el cliente tiene 50 años o más; DUOC da 20 % con correo
  `@duoc.cl` (no `@profesor.duoc.cl`). Si aplican ambos se usa el mayor, no se suman.
- **Estado del pedido:** `PENDIENTE → PAGADO → ENVIADO → ENTREGADO`. Solo avanza, o se cancela
  (`CANCELADO`). Un pedido entregado o cancelado ya no cambia.
- **Cancelar o eliminar** un pedido activo devuelve las unidades al stock.
- El precio de cada línea se guarda al comprar: si el producto cambia de precio, el pedido no se altera.
- **Duplicados:** no puede haber dos clientes con el mismo correo o RUN, ni dos productos con el mismo código.
- **Borrados protegidos:** no se elimina un cliente con pedidos ni un producto que aparece en pedidos.
- **Validaciones** iguales a las del frontend: RUN chileno con dígito verificador, correos
  `@duoc.cl`, `@profesor.duoc.cl` o `@gmail.com`, y contraseña de 4 a 10 caracteres.

## Errores

Todos los errores usan el mismo formato:

```json
{
  "timestamp": "2026-11-10T12:31:00",
  "status": 400,
  "mensaje": "Hay datos inválidos en la solicitud.",
  "errores": { "run": "Ingresa un RUN chileno válido, por ejemplo 12.345.678-5." }
}
```

| Código | Cuándo |
|---|---|
| 400 | Datos inválidos, JSON mal formado o un valor que no existe (por ejemplo un estado inventado) |
| 401 | Falta el token, está vencido o es inválido; o correo/contraseña incorrectos en el login |
| 403 | El token es válido pero el rol no tiene permiso (o el dato pertenece a otro cliente) |
| 404 | El registro no existe |
| 409 | Duplicado, stock insuficiente, cambio de estado no permitido o registro en uso |

## Estructura

```
src/main/java/cl/pasteleria/milsabores/
  model/        entidades JPA: Cliente, Producto, Pedido, DetallePedido
  repository/   acceso a datos (Spring Data genera las consultas)
  dto/          datos que entran y salen de la API (Request y Response)
  service/      reglas de negocio
  controller/   endpoints REST
  validation/   validador del RUN chileno
  exception/    errores y su conversión a JSON
  security/     JwtService (emite tokens), Seguridad (¿quién es?) y respuestas 401/403
  config/       SecurityConfig, JwtConfig, OpenApiConfig, CORS, contraseñas y datos iniciales
```

## Conectar con el frontend React

El CORS ya acepta `http://localhost:5173` (el puerto de Vite). Para cambiarlo, edita
`app.cors.origins` en `application.properties`.

El frontend guarda el token que entrega el login en `localStorage` (clave `token`) y lo envía en
la cabecera `Authorization` de cada petición (ver `src/api/http.ts` y `src/api/token.ts`). Si el
servidor responde 401, el frontend cierra la sesión y pide iniciar una nueva.

## Notas

- La consola de H2 y Swagger UI están abiertos para facilitar el desarrollo. En producción hay que
  desactivarlos (`spring.h2.console.enabled=false` y `springdoc.swagger-ui.enabled=false`).
- El token se guarda en `localStorage`, que es simple pero accesible desde JavaScript. Para una app
  real conviene evaluar cookies `HttpOnly` y tokens de refresco.
- `ddl-auto=update` es cómodo para desarrollar. En producción conviene usar migraciones (Flyway).
- Spring Boot 3.5 terminó su soporte gratuito en junio de 2026, por eso el proyecto usa la rama 4.x.
  En la 4.x el starter web se llama `spring-boot-starter-webmvc`.
