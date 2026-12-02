import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Venta, VentaRequest } from '../models/models';

/** Consume los endpoints REST /api/ventas (transacciones). */
@Injectable({ providedIn: 'root' })
export class VentaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/ventas`;

  /** GET /api/ventas  |  ?desde=&hasta= (JPQL BETWEEN) */
  listar(desde?: string, hasta?: string): Observable<Venta[]> {
    let params = new HttpParams();
    if (desde && hasta) params = params.set('desde', desde).set('hasta', hasta);
    return this.http.get<Venta[]>(this.url, { params });
  }

  obtener(id: number): Observable<Venta> {
    return this.http.get<Venta>(`${this.url}/${id}`);
  }

  /** Transacción: registra la venta y descuenta stock (todo o nada). */
  registrar(venta: VentaRequest): Observable<Venta> {
    return this.http.post<Venta>(this.url, venta);
  }

  /** Transacción (solo ADMIN): anula y devuelve el stock. */
  anular(id: number): Observable<Venta> {
    return this.http.put<Venta>(`${this.url}/${id}/anular`, {});
  }
}
