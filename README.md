
# Tienda de Informática - API REST (Versión 1)

## Descripción del proyecto

Proyecto de Desarrollo de Aplicaciones Web (DAW) que consiste en el desarrollo del backend de una tienda de informática especializada en tarjetas gráficas, almacenamiento SSD y periféricos.

La aplicación permite consultar el catálogo de productos, gestionar usuarios, añadir productos al carrito y realizar pedidos. También dispone de operaciones de administración para gestionar el catálogo, el stock, los usuarios y los pedidos.

En esta primera versión los datos se almacenan en memoria, por lo que se pierden al reiniciar la aplicación. La persistencia en base de datos se incorporará en la Versión 2.

## Integrantes

| Integrante | Persona | Rama |
|------------|---------|------|
| Adrián González | Persona A | `dev-adrian` |
| Antonio Jesús Herrera Marcos | Persona B | `dev-antonio` |

## Diseño de la tienda

La temática elegida es una tienda de componentes informáticos.

Las clases genéricas del enunciado se han adaptado de la siguiente manera:

| Clase genérica | Clase del proyecto |
|----------------|--------------------|
| Producto | Componente |
| Categoria | Categoria |
| Usuario | Usuario |
| Carrito | Carrito |
| LineaCarrito | LineaCarrito |
| Pedido | Pedido |
| LineaPedido | LineaPedido |

Los dos atributos propios de nuestra temática son:

- `marca`: fabricante del componente.
- `garantiaMeses`: duración de la garantía en meses.

El catálogo inicial contiene 3 categorías y 12 componentes con imágenes reales, incluyendo productos destacados, agotados y retirados.

## Tecnologías utilizadas

- Java 21.
- Spring Boot 4.2.0.
- Spring Web MVC.
- Spring Security.
- Firebase Authentication y Firebase Admin SDK.
- Maven.
- Git y GitHub.
- IntelliJ IDEA.

## Funcionalidades

- **Categorías:** consulta, creación, modificación y eliminación.
- **Componentes:** gestión del catálogo, búsqueda, filtros, ordenación, destacados y control de stock.
- **Usuarios:** consulta y modificación del perfil y gestión de roles.
- **Autenticación:** verificación de tokens mediante Firebase.
- **Carrito:** gestión de productos, cantidades y cálculo de gastos de envío.
- **Pedidos:** confirmación, consulta, cancelación y gestión de estados.
- **Excepciones:** gestión de errores mediante excepciones personalizadas y códigos HTTP.

## Organización del proyecto

El proyecto está organizado por capas:

| Paquete | Función |
|---------|---------|
| `model` | Modelos de la aplicación |
| `dto` | Datos de entrada y salida de la API |
| `controller` | Gestión de peticiones HTTP |
| `service` | Lógica de negocio y almacenamiento en memoria |
| `enums` | Enumerados del proyecto |
| `exception` | Excepciones personalizadas |
| `config` | Configuración de la aplicación |
| `security` | Autenticación y autorización |

Se utiliza inyección de dependencias por constructor. En esta versión no existe una capa de repositorio, ya que no se utiliza una base de datos.

## Requisitos para ejecutar el proyecto

- JDK 21.
- Git.
- Conexión a Internet.
- Proyecto de Firebase con Authentication habilitado.

No es necesario instalar Maven por separado, ya que el proyecto incluye Maven Wrapper.

## Instalación y ejecución

### 1. Clonar el repositorio

```bash
git clone https://github.com/adrianGonzalezDAW/Tienda-Informatica-Adrian-Antonio.git
```

### 2. Configurar Firebase

Habilitar la autenticación mediante correo electrónico y contraseña en Firebase.

Crear el archivo `application-local.properties` dentro de `backend/tienda-informatica/src/main/resources/` con la siguiente configuración:

```properties
firebase.credentials-path=file:/ruta/firebase-admin.json
tienda.admins=admin@example.com
```

Sustituir los valores por la ruta de las credenciales de Firebase y el correo del administrador correspondiente.

Las credenciales privadas de Firebase y el archivo de configuración local no deben subirse al repositorio.

### 3. Configuración de la tienda

Los siguientes parámetros se pueden modificar desde `application.properties`:

| Propiedad | Valor inicial |
|-----------|---------------|
| `tienda.envio.coste` | 4.99 |
| `tienda.envio.gratis-desde` | 50.00 |
| `tienda.carrito.max-unidades-por-producto` | 10 |
| `tienda.admins` | Correos de administradores |

### 4. Arrancar la aplicación

Abrir el proyecto situado en `backend/tienda-informatica` desde IntelliJ IDEA, seleccionar el JDK 21 y ejecutar la clase `TiendaInformaticaApplication`.

También se puede ejecutar desde la terminal:

**Windows:**

```bash
cd backend/tienda-informatica
.\mvnw.cmd spring-boot:run
```

**Linux o macOS:**

```bash
cd backend/tienda-informatica
./mvnw spring-boot:run
```

La API estará disponible en:

`http://localhost:8080/api`

## Autenticación y roles

Se utiliza Firebase Authentication para autenticar a los usuarios. Todas las peticiones a la API deben incluir un token válido en la cabecera:

```http
Authorization: Bearer <token>
```

La aplicación dispone de dos roles:

| Rol | Permisos |
|-----|----------|
| CLIENTE | Consultar el catálogo, gestionar su perfil, carrito y pedidos |
| ADMIN | Permisos de cliente y acceso a las operaciones administrativas |

En el primer acceso se crea automáticamente el usuario con rol CLIENTE, salvo que su correo esté incluido en `tienda.admins`.

Las peticiones sin un token válido devuelven un código `401`. Los clientes que intenten acceder a rutas administrativas reciben un código `403`.

### Usuarios de prueba

| Rol | Correo electrónico |
|-----|--------------------|
| CLIENTE | cliente@example.com |
| ADMIN | admin@example.com |

Las contraseñas y credenciales privadas no se incluyen en el repositorio.

## Documentación de la API

La documentación completa de los endpoints, métodos HTTP, roles, DTOs y códigos de respuesta se encuentra en:

[Documentación de la API REST](docs/api.md)

## Organización de las ramas

| Rama | Finalidad |
|------|-----------|
| `main` | Versión final del proyecto |
| `develop` | Integración de los cambios |
| `dev-adrian` | Desarrollo individual de Adrián |
| `dev-antonio` | Desarrollo individual de Antonio |

Cada integrante trabaja en su propia rama y realiza Pull Requests hacia `develop`, que deben ser revisadas por el compañero antes de fusionarse.

Al finalizar la versión, se fusionará `develop` con `main` y se creará la etiqueta `v1`.


Ambos integrantes colaboran en la integración del proyecto, resolución de conflictos, documentación y pruebas.
