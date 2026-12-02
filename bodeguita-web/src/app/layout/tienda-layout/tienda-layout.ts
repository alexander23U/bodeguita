import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { CarritoService } from '../../core/services/carrito.service';
import { TiendaService } from '../../core/services/tienda.service';
import { ProductoImagen } from '../../shared/components/producto-imagen/producto-imagen';
import { SolesPipe } from '../../shared/pipes/soles.pipe';

const ICONOS: Record<string, string> = {
  Abarrotes: '🌾', Bebidas: '🥤', 'Lácteos': '🧀', Limpieza: '🧴', 'Snacks y golosinas': '🍪', 'Panadería': '🥖',
};

/** Estructura de la TIENDA EN LÍNEA: cabecera, categorías, contenido, pie, carrito lateral y WhatsApp. */
@Component({
  selector: 'app-tienda-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, SolesPipe, ProductoImagen],
  templateUrl: './tienda-layout.html',
  styleUrl: './tienda-layout.css',
})
export class TiendaLayout {
  protected readonly auth = inject(AuthService);
  protected readonly carrito = inject(CarritoService);
  private readonly tienda = inject(TiendaService);
  private readonly router = inject(Router);

  protected readonly config = toSignal(this.tienda.config$);
  protected readonly categorias = toSignal(this.tienda.categorias$, { initialValue: [] });
  protected readonly menuCuenta = signal(false);
  protected readonly anio = new Date().getFullYear();

  protected readonly faltaParaEnvioGratis = computed(() => {
    const desde = this.config()?.deliveryGratisDesde ?? 0;
    return Math.max(0, desde - this.carrito.subtotal());
  });

  protected readonly enlaceWhatsapp = computed(() => {
    const texto = encodeURIComponent('Hola Mi Bodeguita 👋, quisiera hacer una consulta.');
    const numero = this.config()?.whatsapp;
    return numero ? `https://wa.me/${numero}?text=${texto}` : `https://wa.me/?text=${texto}`;
  });

  icono(categoria: string): string {
    return ICONOS[categoria] ?? '🛒';
  }

  buscar(evento: Event, input: HTMLInputElement): void {
    evento.preventDefault();
    this.router.navigate(['/productos'], { queryParams: { buscar: input.value.trim() || null } });
  }

  irACheckout(): void {
    this.carrito.abierto.set(false);
    this.router.navigate(['/checkout']);
  }

  cerrarSesion(): void {
    this.menuCuenta.set(false);
    this.auth.logout();
  }
}
