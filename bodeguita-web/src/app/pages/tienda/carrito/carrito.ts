import { Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { CarritoService } from '../../../core/services/carrito.service';
import { TiendaService } from '../../../core/services/tienda.service';
import { ProductoImagen } from '../../../shared/components/producto-imagen/producto-imagen';
import { SolesPipe } from '../../../shared/pipes/soles.pipe';

/** Página del carrito: se puede ver sin cuenta; para comprar hay que iniciar sesión. */
@Component({
  selector: 'app-carrito',
  imports: [RouterLink, SolesPipe, ProductoImagen],
  templateUrl: './carrito.html',
  styleUrl: './carrito.css',
})
export class Carrito {
  protected readonly carrito = inject(CarritoService);
  protected readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly config = toSignal(inject(TiendaService).config$);

  protected readonly faltaParaEnvioGratis = computed(() =>
    Math.max(0, (this.config()?.deliveryGratisDesde ?? 0) - this.carrito.subtotal()),
  );

  continuar(): void {
    this.router.navigate(['/checkout']); // clienteGuard pide iniciar sesión si hace falta
  }
}
