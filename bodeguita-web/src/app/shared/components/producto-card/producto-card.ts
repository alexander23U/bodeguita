import { Component, computed, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Producto } from '../../../core/models/models';
import { CarritoService } from '../../../core/services/carrito.service';
import { NotificacionService } from '../../../core/services/notificacion.service';
import { SolesPipe } from '../../pipes/soles.pipe';
import { ProductoImagen } from '../producto-imagen/producto-imagen';

/**
 * Tarjeta de producto de la tienda (reutilizable en inicio, catálogo y detalle).
 * Recibe el producto con input() y usa el CarritoService compartido.
 */
@Component({
  selector: 'app-producto-card',
  imports: [RouterLink, SolesPipe, ProductoImagen],
  template: `
    <article class="card" [class.card--agotado]="agotado()">
      <a class="card__imagen" [routerLink]="['/producto', producto().id]">
        @if (producto().descuento > 0) {
          <span class="card__oferta">-{{ producto().descuento }}%</span>
        }
        @if (agotado()) {
          <span class="card__agotado">Agotado</span>
        }
        <app-producto-imagen [url]="producto().imagenUrl" [categoria]="producto().categoriaNombre"
                             [alt]="producto().nombre" [tamanio]="140" />
      </a>
      <div class="card__cuerpo">
        <span class="card__categoria">{{ producto().categoriaNombre }}</span>
        <a class="card__nombre" [routerLink]="['/producto', producto().id]">{{ producto().nombre }}</a>
        <div class="card__precios">
          <strong>{{ producto().precioFinal | soles }}</strong>
          @if (producto().descuento > 0) {
            <s>{{ producto().precio | soles }}</s>
          }
        </div>
        @if (!agotado() && producto().stock <= 5) {
          <span class="card__pocos">¡Quedan {{ producto().stock }}!</span>
        }
      </div>
      <div class="card__accion">
        @if (enCarrito() > 0) {
          <div class="stepper">
            <button type="button" (click)="cambiar(-1)" aria-label="Quitar uno">−</button>
            <span>{{ enCarrito() }}</span>
            <button type="button" (click)="cambiar(1)" aria-label="Agregar uno">+</button>
          </div>
        } @else {
          <button type="button" class="btn btn--primario btn--bloque" [disabled]="agotado()" (click)="agregar()">
            {{ agotado() ? 'Sin stock' : '🛒 Agregar' }}
          </button>
        }
      </div>
    </article>
  `,
  styleUrl: './producto-card.css',
})
export class ProductoCard {
  private readonly carrito = inject(CarritoService);
  private readonly notificacion = inject(NotificacionService);

  readonly producto = input.required<Producto>();

  protected readonly agotado = computed(() => this.producto().stock <= 0);
  protected readonly enCarrito = computed(() => this.carrito.cantidadDe(this.producto().id));

  agregar(): void {
    if (this.carrito.agregar(this.producto())) {
      this.notificacion.exito(`${this.producto().nombre} agregado al carrito`);
    } else {
      this.notificacion.info('No hay más stock disponible');
    }
  }

  cambiar(delta: number): void {
    const nueva = this.enCarrito() + delta;
    if (nueva > this.producto().stock) {
      this.notificacion.info(`Solo hay ${this.producto().stock} unidades disponibles`);
      return;
    }
    this.carrito.cambiarCantidad(this.producto().id, nueva);
  }
}
