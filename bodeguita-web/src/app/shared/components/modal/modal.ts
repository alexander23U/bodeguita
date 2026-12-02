import { Component, input, output } from '@angular/core';

/**
 * Ventana modal reutilizable.
 *  - input()  titulo: texto de la cabecera (padre -> hijo)
 *  - output() cerrar: avisa al padre que se cerró (hijo -> padre)
 *  - <ng-content>: el padre proyecta el contenido (formulario, detalle, etc.)
 */
@Component({
  selector: 'app-modal',
  template: `
    <div class="fondo" (click)="cerrar.emit()"></div>
    <section class="modal" [style.max-width.px]="ancho()" role="dialog" aria-modal="true">
      <header>
        <h2>{{ titulo() }}</h2>
        <button type="button" class="cerrar" (click)="cerrar.emit()" aria-label="Cerrar">✕</button>
      </header>
      <div class="cuerpo"><ng-content /></div>
    </section>
  `,
  styles: `
    :host { position: fixed; inset: 0; z-index: 50; display: grid; place-items: center; padding: 16px; }
    .fondo { position: absolute; inset: 0; background: rgba(28, 25, 23, .55); }
    .modal { position: relative; width: 100%; max-height: calc(100vh - 32px); overflow: auto;
      background: var(--superficie); border-radius: 16px; box-shadow: 0 20px 50px rgba(0,0,0,.25); }
    header { display: flex; justify-content: space-between; align-items: center; padding: 16px 20px;
      border-bottom: 1px solid var(--borde); position: sticky; top: 0; background: var(--superficie); }
    h2 { margin: 0; font-size: 18px; }
    .cerrar { border: 0; background: transparent; font-size: 18px; cursor: pointer; color: var(--texto-suave); }
    .cuerpo { padding: 20px; }
  `,
})
export class Modal {
  readonly titulo = input.required<string>();
  readonly ancho = input(560);
  readonly cerrar = output<void>();
}
