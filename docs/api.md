
# API REST - Tienda de Informática (Versión 1)

Documentación de los endpoints de la API. Los datos viven en memoria y se pierden al reiniciar la aplicación (la persistencia llega en la Versión 2).

## 1. Convenciones

- **Prefijo:** todas las rutas empiezan por `/api`. Las de administración, por `/api/admin`.
- **Autenticación:** todas las rutas requieren el header `Authorization: Bearer <ID token de Firebase>`.
- **Rol:** Autenticado = cualquier usuario con token válido (CLIENTE o ADMIN). ADMIN = solo administradores.
- **Códigos comunes a todas las rutas:**
    - `401`: sin token, token inválido o caducado.
    - `403`: un CLIENTE llama a una ruta `/api/admin/...`.
- **Errores:** el cuerpo incluye un mensaje legible (`server.error.include-message=always`), sin trazas.
- **Importes:** BigDecimal con 2 decimales.
- **Fechas:** ISO-8601.
- **Equivalencia con el enunciado:** Producto = Componente en el código; en la API las rutas usan `/productos`.

---

## 2. Categorías

| Método | Ruta | Rol | DTO entrada | DTO salida | Códigos |
|--------|------|-----|-------------|------------|---------|
| GET | `/api/categorias` | Autenticado | - | CategoriaDto[] | 200 |
| GET | `/api/categorias/{id}` | Autenticado | - | CategoriaDto | 200, 404 |
| GET | `/api/categorias/{id}/productos` | Autenticado | - | ComponenteResumenDto[] | 200, 404 |
| GET | `/api/admin/categorias` | ADMIN | - | CategoriaDto[] | 200 |
| POST | `/api/admin/categorias` | ADMIN | CategoriaCrearDto | CategoriaDto | 201, 400, 409 |
| PUT | `/api/admin/categorias/{id}` | ADMIN | CategoriaCrearDto | CategoriaDto | 200, 400, 404, 409 |
| DELETE | `/api/admin/categorias/{id}` | ADMIN | - | - | 204, 404, 409 |

### Reglas

- El nombre es obligatorio y no puede repetirse (409).
- No se puede eliminar una categoría con productos (409).

---

## 3. Productos

| Método | Ruta | Rol | DTO entrada | DTO salida | Códigos |
|--------|------|-----|-------------|------------|---------|
| GET | `/api/productos` | Autenticado | Query: filtros | ComponenteResumenDto[] | 200, 400 |
| GET | `/api/productos/{id}` | Autenticado | - | ComponenteDetalleDto | 200, 404 |
| GET | `/api/productos/destacados` | Autenticado | - | ComponenteResumenDto[] | 200 |
| GET | `/api/productos/sku/{sku}` | Autenticado | - | ComponenteDetalleDto | 200, 404 |
| GET | `/api/admin/productos` | ADMIN | - | ComponenteDetalleDto[] (incluye retirados) | 200 |
| GET | `/api/admin/productos/stock-bajo?umbral=5` | ADMIN | Query: umbral | ComponenteResumenDto[] | 200, 400 |
| POST | `/api/admin/productos` | ADMIN | ComponenteCrearDto | ComponenteDetalleDto | 201, 400, 404, 409 |
| PUT | `/api/admin/productos/{id}` | ADMIN | ComponenteCrearDto | ComponenteDetalleDto | 200, 400, 404, 409 |
| DELETE | `/api/admin/productos/{id}` | ADMIN | - | - | 204, 404 |
| PUT | `/api/admin/productos/{id}/stock` | ADMIN | StockDto | ComponenteDetalleDto | 200, 400, 404, 409 |
| PUT | `/api/admin/productos/{id}/reactivar` | ADMIN | - | ComponenteDetalleDto | 200, 404 |

### Reglas

