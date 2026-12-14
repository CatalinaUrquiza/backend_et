# Backend - Ferretería Los Maestros

Backend de la tienda online **Ferretería Los Maestros**, desarrollado para la
Evaluación Final Transversal de DSY1104 Desarrollo Fullstack II (Duoc UC).

Expone una API REST con Spring Boot y MySQL, protegida con Spring Security y
tokens JWT, y se consume desde el frontend en React que vive en el repositorio
[frontend_et](https://github.com/CatalinaUrquiza/frontend_et).

- **Equipo:** Catalina Urquiza y Felipe Rosales
- **Asignatura:** DSY1104 Desarrollo Fullstack II

---

## Tecnologías

| Herramienta | Versión | Para qué |
| :--- | :--- | :--- |
| Java | 21 | Lenguaje |
| Spring Boot | 4.2.0 | Framework del backend |
| Spring Security | incluido en Boot | Autenticación y autorización |
| MySQL | 8.4 | Base de datos relacional |
| Flyway | incluido en Boot | Versionado del esquema de la base |
| jjwt | 0.12.6 | Firma y lectura de los tokens JWT |
| springdoc-openapi | 3.2.1 | Documentación Swagger |
| Maven | wrapper incluido | Construcción del proyecto |

No se usa Lombok a propósito: los getters y setters están escritos a mano para
que todo el código sea visible y se pueda explicar en la defensa.

---

## Estructura del proyecto

Es un proyecto Maven multi-módulo. El módulo `comun` guarda lo que comparten
todos los servicios; así la seguridad se escribe una sola vez y no se
desincroniza entre servicios.

```
backend_et/
├── pom.xml              <- proyecto padre: versiones y lista de módulos
├── comun/               <- JWT, seguridad, manejo de errores, validaciones
├── auth-service/        <- usuarios, login, roles          (puerto 8081)
├── catalog-service/     <- productos y categorías          (puerto 8082)
├── order-service/       <- compras, boletas, cupones       (puerto 8083)
└── contact-service/     <- mensajes de contacto            (puerto 8084)
```

### Qué contiene el módulo `comun`

| Paquete | Contenido |
| :--- | :--- |
| `seguridad` | `JwtService` (firma y lectura de tokens), `FiltroJwt`, `SeguridadBase`, `Roles` |
| `errores` | `ManejadorErrores` global, `ExcepcionNegocio`, `RespuestaError` |
| `validacion` | `@CorreoPermitido` (dominios autorizados) y `@RunChileno` (dígito verificador) |
| `config` | `ConfiguracionSwagger` con el esquema `bearerAuth` |

---

## Modelo de base de datos

Los cuatro servicios comparten la base `ferreteria_maestros`, pero cada uno
administra sus propias tablas y lleva su propio historial de Flyway
(`flyway_auth`, `flyway_catalog`, `flyway_order`, `flyway_contact`), así
ninguno pisa las migraciones de otro.

```
[USUARIO] ---> [BOLETA] ---> [DETALLE_BOLETA] <--- [PRODUCTO] <--- [CATEGORIA]
```

| Tabla | Servicio dueño |
| :--- | :--- |
| `usuarios` | auth-service |
| `categorias`, `productos` | catalog-service |
| `boletas`, `detalle_boleta`, `cupones` | order-service |

Decisiones del modelo:

- **Borrado lógico**: usuarios, productos y categorías se desactivan con un
  campo `activo` en vez de borrarse, para no romper las boletas que los
  referencian.
- **Boletas con datos congelados**: cada línea de `detalle_boleta` guarda el
  nombre y el precio que tenía el producto al momento de la compra. Si mañana
  el precio cambia, la boleta antigua sigue mostrando lo que el cliente pagó.
- **Numeración desde 1001**: `boletas` parte en 1001 para que el número de
  orden se vea como un folio real (`ORDER1001`).

---

## Cómo levantarlo

### 1. Requisitos

- Java 21 (`java -version`)
- MySQL 8 corriendo en `localhost:3306` (en el equipo de desarrollo se usa Laragon)

### 2. Crear la base de datos

Solo hay que crear la base vacía. Las tablas y los datos iniciales los crea
Flyway automáticamente al arrancar cada servicio.

```sql
CREATE DATABASE ferreteria_maestros
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

Si tu MySQL usa otro usuario o clave, ajusta `spring.datasource.username` y
`spring.datasource.password` en el `application.properties` de cada servicio.

### 3. Instalar el módulo `comun` (importante)

**Este paso no se puede saltar.** Los cuatro servicios dependen de `comun`, y
Maven no lo encuentra si no se instaló antes en el repositorio local:

```bash
./mvnw -DskipTests install
```

Si lo omites, al arrancar cualquier servicio aparece el error
`cl.ferreteria:comun:jar:1.0.0 was not found`.

### Opción rápida en Windows: `iniciar`

Para iniciar el frontend y los cuatro servicios desde un solo comando, ubica
las carpetas `backend_et` y `frontend_et` dentro de la misma carpeta. Inicia
MySQL desde Laragon y asegúrate de que exista la base `ferreteria_maestros`.
La primera vez, instala las dependencias del frontend desde `frontend_et`:

```powershell
npm install
```

Después, desde la raíz de `backend_et`, ejecuta:

```powershell
.\iniciar.bat
```

El lanzador instala los módulos Maven, inicia primero `auth-service` y
`catalog-service`, espera a que estén disponibles y luego inicia los otros
servicios y el frontend. Abre la pantalla de inicio de sesión en el navegador.
Cada servicio queda en una ventana separada para que puedas revisar sus
mensajes y errores. Laragon/MySQL debe iniciarse manualmente antes de ejecutar
el comando.

### 4. Arrancar los servicios

Cada servicio es una aplicación independiente y necesita su propia terminal:

```bash
./mvnw -pl auth-service spring-boot:run      # puerto 8081
./mvnw -pl catalog-service spring-boot:run   # puerto 8082
./mvnw -pl order-service spring-boot:run     # puerto 8083
./mvnw -pl contact-service spring-boot:run   # puerto 8084
```

**El orden importa la primera vez.** `auth-service` y `catalog-service` crean
las tablas `usuarios` y `productos`, y `order-service` depende de ellas por
clave foránea. Después del primer arranque el orden ya no importa.

---

## Documentación de la API (Swagger)

Con los servicios arriba, cada uno publica su propia documentación navegable:

| Servicio | Swagger UI | Especificación OpenAPI |
| :--- | :--- | :--- |
| auth-service | http://localhost:8081/swagger-ui.html | http://localhost:8081/v3/api-docs |
| catalog-service | http://localhost:8082/swagger-ui.html | http://localhost:8082/v3/api-docs |
| order-service | http://localhost:8083/swagger-ui.html | http://localhost:8083/v3/api-docs |
| contact-service | http://localhost:8084/swagger-ui.html | http://localhost:8084/v3/api-docs |

Para probar un endpoint protegido desde Swagger: inicia sesión en
`POST /api/v1/auth/login`, copia el valor de `token` y pégalo en el botón
**Authorize** de arriba a la derecha.

---

## Usuarios de prueba

Los crea Flyway en la primera ejecución de `auth-service`. Las claves están
guardadas con BCrypt, nunca en texto plano.

| Correo | Clave | Rol |
| :--- | :--- | :--- |
| admin@duoc.cl | `admin` | ADMIN |
| profe@profesor.duoc.cl | `1234` | ADMIN |
| vendedor@duoc.cl | `1234` | VENDEDOR |
| cliente@gmail.com | `1234` | CLIENTE |

---

## Seguridad

### Dos tipos de token

El login entrega dos tokens con propósitos distintos:

| Token | Dura | Sirve para |
| :--- | :--- | :--- |
| Acceso | 1 hora | Abrir los endpoints protegidos |
| Refresco | 7 días | Pedir un token de acceso nuevo, sin volver a escribir la clave |

Un token de refresco **no** abre endpoints: lleva una marca interna que el
filtro revisa y rechaza. Eso evita que el token de larga duración, que es el
más expuesto, sirva para operar el sistema.

El token también lleva el id del usuario, para que `order-service` pueda
enlazar cada boleta con quien la compró sin tener que preguntarle a
`auth-service` en cada compra.

### Roles

| Rol | Alcance |
| :--- | :--- |
| `ADMIN` | Acceso total |
| `VENDEDOR` | Ver productos, stock crítico, órdenes y boletas |
| `CLIENTE` | Solo la tienda y sus propias compras |

Los permisos se declaran con `@PreAuthorize` sobre cada método del
controlador, no con una lista de rutas en la configuración. Así el permiso
vive junto al endpoint y no se puede desincronizar al agregar uno nuevo.

### El precio no se recibe del navegador

En `POST /api/v1/compras` el carrito envía **solo el código del producto y la
cantidad**. El precio lo consulta `order-service` directamente a
`catalog-service` por HTTP. Si el precio llegara desde el navegador,
cualquiera podría editarlo con las herramientas de desarrollador y comprar en
$1.

### Comunicación entre servicios

Cuando `order-service` descuenta stock, llama a `catalog-service`, cuyo
endpoint exige rol `ADMIN`. Para eso `order-service` se presenta con un token
propio de cuenta de sistema (`order-service@sistema`), firmado con la misma
clave secreta que comparten los servicios.

Si una compra falla a mitad de camino, el stock ya descontado se devuelve
automáticamente, porque no hay una transacción que abarque los dos servicios.

---

## Endpoints principales

Todas las rutas van versionadas bajo `/api/v1`.

### auth-service (8081)

| Método | Ruta | Acceso |
| :--- | :--- | :--- |
| POST | `/api/v1/auth/registro` | Público |
| POST | `/api/v1/auth/login` | Público |
| POST | `/api/v1/auth/refrescar` | Público (con token de refresco) |
| GET | `/api/v1/auth/yo` | Autenticado |
| PUT | `/api/v1/auth/yo` | Autenticado |
| PUT | `/api/v1/auth/yo/clave` | Autenticado |
| GET | `/api/v1/usuarios` | ADMIN |
| GET | `/api/v1/usuarios/{id}` | ADMIN |
| GET | `/api/v1/usuarios/total` | ADMIN |
| POST | `/api/v1/usuarios` | ADMIN |
| PUT | `/api/v1/usuarios/{id}` | ADMIN |
| PATCH | `/api/v1/usuarios/{id}/rol` | ADMIN |
| DELETE | `/api/v1/usuarios/{id}` | ADMIN |

### catalog-service (8082)

| Método | Ruta | Acceso |
| :--- | :--- | :--- |
| GET | `/api/v1/productos` | Público |
| GET | `/api/v1/productos/buscar` | Público |
| GET | `/api/v1/productos/ofertas` | Público |
| GET | `/api/v1/productos/marcas` | Público |
| GET | `/api/v1/productos/categoria/{categoriaId}` | Público |
| GET | `/api/v1/productos/{codigo}` | Público |
| GET | `/api/v1/productos/total` | ADMIN / VENDEDOR |
| GET | `/api/v1/productos/criticos` | ADMIN / VENDEDOR |
| POST | `/api/v1/productos` | ADMIN |
| PUT | `/api/v1/productos/{codigo}` | ADMIN |
| DELETE | `/api/v1/productos/{codigo}` | ADMIN |
| PATCH | `/api/v1/productos/{codigo}/stock` | ADMIN |
| GET | `/api/v1/categorias` | Público |
| GET | `/api/v1/categorias/{id}` | Público |
| POST | `/api/v1/categorias` | ADMIN |
| PUT | `/api/v1/categorias/{id}` | ADMIN |
| DELETE | `/api/v1/categorias/{id}` | ADMIN |

### order-service (8083)

| Método | Ruta | Acceso |
| :--- | :--- | :--- |
| POST | `/api/v1/compras` | Público (se enlaza al usuario si hay sesión) |
| POST | `/api/v1/compras/cupon` | Público |
| GET | `/api/v1/boletas` | ADMIN / VENDEDOR |
| GET | `/api/v1/boletas/mias` | Autenticado |
| GET | `/api/v1/boletas/cliente/{correo}` | ADMIN / VENDEDOR |
| GET | `/api/v1/boletas/reportes` | ADMIN |
| GET | `/api/v1/boletas/{numero}` | Autenticado (solo su propia boleta) |
| PATCH | `/api/v1/boletas/{numero}/estado` | ADMIN |

Una boleta no se elimina: se cambia su estado a `Cancelada`, y al hacerlo el
stock vuelve al inventario.

---

## Reglas de negocio implementadas

- **Cupón `MAESTRO10`**: descuenta 10% del subtotal. No se puede combinar con
  productos que ya están en oferta (no hay descuento sobre descuento).
- **Estados de la boleta**: `Pendiente`, `Enviada`, `Entregada`, `Cancelada`.
  Una boleta entregada ya no cambia de estado.
- **Entrega**: `despacho` exige calle, región y comuna; `retiro` en tienda no
  pide dirección.
- **Stock crítico**: avisa cuando el stock queda igual o por debajo del
  mínimo definido para ese producto.
- **Producto FREE**: el precio 0 es válido, tal como pide el anexo.
- **RUN**: se valida el dígito verificador con módulo 11, no solo el formato.
- **Correos**: solo se aceptan `@duoc.cl`, `@profesor.duoc.cl` y `@gmail.com`.
- **Último administrador**: el sistema no permite desactivar al único ADMIN
  que queda, ni que un administrador desactive su propia cuenta.

---

## Problemas frecuentes

| Síntoma | Causa y solución |
| :--- | :--- |
| `cl.ferreteria:comun:jar:1.0.0 was not found` | Falta el paso 3: `./mvnw -DskipTests install` |
| `Communications link failure` | MySQL no está corriendo |
| `Unknown database 'ferreteria_maestros'` | Falta crear la base del paso 2 |
| `Port 8081 was already in use` | Ya hay un servicio levantado en ese puerto |
| Error de clave foránea en order-service | Arrancar primero auth-service y catalog-service |
| 401 en un endpoint | Falta el token, o venció (dura 1 hora) |
| 403 en un endpoint | El token es válido, pero ese rol no tiene permiso |

---

## Estado del proyecto

| Servicio | Estado |
| :--- | :--- |
| `comun` | Terminado |
| `auth-service` | Terminado |
| `catalog-service` | Terminado |
| `order-service` | Terminado |
| `contact-service` | Estructura creada, lógica en desarrollo |
