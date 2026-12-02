import { Component, inject } from '@angular/core';
import { NotificacionService } from '../../../core/services/notificacion.service';

/** Muestra las notificaciones publicadas por cualquier componente a través del servicio. */
@Component({
  selector: 'app-toast',
  template: `
    <div class="contenedor" aria-live="polite">
      @for (n of servicio.notificaciones(); track n.id) {
        <div class="toast" [class]="'toast toast--' + n.tipo">
          <span>{{ n.tipo === 'exito' ? '✅' : n.tipo === 'error' ? '⚠️' : 'ℹ️' }}</span>
          <p>{{ n.mensaje }}</p>
          <button type="button" (click)="servicio.cerrar(n.id)" aria-label="Cerrar">✕</button>
        </div>
      }
    </div>
  `,
  styles: `
    .contenedor { position: fixed; right: 16px; bottom: 16px; z-index: 100; display: grid; gap: 10px; max-width: 380px; }
    .toast { display: flex; gap: 10px; align-items: flex-start; padding: 12px 14px; border-radius: 12px;
      background: var(--superficie); box-shadow: 0 10px 30px rgba(0,0,0,.18); border-left: 5px solid; animation: entrar .2s ease-out; }
    .toast p { margin: 0; flex: 1; font-size: 14px; }
    .toast button { border: 0; background: transparent; cursor: pointer; color: var(--texto-suave); }
    .toast--exito { border-color: var(--verde); }
    .toast--error { border-color: var(--rojo); }
    .toast--info { border-color: var(--azul); }
    @keyframes entrar { from { transform: translateY(10px); opacity: 0; } }
  `,
})
export class Toast {
  protected readonly servicio = inject(NotificacionService);
}
