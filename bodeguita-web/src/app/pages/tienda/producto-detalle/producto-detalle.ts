import { Component, effect, inject, input, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { Producto } from '../../../core/models/models';
import { CarritoService } from '../../../core/services/carrito.service';
import { NotificacionService } from '../../../core/services/notificacion.service';
import { TiendaService } from '../../../core/services/tienda.service';
import { mensajeError } from '../../../core/utils/errores';
import { ProductoCard } from '../../../shared/components/producto-card/producto-card';
import { ProductoImagen } from '../../../shared/components/producto-imagen/producto-imagen';
import { SolesPipe } from '../../../shared/pipes/soles.pipe';

/** Ficha del producto: foto grande, precio, cantidad y productos relacionados. */
@Component({
  selector: 'app-producto-detalle',
  imports: [RouterLink, SolesPipe, ProductoImagen, ProductoCard],
  templateUrl: './producto-detalle.html',
  styleUrl: './producto-detalle.css',
})
export class ProductoDetalle {
  private readonly tienda = inject(TiendaService);
  private readonly carrito = inject(CarritoService);
  private readonly notificacion = inject(NotificacionService);
  private readonly router = inject(Router);

  readonly id = input.required<string>();

  protected readonly producto = signal<Producto | null>(null);
  protected readonly relacionados = signal<Producto[]>([]);
  protected readonly cantidad = signal(1);
  protected readonly noEncontrado = signal(false);

  constructor() {
    effect(() => {
      const id = Number(this.id());
      this.producto.set(null);
      this.cantidad.set(1);
      this.tienda.producto(id).subscribe({
        next: (p) => {
          this.producto.set(p);
          this.tienda.productos({ categoriaId: p.categoriaId }).subscribe((lista) =>
            this.relacionados.set(lista.filter((x) => x.id !== p.id).slice(0, 4)),
          );
        },
        error: (e) => {
          this.noEncontrado.set(true);
          this.notificacion.error(mensajeError(e));
        },
      });
    });
  }

  cambiarCantidad(delta: number): void {
    const p = this.producto();
    if (!p) return;
    this.cantidad.set(Math.min(Math.max(1, this.cantidad() + delta), Math.max(1, p.stock - this.carrito.cantidadDe(p.id))));
  }

  agregar(irAlCarrito = false): void {
    const p = this.producto();
    if (!p) return;
    if (!this.carrito.agregar(p, this.cantidad())) {
      this.notificacion.info(`Solo hay ${p.stock} unidades y ya tienes ${this.carrito.cantidadDe(p.id)} en el carrito`);
      return;
    }
    this.notificacion.exito(`${this.cantidad()} × ${p.nombre} agregado al carrito`);
    if (irAlCarrito) this.router.navigate(['/carrito']);
  }
}
