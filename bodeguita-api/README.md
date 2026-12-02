# Mi Bodeguita – API REST (Spring Boot)

Backend del sistema web de ventas e inventario del minimarket **Mi Bodeguita** (Cajamarca).
Proyecto integrador del curso **Soluciones Web**: Angular + Spring Boot.

| Tecnología | Versión |
|---|---|
| Java | 17 |
| Spring Boot | 4.1.2 (Maven) |
| Spring Data JPA / Hibernate | incluido |
| Spring Security + JWT (jjwt) | 0.12.6 |
| Base de datos | MySQL 8 |

---

## 1. Requisitos

1. **JDK 17** instalado.
2. **MySQL** corriendo en `localhost:3306` (XAMPP, MySQL Workbench o MySQL Server).
3. **Eclipse IDE** con soporte Maven (m2e, viene incluido) o **Spring Tool Suite**.
4. **Postman**.

## 2. Configurar la base de datos

No tienes que crear la base de datos: se crea sola (`bodeguita_db`).
Solo revisa el usuario y la contraseña de tu MySQL en `src/main/resources/application.properties`:

```properties
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:root}
```

- Si tu MySQL es de **XAMPP** (root sin contraseña): cambia `root}` por `}` en la línea de la contraseña → `${DB_PASSWORD:}`.
- Si tu contraseña es otra: reemplaza el segundo `root` por tu contraseña.

## 3. Abrir y ejecutar en Eclipse

1. Descomprime la carpeta `bodeguita-api`.
2. En Eclipse: **File → Import → Maven → Existing Maven Projects** → **Browse** → elige la carpeta `bodeguita-api` → marca el `pom.xml` → **Finish**.
3. Espera a que Maven descargue las dependencias (la primera vez tarda unos minutos).
4. Abre `BodeguitaApiApplication.java` → clic derecho → **Run As → Java Application**
   (o **Run As → Spring Boot App** si usas STS).

Por terminal también funciona:

```bash
mvn spring-boot:run
```

Debe aparecer en la consola:

```
Usuarios creados -> admin/admin123 (ADMIN) y vendedor/vendedor123 (VENDEDOR)
Catálogo de demostración creado: 6 categorías y 18 productos
Clientes de demostración creados: 4
Ventas de demostración registradas: 3 (boleta, ticket y factura)
Tomcat started on port 8080
```

> Los datos de demostración solo se cargan si las tablas están vacías.
> Para empezar de cero: en MySQL ejecuta `DROP DATABASE bodeguita_db;` y vuelve a ejecutar.

## 4. Usuarios de prueba

| Usuario | Contraseña | Rol | Puede |
|---|---|---|---|
| `admin` | `admin123` | ADMIN | Todo: catálogo, usuarios, anular ventas, reportes |
| `vendedor` | `vendedor123` | VENDEDOR | Consultar catálogo, gestionar clientes, registrar ventas y atender pedidos web |
| `cliente@example.com` | `cliente123` | CLIENTE | Comprar en la tienda en línea (usuario `cli45871236`) |

> Los clientes nuevos se registran solos desde la tienda (`/registro`).

## 5. Probar con Postman

1. **Import** → `postman/MiBodeguita.postman_collection.json`.
2. Ejecuta **00 Autenticación → Login ADMIN** y **Login VENDEDOR**: los tokens se guardan solos.
3. Ejecuta el resto de carpetas **en orden** (cada petición ya trae su prueba automática del código HTTP esperado).
4. También puedes usar **Run collection** para ejecutar las 55 pruebas de una vez.

## 6. Arquitectura en capas

```
com.mibodeguita.api
├── entity        → Entidades JPA (Categoria, Producto, Cliente, Venta, DetalleVenta, Usuario)
├── repository    → Spring Data JPA: JpaRepository, JPQL (@Query), Named Queries   [Repository]
├── dto           → Objetos de entrada/salida con validaciones (records)
├── service       → Interfaces de la lógica de negocio
│   └── impl      → Implementaciones con @Transactional
├── controller    → Controladores REST (/api/...)
├── security      → Spring Security, JWT, CORS, BCrypt                            [Singleton]
├── pattern
│   ├── factory   → ComprobanteFactory: Boleta / Factura / Ticket                 [Factory]
│   └── decorator → ProductoServiceAuditoriaDecorator                             [Decorator]
├── exception     → Excepciones de negocio y GlobalExceptionHandler
└── config        → DataInitializer (datos de demostración)
```

## 7. Endpoints

