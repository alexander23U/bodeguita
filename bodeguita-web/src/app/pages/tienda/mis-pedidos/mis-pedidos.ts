import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { EstadoPedido, Pedido } from '../../../core/models/models';
import { NotificacionService } from '../../../core/services/notificacion.service';
import { PedidoService } from '../../../core/services/pedido.service';
import { mensajeError } from '../../../core/utils/errores';
import { SolesPipe } from '../../../shared/pipes/soles.pipe';

export const PASOS_PEDIDO: { estado: EstadoPedido; texto: string; icono: string }[] = [
  { estado: 'PENDIENTE', texto: 'Recibido', icono: '📝' },
  { estado: 'CONFIRMADO', texto: 'Confirmado', icono: '✅' },
  { estado: 'LISTO', texto: 'Listo / en camino', icono: '📦' },
  { estado: 'ENTREGADO', texto: 'Entregado', icono: '🏠' },
];

/** Historial de pedidos del cliente con su línea de tiempo de estados. */
@Component({
  selector: 'app-mis-pedidos',
  imports: [RouterLink, SolesPipe, DatePipe],
  templateUrl: './mis-pedidos.html',
  styleUrl: './mis-pedidos.css',
})
export class MisPedidos {
  private readonly servicio = inject(PedidoService);
  private readonly notificacion = inject(NotificacionService);

  protected readonly pasos = PASOS_PEDIDO;
  protected readonly pedidos = signal<Pedido[] | null>(null);
  protected readonly abierto = signal<number | null>(null);

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.servicio.misPedidos().subscribe({
      next: (lista) => {
        this.pedidos.set(lista);
        if (lista.length && this.abierto() === null) this.abierto.set(lista[0].id);
      },
      error: (e) => this.notificacion.error(mensajeError(e)),
    });
  }

  indice(estado: EstadoPedido): number {
    return this.pasos.findIndex((p) => p.estado === estado);
  }

  alternar(id: number): void {
    this.abierto.set(this.abierto() === id ? null : id);
  }

  cancelar(p: Pedido): void {
    if (!confirm(`¿Cancelar el pedido ${p.codigo}?`)) return;
    this.servicio.cancelar(p.id).subscribe({
      next: (actualizado) => {
        this.pedidos.update((l) => l?.map((x) => (x.id === actualizado.id ? actualizado : x)) ?? null);
        this.notificacion.exito(`Pedido ${p.codigo} cancelado`);
      },
      error: (e) => this.notificacion.error(mensajeError(e)),
    });
  }
}
