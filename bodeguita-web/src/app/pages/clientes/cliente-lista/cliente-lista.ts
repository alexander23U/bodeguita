import { Component, OnInit, inject, signal } from '@angular/core';
import { Cliente } from '../../../core/models/models';
import { AuthService } from '../../../core/services/auth.service';
import { ClienteService } from '../../../core/services/cliente.service';
import { NotificacionService } from '../../../core/services/notificacion.service';
import { mensajeError } from '../../../core/utils/errores';
import { Buscador } from '../../../shared/components/buscador/buscador';
import { Modal } from '../../../shared/components/modal/modal';
import { ClienteForm } from '../cliente-form/cliente-form';

/** COMPONENTE PADRE: lista de clientes. Abre el componente hijo ClienteForm en un modal. */
@Component({
  selector: 'app-cliente-lista',
  imports: [Buscador, Modal, ClienteForm],
  templateUrl: './cliente-lista.html',
})
export class ClienteLista implements OnInit {
  private readonly servicio = inject(ClienteService);
  private readonly notificacion = inject(NotificacionService);
  protected readonly auth = inject(AuthService);

  protected readonly clientes = signal<Cliente[]>([]);
  protected readonly cargando = signal(true);
  protected readonly texto = signal('');
  protected readonly modalAbierto = signal(false);
  protected readonly seleccionado = signal<Cliente | null>(null);

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    this.servicio.listar(this.texto()).subscribe({
      next: (c) => {
        this.clientes.set(c);
        this.cargando.set(false);
      },
      error: (e) => {
        this.notificacion.error(mensajeError(e));
        this.cargando.set(false);
      },
    });
  }

  alBuscar(texto: string): void {
    this.texto.set(texto);
    this.cargar();
  }

  nuevo(): void {
    this.seleccionado.set(null);
    this.modalAbierto.set(true);
  }

  editar(cliente: Cliente): void {
    this.seleccionado.set(cliente);
    this.modalAbierto.set(true);
  }

  /** Recibe el evento (guardado) que emite el componente hijo. */
  alGuardar(): void {
    this.modalAbierto.set(false);
    this.cargar();
  }

  eliminar(cliente: Cliente): void {
    if (!confirm(`¿Eliminar a ${cliente.nombreCompleto}?`)) return;
    this.servicio.eliminar(cliente.id).subscribe({
      next: () => {
        this.notificacion.exito('Cliente eliminado');
        this.cargar();
      },
      error: (e) => this.notificacion.error(mensajeError(e)),
    });
  }
}
