import { Pipe, PipeTransform } from '@angular/core';

const FORMATO = new Intl.NumberFormat('es-PE', { minimumFractionDigits: 2, maximumFractionDigits: 2 });

/** PIPE personalizado: 12.5 -> "S/ 12.50" (moneda peruana). */
@Pipe({ name: 'soles' })
export class SolesPipe implements PipeTransform {
  transform(valor: number | null | undefined): string {
    return `S/ ${FORMATO.format(Number(valor ?? 0))}`;
  }
}
