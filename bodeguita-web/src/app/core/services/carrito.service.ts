import { Injectable, computed, effect, signal } from '@angular/core';
import { ItemCarrito, Producto } from '../models/models';

/**
 * Carrito de compras de la tienda.
 * Funciona sin iniciar sesión y se guarda en el navegador (localStorage),
 * así no se pierde al recargar. Todo el estado es reactivo con signals.
 */
@Injectable({ providedIn: 'root' })
export class CarritoService {
  private readonly CLAVE = 'bodeguita_carrito';

  readonly items = signal<ItemCarrito[]>(this.leer());
  readonly abierto = signal(false); // panel lateral

  readonly cantidadTotal = computed(() => this.items().reduce((s, i) => s + i.cantidad, 0));
  readonly subtotal = computed(() => this.redondear(this.items().reduce((s, i) => s + i.precioFinal * i.cantidad, 0)));
  readonly ahorro = computed(() =>
    this.redondear(this.items().reduce((s, i) => s + (i.precio - i.precioFinal) * i.cantidad, 0)),
  );

  constructor() {
    // Cada cambio del carrito se guarda automáticamente
    effect(() => {
      try {
        localStorage.setItem(this.CLAVE, JSON.stringify(this.items()));
      } catch {
        /* almacenamiento no disponible */
      }
    });
  }

  cantidadDe(productoId: number): number {
    return this.items().find((i) => i.productoId === productoId)?.cantidad ?? 0;
  }

  /** @returns false si no hay stock suficiente */
  agregar(p: Producto, cantidad = 1): boolean {
    const actual = this.cantidadDe(p.id);
    if (actual + cantidad > p.stock) return false;
    if (actual > 0) {
      this.items.update((lista) => lista.map((i) => (i.productoId === p.id ? { ...i, cantidad: i.cantidad + cantidad, stock: p.stock } : i)));
    } else {
      this.items.update((lista) => [
        ...lista,
        {
          productoId: p.id, nombre: p.nombre, categoria: p.categoriaNombre, imagenUrl: p.imagenUrl,
          precio: p.precio, precioFinal: p.precioFinal, stock: p.stock, cantidad,
        },
      ]);
    }
    return true;
  }

  cambiarCantidad(productoId: number, cantidad: number): void {
    if (cantidad <= 0) {
      this.quitar(productoId);
      return;
    }
    this.items.update((lista) =>
      lista.map((i) => (i.productoId === productoId ? { ...i, cantidad: Math.min(cantidad, i.stock) } : i)),
    );
  }

  quitar(productoId: number): void {
    this.items.update((lista) => lista.filter((i) => i.productoId !== productoId));
  }

  vaciar(): void {
    this.items.set([]);
  }

  private leer(): ItemCarrito[] {
    try {
      return JSON.parse(localStorage.getItem(this.CLAVE) ?? '[]') as ItemCarrito[];
    } catch {
      return [];
    }
  }

  private redondear(n: number): number {
    return Math.round(n * 100) / 100;
  }
}