- Los listados públicos y `/{id}` solo muestran productos activos.
- DELETE no borra: retira el producto (`activo = false`). Reactivar lo vuelve a activar.
- El SKU es único y se guarda en mayúsculas (409 si se repite).
- La categoría debe existir (404).
- El stock nunca puede quedar negativo (409).
- En StockDto, `cantidad` suma si es positiva y resta si es negativa.

### Filtros de GET /api/productos

Todos opcionales y combinables.

| Parámetro | Descripción |
|-----------|-------------|
| `categoriaId` | Solo productos de esa categoría |
| `q` | Texto en nombre, descripción, marca o SKU (sin distinguir mayúsculas ni tildes) |
| `precioMin`, `precioMax` | Rango de precio. Si precioMin > precioMax → 400 |
| `soloDisponibles` | true = solo con stock |
| `marca` | Filtro propio de la temática (marca del componente) |
| `orden` | NOMBRE (por defecto), PRECIO, NOVEDAD. Otro valor → 400 |
| `direccion` | ASC (por defecto) o DESC. Otro valor → 400 |

---

## 4. Usuarios

| Método | Ruta | Rol | DTO entrada | DTO salida | Códigos |
|--------|------|-----|-------------|------------|---------|
| GET | `/api/usuarios/me` | Autenticado | - | UsuarioDto | 200 |
| PUT | `/api/usuarios/me` | Autenticado | UsuarioActualizarDto | UsuarioDto | 200, 400 |
| GET | `/api/admin/usuarios` | ADMIN | - | UsuarioDto[] | 200 |
| PUT | `/api/admin/usuarios/{id}/rol` | ADMIN | UsuarioRolDto | UsuarioDto | 200, 400, 404 |

### Reglas

- En el primer acceso el usuario se crea con rol CLIENTE, salvo que su email esté en `tienda.admins` (ADMIN).
- La identidad siempre sale del token verificado.

---

## 5. Carrito

El carrito es siempre el del usuario autenticado (sin id de usuario en la ruta). Todos los importes y avisos se calculan en el servidor.

| Método | Ruta | Rol | DTO entrada | DTO salida | Códigos |
|--------|------|-----|-------------|------------|---------|
| GET | `/api/carrito` | Autenticado | - | CarritoDto | 200 |
| POST | `/api/carrito/lineas` | Autenticado | LineaCarritoCrearDto | CarritoDto | 200, 400, 404, 409 |
| PUT | `/api/carrito/lineas/{productoId}` | Autenticado | CantidadLineaDto | CarritoDto | 200, 400, 404, 409 |
| DELETE | `/api/carrito/lineas/{productoId}` | Autenticado | - | CarritoDto | 200, 404 |
| DELETE | `/api/carrito` | Autenticado | - | - | 204 |

### Reglas

- Cantidad mínima 1 (400). Si el producto ya está en el carrito, POST suma la cantidad.
- **404:** el producto no existe o la línea no está en el carrito.
- **409:** producto retirado, más unidades que el stock o más de `tienda.carrito.max-unidades-por-producto`.
- Si un producto se retira o pierde stock después de añadirlo, aparece en avisos y no se puede confirmar el pedido.
- **Gastos de envío:** `tienda.envio.coste` si el subtotal es menor que `tienda.envio.gratis-desde`; en caso contrario, gratis.

---

## 6. Pedidos

| Método | Ruta | Rol | DTO entrada | DTO salida | Códigos |
|--------|------|-----|-------------|------------|---------|
| POST | `/api/pedidos` | Autenticado | PedidoCrearDto (opcional) | PedidoDetalleDto | 201, 400, 409 |
| GET | `/api/pedidos?estado=` | Autenticado | Query: estado (opcional) | PedidoResumenDto[] | 200, 400 |
| GET | `/api/pedidos/{id}` | Autenticado | - | PedidoDetalleDto | 200, 404 |
| PUT | `/api/pedidos/{id}/cancelar` | Autenticado | - | PedidoDetalleDto | 200, 404, 409 |
| GET | `/api/admin/pedidos?estado=&desde=&hasta=&email=` | ADMIN | Query (todos opcionales) | PedidoResumenDto[] | 200, 400 |
| GET | `/api/admin/pedidos/{id}` | ADMIN | - | PedidoDetalleDto | 200, 404 |
| PUT | `/api/admin/pedidos/{id}/estado` | ADMIN | PedidoEstadoDto | PedidoDetalleDto | 200, 400, 404, 409 |

