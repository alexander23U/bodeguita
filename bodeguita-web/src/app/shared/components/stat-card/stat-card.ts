import { Component, input } from '@angular/core';

/**
 * Tarjeta de indicador del dashboard.
 * Comunicación PADRE -> HIJO: recibe los datos mediante input().
 */
@Component({
  selector: 'app-stat-card',
  template: `
    <article class="stat" [class]="'stat stat--' + tono()">
      <span class="stat__icono" aria-hidden="true">{{ icono() }}</span>
      <div>
        <p class="stat__titulo">{{ titulo() }}</p>
        <p class="stat__valor">{{ valor() }}</p>
        @if (detalle()) {
          <p class="stat__detalle">{{ detalle() }}</p>
        }
      </div>
    </article>
  `,
  styles: `
    .stat { display: flex; gap: 14px; align-items: center; background: var(--superficie);
      border: 1px solid var(--borde); border-radius: var(--radio); padding: 18px; box-shadow: var(--sombra); }
    .stat__icono { font-size: 26px; width: 52px; height: 52px; display: grid; place-items: center;
      border-radius: 14px; background: var(--tono-fondo); flex-shrink: 0; }
    .stat__titulo { margin: 0; color: var(--texto-suave); font-size: 13px; font-weight: 600; }
    .stat__valor { margin: 2px 0 0; font-size: 24px; font-weight: 800; color: var(--tono); }
    .stat__detalle { margin: 2px 0 0; font-size: 12px; color: var(--texto-suave); }
    .stat--verde { --tono: var(--verde); --tono-fondo: var(--verde-suave); }
    .stat--naranja { --tono: var(--primario-oscuro); --tono-fondo: var(--primario-suave); }
    .stat--rojo { --tono: var(--rojo); --tono-fondo: var(--rojo-suave); }
    .stat--azul { --tono: var(--azul); --tono-fondo: var(--azul-suave); }
  `,
})
export class StatCard {
  readonly titulo = input.required<string>();
  readonly valor = input.required<string | number>();
  readonly icono = input('📊');
  readonly detalle = input<string>('');
  readonly tono = input<'verde' | 'naranja' | 'rojo' | 'azul'>('naranja');
}
