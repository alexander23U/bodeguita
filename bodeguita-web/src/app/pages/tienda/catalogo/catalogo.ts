import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { Router, RouterLink } from '@angular/router';
import { Producto } from '../../../core/models/models';
import { NotificacionService } from '../../../core/services/notificacion.service';
import { TiendaService } from '../../../core/services/tienda.service';
import { mensajeError } from '../../../core/utils/errores';
import { ProductoCard } from '../../../shared/components/producto-card/producto-card';

/**
 * Catálogo de la tienda con filtros.
 * Los filtros viven en la URL (?buscar=&categoriaId=&ofertas=&orden=) y llegan
 * como input() gracias a withComponentInputBinding: se pueden compartir o guardar.
 */
@Component({
  selector: 'app-catalogo',
  imports: [RouterLink, ProductoCard],
  templateUrl: './catalogo.html',
  styleUrl: './catalogo.css',
})
export class Catalogo {
  private readonly tienda = inject(TiendaService);
  private readonly router = inject(Router);
  private readonly notificacion = inject(NotificacionService);

  // Parámetros de la URL
  readonly buscar = input<string>();
  readonly categoriaId = input<string>();
  readonly ofertas = input<string>();
  readonly orden = input<string>();

  protected readonly categorias = toSignal(this.tienda.categorias$, { initialValue: [] });
  protected readonly productos = signal<Producto[]>([]);
  protected readonly cargando = signal(true);

  protected readonly categoriaActual = computed(() =>
    this.categorias().find((c) => String(c.id) === this.categoriaId()) ?? null,
  );
  protected readonly titulo = computed(() => {
    if (this.buscar()) return `Resultados para "${this.buscar()}"`;
    if (this.ofertas() === 'true') return '🔥 Ofertas de la semana';
    return this.categoriaActual()?.nombre ?? 'Todos los productos';
  });

  constructor() {
    // Cada vez que cambian los parámetros de la URL se vuelve a consultar la API
    effect(() => {
      const filtro = {
        buscar: this.buscar(),
        categoriaId: this.categoriaId() ? Number(this.categoriaId()) : null,
        ofertas: this.ofertas() === 'true',
        orden: this.orden(),
      };
      this.cargando.set(true);
      this.tienda.productos(filtro).subscribe({
        next: (lista) => {
          this.productos.set(lista);
          this.cargando.set(false);
        },
        error: (e) => {
          this.notificacion.error(mensajeError(e));
          this.cargando.set(false);
        },
      });
    });
  }

  /** Cambia un filtro manteniendo los demás en la URL. */
  filtrar(cambios: Record<string, string | number | boolean | null>): void {
    this.router.navigate(['/productos'], { queryParams: cambios, queryParamsHandling: 'merge' });
  }

  limpiar(): void {
    this.router.navigate(['/productos']);
  }
}
