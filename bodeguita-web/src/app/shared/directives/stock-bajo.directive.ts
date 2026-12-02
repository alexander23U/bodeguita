import { Directive, input } from '@angular/core';

/**
 * DIRECTIVA DE ATRIBUTO personalizada.
 * Uso: <tr [appStockBajo]="producto.stockBajo">
 * Si el producto está en su stock mínimo, resalta la fila y agrega un aviso.
 */
@Directive({
  selector: '[appStockBajo]',
  host: {
    '[class.fila-alerta]': 'appStockBajo()',
    '[attr.title]': "appStockBajo() ? 'Stock bajo: reponer este producto' : null",
  },
})
export class StockBajoDirective {
  readonly appStockBajo = input<boolean>(false);
}
