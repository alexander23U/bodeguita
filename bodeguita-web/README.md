# Mi Bodeguita – Frontend (Angular 21)

Interfaz web del sistema de ventas e inventario del minimarket **Mi Bodeguita** (Cajamarca).
Consume la API REST de Spring Boot (`bodeguita-api`) en `http://localhost:8080/api`.

## Ejecutar

```bash
npm install      # solo la primera vez
ng serve -o      # abre http://localhost:4200
```

> La API de Spring Boot debe estar ejecutándose en Eclipse (puerto 8080) y MySQL/XAMPP encendido.
> - Tienda en línea (pública): `http://localhost:4200/`
> - Panel de administración: `http://localhost:4200/admin` (inicia sesión con `admin / admin123` o `vendedor / vendedor123`)
> - Cliente de prueba: `cliente@example.com / cliente123`, o crea uno nuevo en **Crear cuenta**.

## Estructura

```
src/app
├── core
│   ├── models        → Interfaces TypeScript de los DTO de la API
│   ├── services      → Servicios HTTP (Auth, Producto, Categoria, Cliente, Venta, Reporte, Usuario, Notificacion)
│   ├── interceptors  → auth.interceptor: agrega "Authorization: Bearer <JWT>" y maneja el 401
│   ├── guards        → authGuard, adminGuard, invitadoGuard
│   └── utils         → Conversión de errores de la API a mensajes
├── shared
│   ├── components    → StatCard, Buscador, Modal, Toast (reutilizables)
│   ├── directives    → appStockBajo (atributo), *appSiRol (estructural)
│   └── pipes         → soles (S/ 12.50)
├── layout/shell      → Menú lateral + cabecera + <router-outlet>
└── pages             → login, dashboard, punto de venta, historial, productos, categorías, clientes, usuarios
```

## Temas del curso aplicados

| Tema | Dónde |
|---|---|
| Componentes standalone | Todas las páginas y `shared/components` |
| Interpolación `{{ }}` | `dashboard.html` (saludo, fecha), tablas |
| Property binding `[ ]` | `[valor]` en `app-stat-card`, `[disabled]`, `[class.x]`, `[style.width.%]` |
| Event binding `( )` | `(click)`, `(ngSubmit)`, `(buscar)` |
| Two-way binding `[( )]` | `[(ngModel)]` en punto de venta e historial |
| Directivas built-in | `@if`, `@for`, `@else`, `[class.x]`, `ngModel` |
| Directivas propias | `appStockBajo` (atributo) y `*appSiRol` (estructural) |
| Comunicación padre → hijo | `input()` en StatCard, Modal, ClienteForm |
| Comunicación hijo → padre | `output()` en Buscador (`buscar`), ClienteForm (`guardado`, `cancelado`), Modal (`cerrar`) |
| Comunicación por servicio | `NotificacionService` + `Toast` |
| Proyección de contenido | `<ng-content>` en Modal |
| Servicios + HttpClient | `core/services/*.service.ts` |
| Routing | `app.routes.ts`: rutas hijas, `:id`, lazy loading, guards, títulos |
| Formularios reactivos | Login, Producto, Categoría, Cliente, Usuario (validaciones + errores del servidor) |
| CRUD | Productos, Categorías, Clientes, Usuarios |
| Seguridad | JWT en localStorage, interceptor, guards por rol |
| Estilos | `styles.css` (variables CSS, diseño responsive) + estilos por componente |
| Tienda en línea | `layout/tienda-layout` + `pages/tienda/*`: catálogo con filtros en la URL, carrito (`CarritoService` + localStorage), checkout, mis pedidos |
| Guards por rol | `personalGuard`, `adminGuard`, `clienteGuard` (pide login y vuelve con `?volver=`), `invitadoGuard` |
| Validaciones condicionales | Checkout: la dirección es obligatoria solo con delivery y el N.° de operación solo con Yape |
| Signals | Estado con `signal()` y `computed()` (Angular 21 sin Zone.js) |
