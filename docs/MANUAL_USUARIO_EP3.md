# RetroGaming Haven — Manual de usuario (Evaluación Parcial 3)

**Versión:** 1.0 · **Fecha:** 03-12-2026

## Introducción

Este manual guía a clientes y administradores por el sitio de videojuegos y sus tareas habituales. Sigue las secciones en orden: instalación, navegación, cuenta, compra y administración. Los pagos y correos son simulaciones académicas.

## Requisitos e instalación

Equipo con navegador moderno, conexión local, Java 17+, Maven 3.9+, Node 20+ y npm. En `backend/` configurar `JWT_SECRET` y `ADMIN_PASSWORD` y ejecutar `mvn spring-boot:run`. En `tienda-react-template/` ejecutar `npm ci` y `npm run dev`. Ir a `http://localhost:5173`. La API atiende en puerto 8080; Swagger en `http://localhost:8080/swagger-ui/index.html`. Si una terminal muestra un puerto diferente, ajustar la URL en `index.html` y `FRONTEND_ORIGIN`.

**Figura 1. Página inicial de la tienda.**

![Inicio de RetroGaming Haven](01-inicio.png)

*Nota: barra superior para buscar, crear cuenta e iniciar sesión; menú de categorías, ofertas y carrito; tarjetas del catálogo y contacto.*

## Comenzando: cuenta y sesión

1. Seleccionar **Crear Cuenta**, completar usuario, nombre, RUN, fecha, correo, contraseña de 8 caracteres o más y dirección; pulsar **REGISTRAR**. La cuenta nueva es cliente.
2. Para entrar a una cuenta existente pulsar **Iniciar Sesión**, escribir usuario y contraseña y pulsar **INICIAR SESIÓN**. Administradores acceden a `/admin`; clientes, a la tienda.
3. Para salir usar **Cerrar Sesión**. Si se recarga la página antes de cerrar sesión, la cookie de renovación conserva el acceso hasta su vencimiento o revocación.

**Figura 2. Inicio de sesión.**

![Formulario de inicio de sesión](03-login.png)

*Nota: el usuario y contraseña se envían a `/api/auth/login`; la contraseña no se guarda en el navegador.*

## Navegar y comprar

1. Seleccionar **Catálogo**, buscar por nombre o filtrar por categoría, plataforma, ofertas y disponibilidad; abrir **Ver** para detalles.
2. Pulsar **Añadir** para llevar un juego al carrito. Se respeta el stock; los productos gratis se limitan a una unidad por pedido.
3. En **Carrito**, ajustar cantidades y seleccionar **Comprar ahora**. Antes de confirmar hay que iniciar sesión.
4. En checkout completar datos, elegir retiro o despacho y usar el escenario de pago de demostración. Si se rechaza, el carrito permanece intacto. Si se aprueba, se registra el pedido y se descuenta stock.
5. En **Mi cuenta** revisar el historial y abrir la boleta de demostración. La opción imprimir usa el diálogo del navegador; no es un comprobante tributario.

**Figura 3. Catálogo alimentado por la API.**

![Catálogo de productos](02-catalogo.png)

*Nota: muestra los veinte juegos iniciales, precios y filtros; los datos vienen de Spring Boot.*

## Administración (rol admin)

1. Entrar con usuario `admin` y la contraseña definida en `ADMIN_PASSWORD` durante el primer arranque.
2. En **Dashboard** ver inventario, stock crítico y últimas órdenes. En **Productos** crear, editar o borrar juegos; el stock y precio quedan guardados en H2.
3. En **Categorías** crear/editar géneros; el sistema bloquea el borrado si la categoría tiene juegos.
4. En **Usuarios** revisar cuentas, crear administradores o cambiar datos; el sistema no permite borrar el último administrador.
5. En **Órdenes** ver compras de los clientes. En **Perfil** revisar datos y actualizar la contraseña.

**Figura 4. Panel protegido.**

![Dashboard administrativo](05-admin.png)

*Nota: indicadores calculados desde datos de la API y controles restringidos al rol admin.*

## Soporte y problemas comunes

- Si el catálogo no carga, iniciar el backend y comprobar `http://localhost:8080/api/products`.
- Si Swagger no abre, verificar que la API terminó de iniciar; ver la figura 5.
- Si aparece 401, volver a iniciar sesión; 403 significa que la cuenta no tiene permiso.
- Si falla una compra, revisar sesión, stock y cantidades. El pago de demostración rechazado no registra pedidos.

**Figura 5. Documentación interactiva de la API.**

![Swagger UI](04-swagger.png)

*Nota: endpoints CRUD y autenticación visualizados en Swagger UI.*
