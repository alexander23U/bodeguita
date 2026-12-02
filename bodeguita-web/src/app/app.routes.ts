import { Routes } from '@angular/router';
import { adminGuard, clienteGuard, invitadoGuard, personalGuard } from './core/guards/auth.guards';
import { Shell } from './layout/shell/shell';
import { TiendaLayout } from './layout/tienda-layout/tienda-layout';
import { Login } from './pages/login/login';
import { Dashboard } from './pages/dashboard/dashboard';
import { Inicio } from './pages/tienda/inicio/inicio';

/**
 * ROUTING de la aplicación (una sola app Angular):
 *  - "/"       TIENDA EN LÍNEA pública (visitantes y clientes).
 *  - "/admin"  PANEL de la bodega (ADMIN y VENDEDOR), protegido con personalGuard.
 * Las páginas se cargan bajo demanda (lazy loading con loadComponent).
 */
export const routes: Routes = [
  // ===================== Acceso =====================
  { path: 'login', component: Login, canActivate: [invitadoGuard], title: 'Iniciar sesión | Mi Bodeguita' },
  {
    path: 'registro',
    canActivate: [invitadoGuard],
    title: 'Crear cuenta | Mi Bodeguita',
    loadComponent: () => import('./pages/registro/registro').then((m) => m.Registro),
  },
  {
    path: 'recuperar',
    canActivate: [invitadoGuard],
    title: 'Recuperar contraseña | Mi Bodeguita',
    loadComponent: () => import('./pages/recuperar/recuperar').then((m) => m.Recuperar),
  },

  // ===================== Panel de la bodega =====================
  {
    path: 'admin',
    component: Shell,
    canActivate: [personalGuard],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      { path: 'dashboard', component: Dashboard, title: 'Panel | Mi Bodeguita' },
      {
        path: 'venta',
        title: 'Punto de venta | Mi Bodeguita',
        loadComponent: () => import('./pages/ventas/punto-venta/punto-venta').then((m) => m.PuntoVenta),
      },
      {
        path: 'ventas',
        title: 'Ventas | Mi Bodeguita',
        loadComponent: () => import('./pages/ventas/historial/historial').then((m) => m.Historial),
      },
      {
        path: 'pedidos',
        title: 'Pedidos web | Mi Bodeguita',
        loadComponent: () => import('./pages/pedidos-admin/pedidos-admin').then((m) => m.PedidosAdmin),
      },
      {
        path: 'productos',
        title: 'Productos | Mi Bodeguita',
        loadComponent: () => import('./pages/productos/producto-lista/producto-lista').then((m) => m.ProductoLista),
      },
      {
        path: 'productos/nuevo',
        title: 'Nuevo producto | Mi Bodeguita',
        canActivate: [adminGuard],
        loadComponent: () => import('./pages/productos/producto-form/producto-form').then((m) => m.ProductoForm),
      },
      {
        path: 'productos/:id/editar',
        title: 'Editar producto | Mi Bodeguita',
        canActivate: [adminGuard],
        loadComponent: () => import('./pages/productos/producto-form/producto-form').then((m) => m.ProductoForm),
      },
      {
        path: 'categorias',
        title: 'Categorías | Mi Bodeguita',
        loadComponent: () => import('./pages/categorias/categorias').then((m) => m.Categorias),
      },
      {
        path: 'clientes',
        title: 'Clientes | Mi Bodeguita',
        loadComponent: () => import('./pages/clientes/cliente-lista/cliente-lista').then((m) => m.ClienteLista),
      },
      {
        path: 'perfil',
        title: 'Mi perfil | Mi Bodeguita',
        loadComponent: () => import('./pages/perfil/perfil').then((m) => m.Perfil),
      },
      {
        path: 'usuarios',
        title: 'Usuarios | Mi Bodeguita',
        canActivate: [adminGuard],
        loadComponent: () => import('./pages/usuarios/usuarios').then((m) => m.Usuarios),
      },
    ],
  },

  // ===================== Tienda en línea (pública) =====================
  {
    path: '',
    component: TiendaLayout,
    children: [
      { path: '', component: Inicio, title: 'Mi Bodeguita | Tu bodega de confianza en Cajamarca' },
      {
        path: 'productos',
        title: 'Productos | Mi Bodeguita',
        loadComponent: () => import('./pages/tienda/catalogo/catalogo').then((m) => m.Catalogo),
      },
      {
        path: 'producto/:id',
        title: 'Producto | Mi Bodeguita',
        loadComponent: () => import('./pages/tienda/producto-detalle/producto-detalle').then((m) => m.ProductoDetalle),
      },
      {
        path: 'carrito',
        title: 'Mi carrito | Mi Bodeguita',
        loadComponent: () => import('./pages/tienda/carrito/carrito').then((m) => m.Carrito),
      },
      // Requieren cuenta de cliente
      {
        path: 'checkout',
        title: 'Finalizar compra | Mi Bodeguita',
        canActivate: [clienteGuard],
        loadComponent: () => import('./pages/tienda/checkout/checkout').then((m) => m.Checkout),
      },
      {
        path: 'mis-pedidos',
        title: 'Mis pedidos | Mi Bodeguita',
        canActivate: [clienteGuard],
        loadComponent: () => import('./pages/tienda/mis-pedidos/mis-pedidos').then((m) => m.MisPedidos),
      },
      {
        path: 'mi-cuenta',
        title: 'Mi cuenta | Mi Bodeguita',
        canActivate: [clienteGuard],
        loadComponent: () => import('./pages/tienda/mi-cuenta/mi-cuenta').then((m) => m.MiCuenta),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
