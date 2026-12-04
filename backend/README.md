# RetroGaming Haven API — Spring Boot

API REST de la tienda de videojuegos: catálogo, categorías, usuarios, pedidos y autenticación JWT con roles.

## Ejecutar

Requisitos: **Java 17+** y **Maven 3.9+**.

```bash
# Windows (PowerShell)
$env:JWT_SECRET="una-cadena-aleatoria-de-al-menos-32-caracteres"
$env:ADMIN_PASSWORD="ClaveAdmin123"
mvn spring-boot:run
```

| Recurso | URL |
|---|---|
| API | http://localhost:8080/api |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| Consola H2 | http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./data/retrogaming`, usuario `sa`, sin clave) |

- `ADMIN_PASSWORD` (mín. 8 caracteres) solo se usa al crear la cuenta `admin` en el **primer arranque**.
- `FRONTEND_ORIGIN` (por defecto `http://localhost:5173`) es el único origen aceptado por CORS.
- En HTTPS usar `COOKIE_SECURE=true`. Desactivar la consola H2 fuera de desarrollo con `H2_CONSOLE=false`.
- Pruebas de integración (H2 en memoria): `mvn test`. Empaquetar: `mvn package`.
- No subir `data/` ni `target/` (ya están en `.gitignore`).

## Arquitectura en capas

```
cl.retrogaming.haven
├── controller/   Endpoints REST + documentación Swagger (@Tag, @Operation). Sin lógica de negocio.
├── service/      Reglas de negocio y transacciones (@Transactional).
├── repository/   Acceso a datos con Spring Data JPA.
├── model/        Entidades JPA = tablas de la base de datos.
├── dto/          Objetos que viajan en JSON (nunca se expone una entidad ni un hash de contraseña).
├── config/       Seguridad (JWT, CORS, roles), Swagger y datos iniciales.
└── exception/    Errores en formato estándar RFC 7807 con mensaje "detail" en español.
```

## Modelo de datos

```
categorias 1 ──< productos >── producto_plataformas
                     │
usuarios 1 ──< ordenes 1 ──< detalle_orden >── 1 productos
```

| Tabla | Contenido |
|---|---|
| `categorias` | Géneros (id, nombre único, slug, descripción, imagen) |
| `productos` | Videojuegos: precio, precio normal, stock, stock crítico, disponibilidad, año, rating… FK `categoria_id` |
| `producto_plataformas` | Plataformas de cada juego (PC, Switch…) |
| `usuarios` | Cuentas: username y correo únicos, `password_hash` BCrypt, `rol` (ADMIN/VENDEDOR/CLIENTE), `token_version` |
| `ordenes` | Pedido: FK `usuario_id`, datos del cliente, dirección, tipo de entrega, subtotal, despacho, total, pago |
| `detalle_orden` | Líneas del pedido: FK `orden_id` y `producto_id`, cantidad, precio unitario y subtotal al momento de la compra |

## Reglas de negocio principales

- **Pedido** (`OrdenService.crear`): en una sola transacción bloquea cada producto, valida la cantidad (1..stock, juegos gratis máx. 1), descuenta stock, toma el **precio real de la base de datos** (ignora el del navegador) y calcula subtotal + despacho ($2.990) = total. Si una línea falla no se descuenta nada. Reenviar el mismo id no duplica el pedido. Sin JWT el pedido queda como **invitado** (`usuario_id` nulo).
- **Categorías**: nombre único; no se elimina una categoría con productos.
- **Productos**: no se elimina un producto que ya aparece en pedidos (integridad de las boletas).
- **Usuarios**: correo y usuario únicos, contraseña ≥ 8; siempre debe quedar al menos un administrador; el registro público siempre crea rol cliente.

## Seguridad

- Login → JWT de acceso HS256 (15 min, solo en memoria del navegador) + refresh (7 días) en cookie `HttpOnly`, `SameSite=Strict`, ruta `/api/auth`.
- `/api/auth/refresh` **rota** el refresh: el anterior queda inválido. Logout y cambio de contraseña suben `token_version` y revocan todos los tokens.
- El rol se consulta en la base de datos en cada petición: un cambio de rol aplica de inmediato.
- Permisos: lectura de catálogo pública; escritura de catálogo y `/api/users` solo ADMIN; crear pedido y consultar su boleta por id son públicos (compra como invitado); listar pedidos y el perfil requieren sesión (el cliente solo ve sus pedidos).

Contrato, permisos y flujo detallado: [`../docs/INTEGRACION_API.md`](../docs/INTEGRACION_API.md).
