import { DatePipe } from '@angular/common';
import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { EstadoPedido, Pedido } from '../../core/models/models';
import { NotificacionService } from '../../core/services/notificacion.service';
import { PedidoService } from '../../core/services/pedido.service';
import { mensajeError } from '../../core/utils/errores';
import { Modal } from '../../shared/components/modal/modal';
import { SolesPipe } from '../../shared/pipes/soles.pipe';

interface Accion {
  estado: EstadoPedido;
  texto: string;
  clase: string;
}

/**
 * Gestión de los pedidos de la tienda en línea (ADMIN y VENDEDOR).
 * Flujo: PENDIENTE → CONFIRMADO → LISTO → ENTREGADO (emite la boleta/factura).
 */
@Component({
  selector: 'app-pedidos-admin',
  imports: [DatePipe, FormsModule, SolesPipe, Modal],
  templateUrl: './pedidos-admin.html',
  styleUrl: './pedidos-admin.css',
})
export class PedidosAdmin {
  private readonly servicio = inject(PedidoService);
  private readonly notificacion = inject(NotificacionService);

  protected readonly pestanas: { estado: EstadoPedido | null; texto: string }[] = [
    { estado: 'PENDIENTE', texto: '🕒 Pendientes' },
    { estado: 'CONFIRMADO', texto: '✅ Confirmados' },
    { estado: 'LISTO', texto: '📦 Listos' },
    { estado: 'ENTREGADO', texto: '🏠 Entregados' },
    { estado: 'CANCELADO', texto: '✕ Cancelados' },
    { estado: null, texto: 'Todos' },
  ];

  protected readonly todos = signal<Pedido[]>([]);
  protected readonly filtro = signal<EstadoPedido | null>('PENDIENTE');
  protected readonly cargando = signal(true);
  protected readonly seleccionado = signal<Pedido | null>(null);
  protected readonly cancelando = signal<Pedido | null>(null);
  protected readonly procesando = signal(false);
  protected motivo = '';

  protected readonly lista = computed(() => {
    const f = this.filtro();
    return f ? this.todos().filter((p) => p.estado === f) : this.todos();
  });

  constructor() {
    this.cargar();
    // Actualiza la bandeja cada 30 s para ver los pedidos nuevos
    const intervalo = setInterval(() => this.cargar(true), 30000);
    inject(DestroyRef).onDestroy(() => clearInterval(intervalo));
  }

  cargar(silencioso = false): void {
    if (!silencioso) this.cargando.set(true);
    this.servicio.listar().subscribe({
      next: (l) => {
        this.todos.set(l);
        this.cargando.set(false);
        const sel = this.seleccionado();
        if (sel) this.seleccionado.set(l.find((p) => p.id === sel.id) ?? null);
      },
      error: (e) => {
        if (!silencioso) this.notificacion.error(mensajeError(e));
        this.cargando.set(false);
      },
    });
  }

  cantidad(estado: EstadoPedido | null): number {
    return estado ? this.todos().filter((p) => p.estado === estado).length : this.todos().length;
  }

  siguiente(p: Pedido): Accion | null {
    switch (p.estado) {
      case 'PENDIENTE': return { estado: 'CONFIRMADO', texto: '✅ Confirmar pedido', clase: 'btn--primario' };
      case 'CONFIRMADO': return { estado: 'LISTO', texto: p.tipoEntrega === 'DELIVERY' ? '🛵 Enviar (en camino)' : '📦 Listo para recoger', clase: 'btn--primario' };
      case 'LISTO': return { estado: 'ENTREGADO', texto: '🏠 Marcar entregado y emitir comprobante', clase: 'btn--primario' };
      default: return null;
    }
  }

  avanzar(p: Pedido, accion: Accion): void {
    this.procesando.set(true);
    this.servicio.cambiarEstado(p.id, accion.estado).subscribe({
      next: (act) => {
        this.reemplazar(act);
        this.notificacion.exito(
          act.estado === 'ENTREGADO' ? `Pedido ${act.codigo} entregado · ${act.comprobante}` : `Pedido ${act.codigo}: ${act.estado}`,
        );
      },
      error: (e) => {
        this.notificacion.error(mensajeError(e));
        this.procesando.set(false);
      },
    });
  }

  abrirCancelar(p: Pedido): void {
    this.motivo = '';
    this.cancelando.set(p);
  }

  confirmarCancelar(): void {
    const p = this.cancelando();
    if (!p || !this.motivo.trim()) return;
    this.procesando.set(true);
    this.servicio.cambiarEstado(p.id, 'CANCELADO', this.motivo.trim()).subscribe({
      next: (act) => {
        this.reemplazar(act);
        this.cancelando.set(null);
        this.notificacion.exito(`Pedido ${act.codigo} cancelado y stock devuelto`);
      },
      error: (e) => {
        this.notificacion.error(mensajeError(e));
        this.procesando.set(false);
      },
    });
  }

  private reemplazar(act: Pedido): void {
    this.todos.update((l) => l.map((x) => (x.id === act.id ? act : x)));
    this.seleccionado.set(act);
    this.procesando.set(false);
  }
}
