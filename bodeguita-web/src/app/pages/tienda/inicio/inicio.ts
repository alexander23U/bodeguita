import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { TiendaService } from '../../../core/services/tienda.service';
import { ProductoCard } from '../../../shared/components/producto-card/producto-card';
import { SolesPipe } from '../../../shared/pipes/soles.pipe';

const ICONOS: Record<string, string> = {
  Abarrotes: '🌾', Bebidas: '🥤', 'Lácteos': '🧀', Limpieza: '🧴', 'Snacks y golosinas': '🍪', 'Panadería': '🥖',
};

/** Página de inicio de la tienda: banner, beneficios, categorías, ofertas y más vendidos. */
@Component({
  selector: 'app-inicio',
  imports: [RouterLink, ProductoCard, SolesPipe],
  templateUrl: './inicio.html',
  styleUrl: './inicio.css',
})
export class Inicio {
  private readonly tienda = inject(TiendaService);

  protected readonly config = toSignal(this.tienda.config$);
  protected readonly categorias = toSignal(this.tienda.categorias$, { initialValue: [] });
  protected readonly ofertas = toSignal(this.tienda.productos({ ofertas: true }), { initialValue: null });
  protected readonly masVendidos = toSignal(this.tienda.masVendidos(4), { initialValue: null });

  icono(nombre: string): string {
    return ICONOS[nombre] ?? '🛒';
  }
}