### Reglas

- **Confirmar:** la dirección se toma del cuerpo o, si no viene, del perfil (400 si no hay ninguna).
- Con el carrito vacío o sin stock en alguna línea → 409 sin modificar nada.
- Si todo va bien se crea el pedido en PENDIENTE con copia de nombres y precios, se descuenta el stock y se vacía el carrito.
- **Cancelar:** se repone el stock. Un pedido ajeno devuelve 404.
- **Filtros de admin:** desde y hasta en formato `yyyy-MM-dd`. Si desde > hasta → 400.
- **Código legible:** cada pedido tiene `codigo` con formato `PED-AAAA-NNNN`.

### Transiciones de estado

| Estado actual | Puede pasar a |
|---------------|---------------|
| PENDIENTE | PAGADO, CANCELADO |
| PAGADO | ENVIADO, CANCELADO |
| ENVIADO | ENTREGADO |
| ENTREGADO | Estado final |
| CANCELADO | Estado final |

Una transición no válida devuelve 409. El cliente solo puede cancelar; el resto de cambios los hace el administrador.

---

## 7. DTOs

### DTOs de entrada

| DTO | Campos |
|-----|--------|
| CategoriaCrearDto | nombre (obligatorio), descripcion (opcional) |
| ComponenteCrearDto | sku, nombre, descripcion, precio, stock, imagenUrl, destacado, categoriaId, marca, garantiaMeses |
| StockDto | cantidad (entero, puede ser negativo) |
| UsuarioActualizarDto | nombre, direccionEnvio |
| UsuarioRolDto | rol (CLIENTE o ADMIN) |
| LineaCarritoCrearDto | productoId, cantidad |
| CantidadLineaDto | cantidad |
| PedidoCrearDto | direccionEnvio (opcional) |
| PedidoEstadoDto | estado |

El cliente nunca envía `id`, `activo` ni `fechaAlta`: los asigna el servidor.

### DTOs de salida

| DTO | Campos |
|-----|--------|
| CategoriaDto | id, nombre, resumen |
| ComponenteResumenDto | id, sku, nombre, precio, stock, imagenUrl, destacado, categoriaNombre, marca |
| ComponenteDetalleDto | id, sku, nombre, descripcion, precio, stock, imagenUrl, activo, destacado, fechaAlta, categoriaId, categoriaNombre, marca, garantiaMeses |
| UsuarioDto | id, email, nombre, direccionEnvio, rol, fechaAlta |
| CarritoDto | lineas (LineaCarritoDto[]), numeroArticulos, subtotal, gastosEnvio, total, faltaParaEnvioGratis, avisos |
| LineaCarritoDto | productoId, sku, nombre, imagenUrl, precioUnitario, cantidad, subtotal |
| PedidoResumenDto | id, codigo, email, estado, total, fechaCreacion |
| PedidoDetalleDto | id, codigo, usuarioId, email, lineas (LineaPedidoDto[]), estado, subtotal, gastosEnvio, total, direccionEnvio, fechaCreacion |
| LineaPedidoDto | productoId, nombre, cantidad, precioUnitario, subtotal |

---

## 8. Configuración (application.properties)

| Propiedad | Descripción |
|-----------|-------------|
| `tienda.admins` | Emails de administradores, separados por comas |
| `tienda.envio.coste` | Gastos de envío |
| `tienda.envio.gratis-desde` | Subtotal a partir del cual el envío es gratis |
| `tienda.carrito.max-unidades-por-producto` | Máximo de unidades de un mismo producto en el carrito |
