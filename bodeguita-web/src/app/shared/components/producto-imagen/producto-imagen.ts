import { Component, computed, input, signal } from '@angular/core';
import { environment } from '../../../../environments/environment';

const ICONOS: Record<string, string> = {
  Abarrotes: '🌾', Bebidas: '🥤', 'Lácteos': '🧀', Limpieza: '🧴', 'Snacks y golosinas': '🍪', 'Panadería': '🥖',
};

/**
 * Muestra la foto del producto o, si no tiene (o falla la carga),
 * un ícono según su categoría. Se reutiliza en la lista, el formulario y el punto de venta.
 */
@Component({
  selector: 'app-producto-imagen',
  template: `
    @if (src() && src() !== urlFallida()) {
      <img [src]="src()" [alt]="alt()" [style.width.px]="tamanio()" [style.height.px]="tamanio()"
           loading="lazy" (error)="urlFallida.set(src())" />
    } @else {
      <span class="icono" [style.width.px]="tamanio()" [style.height.px]="tamanio()"
            [style.font-size.px]="tamanio() * 0.5" aria-hidden="true">{{ icono() }}</span>
    }
  `,
  styles: `
    :host { display: inline-flex; flex-shrink: 0; }
    img { object-fit: cover; border-radius: 10px; background: #fff; border: 1px solid var(--borde); }
    .icono { display: grid; place-items: center; border-radius: 10px; background: var(--primario-suave); }
  `,
})
export class ProductoImagen {
  /** Ruta que devuelve la API (/uploads/productos/...) o una URL local (vista previa). */
  readonly url = input<string | null>(null);
  readonly categoria = input<string>('');
  readonly alt = input<string>('');
  readonly tamanio = input(44);
  /** Si la imagen no carga, se muestra el ícono (y se vuelve a intentar si cambia la URL). */
  protected readonly urlFallida = signal<string | null>(null);

  protected readonly src = computed(() => {
    const url = this.url();
    if (!url) return null;
    return url.startsWith('/uploads') ? environment.serverUrl + url : url;
  });
  protected readonly icono = computed(() => ICONOS[this.categoria()] ?? '📦');
}