| Método | Ruta | Rol | Tema del curso |
|---|---|---|---|
| POST | `/api/auth/login` | Público | JWT |
| GET | `/api/auth/me` | Autenticado | JWT |
| GET/POST | `/api/categorias` | GET ambos / POST ADMIN | CRUD |
| GET/PUT/DELETE | `/api/categorias/{id}` | GET ambos / PUT, DELETE ADMIN | CRUD |
| GET | `/api/productos` | Ambos | CRUD |
| GET | `/api/productos?buscar=texto` | Ambos | JPQL LIKE |
| GET | `/api/productos?categoriaId=1` | Ambos | Named Query |
| GET | `/api/productos/rango-precio?min=&max=` | Ambos | Named Query |
| GET | `/api/productos/stock-bajo` | Ambos | JPQL |
| POST/PUT/DELETE | `/api/productos[/{id}]` | ADMIN | CRUD + Decorador |
| GET/POST/PUT/DELETE | `/api/clientes[/{id}]` | Ambos | CRUD |
| GET | `/api/clientes?buscar=texto` | Ambos | JPQL LIKE |
| GET | `/api/clientes/documento/{dni}` | Ambos | Consulta derivada |
| GET | `/api/ventas` / `?desde=&hasta=` | Ambos | JPQL BETWEEN |
| GET | `/api/ventas/cliente/{id}` | Ambos | Named Query |
| GET | `/api/ventas/mis-ventas` | Ambos | Named Query |
| POST | `/api/ventas` | Ambos | Transacción + Factory |
| PUT | `/api/ventas/{id}/anular` | ADMIN | Transacción |
| GET | `/api/reportes/resumen` | Ambos | JPQL COUNT/SUM |
| GET | `/api/reportes/top-productos` | ADMIN | JPQL SUM + GROUP BY |
| GET/POST/PUT/DELETE | `/api/usuarios[/{id}]` | ADMIN | CRUD + @PreAuthorize |
| GET / PUT | `/api/perfil` | Autenticado | Mi perfil (nombre y correo) |
| PUT | `/api/perfil/password` | Autenticado | Cambio de contraseña (BCrypt) |
| POST | `/api/auth/recuperar` | Público | Envía código de 6 dígitos al correo |
| POST | `/api/auth/restablecer` | Público | Nueva contraseña con el código |
| POST / DELETE | `/api/productos/{id}/imagen` | ADMIN | Subir / quitar foto (multipart) |
| GET | `/uploads/productos/{archivo}` | Público | Ver la foto |
| POST | `/api/auth/registro` | Público | Registro de cliente (crea cuenta + JWT) |
| GET | `/api/tienda/productos?buscar=&categoriaId=&ofertas=&orden=` | Público | Catálogo de la tienda (JPQL dinámico) |
| GET | `/api/tienda/productos/{id}` · `/categorias` · `/mas-vendidos` · `/config` | Público | Tienda en línea |
| GET / PUT | `/api/mi-cuenta` | CLIENTE | Datos del cliente |
| POST | `/api/pedidos` | CLIENTE | Crear pedido (transacción + bloqueo de stock) |
| GET | `/api/pedidos/mis-pedidos` | CLIENTE | Named Query `Pedido.buscarPorCliente` |
| PUT | `/api/pedidos/{id}/cancelar` | CLIENTE | Cancela si está PENDIENTE (devuelve stock) |
| GET | `/api/pedidos?estado=` | ADMIN, VENDEDOR | Named Query `Pedido.buscarPorEstado` |
| PUT | `/api/pedidos/{id}/estado` | ADMIN, VENDEDOR | PENDIENTE → CONFIRMADO → LISTO → ENTREGADO (emite boleta/factura) |

## 8. Códigos de respuesta

| Código | Cuándo |
|---|---|
| 200 / 201 / 204 | Consulta, creación o eliminación correctas |
| 400 | Datos inválidos (validaciones) |
| 401 | Sin token, token inválido/expirado o credenciales incorrectas |
| 403 | El rol no tiene permiso |
| 404 | El recurso no existe |
| 409 | Regla de negocio (stock insuficiente, duplicados, comprobante inválido) |

## 9. Recuperación de contraseña por Gmail

Por defecto está en **modo desarrollo** (`app.mail.habilitado=false`): el código de 6 dígitos
aparece en la **consola de Eclipse** dentro de un recuadro `CORREO (MODO DESARROLLO)`.

Para que llegue de verdad al Gmail:

1. En la cuenta de Google active la **verificación en 2 pasos**.
2. Entre a <https://myaccount.google.com/apppasswords>, cree una **contraseña de aplicación** ("Mi Bodeguita") y copie las 16 letras.
3. En `application.properties`:
   ```properties
   app.mail.habilitado=true
   spring.mail.username=su_correo@gmail.com
   spring.mail.password=abcd efgh ijkl mnop
   ```
4. Cada usuario registra su correo en **Mi perfil** (o el ADMIN en **Usuarios**).

> No suba su contraseña de aplicación a GitHub.

## 10. Imágenes de productos

Se guardan en la carpeta `uploads/productos` del proyecto (se crea sola) y se publican en
`http://localhost:8080/uploads/productos/...`. Formatos: JPG, PNG o WEBP de hasta 2 MB.

## 11. Tienda en línea

- **Entrega:** recojo en tienda (gratis) o delivery (`app.tienda.costo-delivery`, gratis desde `app.tienda.delivery-gratis-desde`).
- **Pago:** contra entrega o Yape (el cliente registra el N.° de operación y el vendedor lo verifica).
- **Ofertas:** campo `precioOferta` del producto; la tienda y el punto de venta cobran `precioFinal`.
- Antes de presentar, cambia en `application.properties` tu número real de Yape (`app.tienda.yape-numero`) y de WhatsApp (`app.tienda.whatsapp`, formato `51987654321`).
