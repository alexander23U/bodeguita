import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Venta } from '../../../core/models/models';
import { NotificacionService } from '../../../core/services/notificacion.service';
import { VentaService } from '../../../core/services/venta.service';
import { mensajeError } from '../../../core/utils/errores';
import { SiRolDirective } from '../../../shared/directives/si-rol.directive';
import { SolesPipe } from '../../../shared/pipes/soles.pipe';

/** Historial de ventas con filtro por fechas (JPQL BETWEEN) y anulación (transacción, solo ADMIN). */
@Component({
  selector: 'app-historial',
  imports: [FormsModule, DatePipe, SolesPipe, SiRolDirective],
  templateUrl: './historial.html',
  styles: `
    .detalle td { background: #fafaf9; }
    .detalle table { background: transparent; }
    .detalle th { background: transparent; }
    tr.fila { cursor: pointer; }
    tr.fila td:first-child { white-space: nowrap; }
    tr.anulada td { color: var(--texto-suave); text-decoration: line-through; }
    tr.anulada td:last-child, tr.anulada td:nth-child(6) { text-decoration: none; }
  `,
})
export class Historial implements OnInit {
  private readonly ventaService = inject(VentaService);
  private readonly notificacion = inject(NotificacionService);

  protected readonly ventas = signal<Venta[]>([]);
  protected readonly cargando = signal(true);
  protected readonly expandida = signal<number | null>(null);
  protected desde = this.fecha(-30);
  protected hasta = this.fecha(0);

  protected readonly totalPeriodo = computed(() =>
    this.ventas().filter((v) => v.estado === 'REGISTRADA').reduce((s, v) => s + v.total, 0),
  );
  protected readonly anuladas = computed(() => this.ventas().filter((v) => v.estado === 'ANULADA').length);

  ngOnInit(): void {
    this.filtrar();
  }

  filtrar(): void {
    this.cargar(this.desde, this.hasta);
  }

  verTodas(): void {
    this.cargar();
  }

  private cargar(desde?: string, hasta?: string): void {
    this.cargando.set(true);
    this.ventaService.listar(desde, hasta).subscribe({
      next: (v) => {
        this.ventas.set(v);
        this.cargando.set(false);
      },
      error: (e) => {
        this.notificacion.error(mensajeError(e));
        this.cargando.set(false);
      },
    });
  }

  alternar(venta: Venta): void {
    this.expandida.set(this.expandida() === venta.id ? null : venta.id);
  }

  anular(venta: Venta, evento: Event): void {
    evento.stopPropagation();
    if (!confirm(`¿Anular la venta ${venta.comprobante}? Se devolverá el stock de sus productos.`)) return;
    this.ventaService.anular(venta.id).subscribe({
      next: (v) => {
        this.notificacion.exito(`Venta ${v.comprobante} anulada y stock devuelto`);
        this.ventas.update((lista) => lista.map((x) => (x.id === v.id ? v : x)));
      },
      error: (e) => this.notificacion.error(mensajeError(e)),
    });
  }

  private fecha(dias: number): string {
    const d = new Date();
    d.setDate(d.getDate() + dias);
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  }
}
