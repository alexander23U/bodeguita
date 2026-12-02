import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Producto, ProductoVendido, Resumen, Venta } from '../../core/models/models';
import { AuthService } from '../../core/services/auth.service';
import { NotificacionService } from '../../core/services/notificacion.service';
import { ProductoService } from '../../core/services/producto.service';
import { ReporteService } from '../../core/services/reporte.service';
import { VentaService } from '../../core/services/venta.service';
import { mensajeError } from '../../core/utils/errores';
import { StatCard } from '../../shared/components/stat-card/stat-card';
import { SiRolDirective } from '../../shared/directives/si-rol.directive';
import { StockBajoDirective } from '../../shared/directives/stock-bajo.directive';
import { SolesPipe } from '../../shared/pipes/soles.pipe';

@Component({
  selector: 'app-dashboard',
  imports: [StatCard, StockBajoDirective, SiRolDirective, SolesPipe, DatePipe, RouterLink],
  templateUrl: './dashboard.html',
  styles: `
    .bloques { margin-top: 20px; }
    .top li { display: flex; justify-content: space-between; gap: 10px; padding: 9px 0; border-bottom: 1px solid var(--borde); }
    .top li:last-child { border-bottom: 0; }
    .top ol { margin: 0; padding: 0; list-style: none; }
    .barra-progreso { height: 6px; background: var(--primario-suave); border-radius: 99px; margin-top: 5px; }
    .barra-progreso span { display: block; height: 100%; background: var(--primario); border-radius: 99px; }
    .cabecera-bloque { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
    .cabecera-bloque h2 { margin: 0; }
  `,
})
export class Dashboard implements OnInit {
  protected readonly auth = inject(AuthService);
  private readonly reporteService = inject(ReporteService);
  private readonly productoService = inject(ProductoService);
  private readonly ventaService = inject(VentaService);
  private readonly notificacion = inject(NotificacionService);

  protected readonly resumen = signal<Resumen | null>(null);
  protected readonly stockBajo = signal<Producto[]>([]);
  protected readonly topProductos = signal<ProductoVendido[]>([]);
  protected readonly ultimasVentas = signal<Venta[]>([]);
  protected readonly hoy = new Date();

  ngOnInit(): void {
    this.reporteService.resumen().subscribe({
      next: (r) => this.resumen.set(r),
      error: (e) => this.notificacion.error(mensajeError(e)),
    });
    this.productoService.stockBajo().subscribe((p) => this.stockBajo.set(p));
    this.ventaService.listar().subscribe((v) => this.ultimasVentas.set(v.slice(0, 5)));
    if (this.auth.esAdmin()) {
      this.reporteService.topProductos(5).subscribe((t) => this.topProductos.set(t));
    }
  }

  porcentaje(item: ProductoVendido): number {
    const maximo = this.topProductos()[0]?.cantidadVendida ?? 1;
    return Math.round((item.cantidadVendida / maximo) * 100);
  }
}
