# RetroGaming Haven — Documento de integración y API (Evaluación Parcial 3)

**Versión:** 1.0 · **Fecha:** 03-12-2026 · **Equipo:** completar nombres antes de entregar.

## 1. Alcance y arquitectura

La tienda React/Vite (`http://localhost:5173`) consume la API REST Spring Boot (`http://localhost:8080/api`). Spring Data JPA persiste `CatalogRecord` (productos/categorías), `Account` (usuarios y contraseña BCrypt) y `ShopOrder` (pedidos) en H2 en archivo `backend/data/haven.mv.db`. Los registros de catálogo/pedido guardan el JSON del dominio y un identificador; las cuentas separan el perfil del hash y rol de autorización. Al primer arranque se crean diez categorías, veinte juegos y un administrador con contraseña suministrada mediante `ADMIN_PASSWORD`.

La vista llama a `RemoteStoreProvider`: al entrar obtiene productos y categorías en paralelo; después del login carga órdenes propias y, solo si es administrador, usuarios y todas las órdenes. Las mutaciones vuelven a consultar o actualizan el estado React tras la respuesta HTTP; los precios y el stock del pedido se recalculan **en el servidor**, dentro de una transacción con bloqueo de producto. El navegador conserva carrito y preferencias locales; las entidades de la tienda viven en H2. El pago sigue siendo una **simulación académica**: la app no cobra ni emite documento tributario.

## 2. Instalación

1. Instalar **Java 17+**, **Maven 3.9+**, **Node 20+** y npm.
2. Abrir terminal en `backend/` y definir variables de entorno `JWT_SECRET` (cadena aleatoria de al menos 32 bytes) y `ADMIN_PASSWORD` (mínimo 8 caracteres). En PowerShell: `$env:JWT_SECRET='valor-aleatorio-de-mas-de-32-bytes'; $env:ADMIN_PASSWORD='clave-elegida-por-el-equipo'`. No incluir claves reales en la entrega.
3. Ejecutar `mvn spring-boot:run`. El primer arranque crea la base en `backend/data/`; Swagger: `http://localhost:8080/swagger-ui/index.html`; OpenAPI: `http://localhost:8080/v3/api-docs`.
4. En otra terminal, abrir la raíz `tienda-react-template/`, ejecutar `npm ci` y `npm run dev`; abrir `http://localhost:5173`. La URL de la API se configura en `index.html` (`window.__HAVEN_API_URL__`); `FRONTEND_ORIGIN` debe coincidir con ese origen. Para HTTPS establecer `COOKIE_SECURE=true`.
5. Iniciar sesión como `admin` con la contraseña que se indicó en `ADMIN_PASSWORD`. El registro público siempre crea rol **cliente**.

**Repositorio frontend existente:** https://github.com/Articlesizz/RetroGaming-Haven (verificar que se hayan subido los cambios actuales). **Repositorio backend público:** pendiente de publicar por el equipo; código en `backend/`. No insertar un enlace inventado.

## 3. Contrato de endpoints

Base: `http://localhost:8080/api`. JSON en solicitudes/respuestas. Los errores devuelven 400 (validación), 401 (sesión ausente/inválida), 403 (rol insuficiente), 404 (no existe), 409 (conflicto) o 500 (servidor). Los endpoints protegidos requieren `Authorization: Bearer <accessToken>`; Swagger muestra las rutas reales del proyecto.

| Método y ruta | Función | Permiso | Éxito |
|---|---|---|---|
| POST `/auth/register` | Crear cuenta cliente | Público | 200 + sesión |
| POST `/auth/login` | Autenticar nombre de usuario/clave | Público | 200 + sesión |
| POST `/auth/refresh` | Renovar y rotar token mediante cookie | Cookie HttpOnly | 200 + sesión |
| POST `/auth/logout` | Revocar sesión | Usuario | 204 |
| GET/PUT `/auth/me` | Ver/actualizar perfil propio | Usuario | 200 |
| GET `/products`, `/products/{id}` | Listar/ver juegos | Público | 200 |
| POST/PUT/DELETE `/products`, `/products/{id}` | CRUD del catálogo | Admin | 201/200/204 |
| GET `/categories`, `/categories/{id}` | Listar/ver categorías | Público | 200 |
| POST/PUT/DELETE `/categories`, `/categories/{id}` | CRUD categorías; impide borrar categoría usada | Admin | 201/200/204 |
| GET/POST/PUT/DELETE `/users`, `/users/{id}` | CRUD usuarios; no borra último admin | Admin | 200/201/204 |
| GET `/orders`, `/orders/{id}` | Pedidos propios o todos para admin | Usuario | 200 |
| POST `/orders` | Crear pedido idempotente por ID; comprobar stock y recalcular total | Usuario | 201/200 |

