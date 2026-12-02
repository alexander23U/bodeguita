import { Injectable, signal } from '@angular/core';

export interface Notificacion {
  id: number;
  tipo: 'exito' | 'error' | 'info';
  mensaje: string;
}

/**
 * Comunicación entre componentes mediante un servicio compartido:
 * cualquier página publica un mensaje y el componente Toast lo muestra.
 */
@Injectable({ providedIn: 'root' })
export class NotificacionService {
  private contador = 0;
  readonly notificaciones = signal<Notificacion[]>([]);

  exito(mensaje: string): void {
    this.mostrar('exito', mensaje);
  }

  error(mensaje: string): void {
    this.mostrar('error', mensaje, 6000);
  }

  info(mensaje: string): void {
    this.mostrar('info', mensaje);
  }

  cerrar(id: number): void {
    this.notificaciones.update((lista) => lista.filter((n) => n.id !== id));
  }

  private mostrar(tipo: Notificacion['tipo'], mensaje: string, duracion = 3500): void {
    const id = ++this.contador;
    this.notificaciones.update((lista) => [...lista, { id, tipo, mensaje }].slice(-3));
    setTimeout(() => this.cerrar(id), duracion);
  }
}
