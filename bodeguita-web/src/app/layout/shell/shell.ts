import { Component, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { SiRolDirective } from '../../shared/directives/si-rol.directive';

interface Enlace {
  ruta: string;
  texto: string;
  icono: string;
  soloAdmin?: boolean;
}

/** Estructura principal de la aplicación: menú lateral + cabecera + contenido (router-outlet). */
@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, SiRolDirective],
  templateUrl: './shell.html',
  styleUrl: './shell.css',
})
export class Shell {
  protected readonly auth = inject(AuthService);
  protected readonly menuAbierto = signal(false);

  protected readonly enlaces: Enlace[] = [
    { ruta: '/admin/dashboard', texto: 'Panel principal', icono: '🏠' },
    { ruta: '/admin/venta', texto: 'Punto de venta', icono: '🛒' },
    { ruta: '/admin/ventas', texto: 'Historial de ventas', icono: '🧾' },
    { ruta: '/admin/productos', texto: 'Productos', icono: '📦' },
    { ruta: '/admin/categorias', texto: 'Categorías', icono: '🏷️' },
    { ruta: '/admin/pedidos', texto: 'Pedidos web', icono: '🛍️' },
    { ruta: '/admin/clientes', texto: 'Clientes', icono: '👥' },
    { ruta: '/admin/perfil', texto: 'Mi perfil', icono: '👤' },
  ];

  cerrarSesion(): void {
    this.auth.logout();
  }
}