**Ejemplos de carga:** `POST /auth/login` → `{"username":"admin","password":"<clave>"}`; devuelve `{"accessToken":"<JWT>","user":{"id":"u-admin","role":"admin",...}}` y cookie `haven_refresh`. `POST /products` → `{"nombre":"Juego X","categoryId":"cat-aventura","precio_nuevo":3000,"stock":5}`. `POST /orders` → `{"id":"identificador-unico","lines":[{"productId":"1","quantity":1}],"delivery":{"type":"retiro"}}`: los importes enviados desde el navegador nunca se aceptan como autoridad. Los IDs de productos/categorías nuevos los asigna el servidor.

## 4. Seguridad, sesión y permisos

- Las contraseñas son hashes BCrypt. JWT HS256 firmado con `JWT_SECRET`; acceso 15 minutos en memoria y renovación 7 días en cookie `HttpOnly`, `SameSite=Strict` (Secure en HTTPS). La renovación rota `tokenVersion` y revoca la anterior; logout y cambio de clave revocan tokens activos. Spring Security valida expiración, firma, tipo, versión y rol vigente en cada request.
- `RemoteSessionProvider` intenta renovar al cargar la página y muestra pantalla de espera antes de resolver rutas privadas. `RequireAdmin` oculta `/admin` al cliente y Spring Security vuelve a controlar las peticiones (403). Un cliente no puede asignarse el rol admin en el registro.
- CORS acepta solo `FRONTEND_ORIGIN`, con credenciales. La cookie de renovación solo circula por `/api/auth`.
- Los usuarios anónimos pueden navegar catálogo y carrito, pero deben iniciar sesión para confirmar un pedido. Los listados de usuarios y operaciones de escritura de productos/categorías son exclusivos de admin; cada cliente solo ve sus órdenes.

## 5. Flujo comprobado y pruebas

1. `GET /api/products` → H2 → estado React → catálogo con **20 resultados** (figura 1).
2. Login admin → JWT + cookie → `GET /api/users` y `/api/orders` → panel admin (figura 2). Se recargó `/admin` y la sesión permaneció activa tras `POST /api/auth/refresh`.
3. `POST /api/orders` valida cantidades y stock, toma precio actual, descuenta stock y responde pedido. Reenviar el mismo ID responde 200 sin descuento adicional. Un cliente intentando `POST /api/products` recibe 403.

**Pruebas ejecutadas:** `npm test` → 192/192; `npm run build` → correcto; `mvn test` → prueba `ApiIntegrationTest` correcta (CRUD, roles, pedido, stock, idempotencia, cookie); `mvn package` → correcto. El checkout conserva el pago de demostración; no hay pasarela de pago real.

### Evidencias

**Figura 1. Catálogo React con datos de la API.**

![Catálogo de veinte juegos alimentado por Spring Boot](02-catalogo.png)

*Nota: se observan filtros, plataformas y precios obtenidos de GET /api/products.*

**Figura 2. Panel de administración autenticado.**

![Panel admin con veinte productos y acceso restringido](05-admin.png)

*Nota: acceso con rol admin; `/admin` siguió disponible después de recargar la página.*

**Figura 3. Swagger/OpenAPI con endpoints reales.**

![Swagger de la API Spring Boot](04-swagger.png)

*Nota: catálogo, categorías, usuarios, órdenes y sesión publicados en `/v3/api-docs`.*

## 6. Explicación para la defensa

El controlador REST expone el contrato y Spring Data JPA guarda las entidades; `ShopController.placeOrder` representa la regla de negocio central: bloquea filas, valida unidades, recalcula precios y confirma en transacción. La capa de seguridad asigna permisos según rol almacenado en `Account`; React usa protecciones de interfaz y la API aplica el control definitivo. Al recargar, el token de acceso no está guardado: la cookie HttpOnly permite pedir otro JWT, por eso persiste la sesión sin dejar el token en `localStorage`.
