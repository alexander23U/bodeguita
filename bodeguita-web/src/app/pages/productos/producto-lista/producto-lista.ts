import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Categoria, Producto } from '../../../core/models/models';
import { AuthService } from '../../../core/services/auth.service';
import { CategoriaService } from '../../../core/services/categoria.service';
import { NotificacionService } from '../../../core/services/notificacion.service';
import { ProductoService } from '../../../core/services/producto.service';
import { mensajeError } from '../../../core/utils/errores';
import { Buscador } from '../../../shared/components/buscador/buscador';
import { ProductoImagen } from '../../../shared/components/producto-imagen/producto-imagen';
import { SiRolDirective } from '../../../shared/directives/si-rol.directive';
import { StockBajoDirective } from '../../../shared/directives/stock-bajo.directive';
import { SolesPipe } from '../../../shared/pipes/soles.pipe';

/** Listado de productos con búsqueda (JPQL LIKE) y filtro por categoría (Named Query). */
@Component({
  selector: 'app-producto-lista',
  imports: [FormsModule, RouterLink, Buscador, ProductoImagen, SolesPipe, StockBajoDirective, SiRolDirective],
  templateUrl: './producto-lista.html',
})
export class ProductoLista implements OnInit {
  private readonly productoService = inject(ProductoService);
  private readonly categoriaService = inject(CategoriaService);
  private readonly notificacion = inject(NotificacionService);
  protected readonly auth = inject(AuthService);

  protected readonly productos = signal<Producto[]>([]);
  protected readonly categorias = signal<Categoria[]>([]);
  protected readonly cargando = signal(true);
  protected readonly texto = signal('');
  protected readonly categoriaId = signal<number | null>(null);
  protected readonly soloStockBajo = signal(false);

  /** Filtro local adicional (stock bajo) sobre lo que devolvió la API. */
  protected readonly visibles = computed(() =>
    this.soloStockBajo() ? this.productos().filter((p) => p.stockBajo) : this.productos(),
  );
  protected readonly totalStockBajo = computed(() => this.productos().filter((p) => p.stockBajo).length);

  ngOnInit(): void {
    this.categoriaService.listar().subscribe((c) => this.categorias.set(c));
    this.cargar();
  }

  /** Recibe el texto emitido por el componente hijo app-buscador (output). */
  alBuscar(texto: string): void {
    this.texto.set(texto);
    if (texto) this.categoriaId.set(null);
    this.cargar();
  }

  alCambiarCategoria(id: number | null): void {
    this.categoriaId.set(id);
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    this.productoService.listar({ buscar: this.texto(), categoriaId: this.categoriaId() }).subscribe({
      next: (lista) => {
        this.productos.set(lista);
        this.cargando.set(false);
      },
      error: (e) => {
        this.notificacion.error(mensajeError(e));
        this.cargando.set(false);
      },
    });
  }

  eliminar(producto: Producto): void {
    if (!confirm(`¿Eliminar "${producto.nombre}"?`)) return;
    this.productoService.eliminar(producto.id).subscribe({
      next: () => {
        this.notificacion.exito('Producto eliminado');
        this.cargar();
      },
      error: (e) => this.notificacion.error(mensajeError(e)),
    });
  }
}
