import { Component, OnDestroy, input, output } from '@angular/core';

/**
 * Caja de búsqueda reutilizable.
 * Comunicación HIJO -> PADRE: emite el texto con output() (300 ms después de dejar de escribir).
 */
@Component({
  selector: 'app-buscador',
  template: `
    <label class="buscador">
      <span aria-hidden="true">🔎</span>
      <input type="search" [placeholder]="placeholder()" (input)="alEscribir($event)" />
    </label>
  `,
  styles: `
    .buscador { display: flex; align-items: center; gap: 8px; background: var(--superficie);
      border: 1px solid var(--borde); border-radius: 10px; padding: 0 12px; min-width: 260px; flex: 1; max-width: 420px; }
    .buscador:focus-within { border-color: var(--primario); box-shadow: 0 0 0 3px var(--primario-suave); }
    input { border: 0; outline: 0; background: transparent; padding: 10px 0; width: 100%; font: inherit; color: inherit; }
  `,
})
export class Buscador implements OnDestroy {
  readonly placeholder = input('Buscar...');
  readonly buscar = output<string>();
  private temporizador?: ReturnType<typeof setTimeout>;

  alEscribir(evento: Event): void {
    const texto = (evento.target as HTMLInputElement).value.trim();
    clearTimeout(this.temporizador);
    this.temporizador = setTimeout(() => this.buscar.emit(texto), 300);
  }

  ngOnDestroy(): void {
    clearTimeout(this.temporizador);
  }
}
