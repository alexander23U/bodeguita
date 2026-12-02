import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ProductoVendido, Resumen } from '../models/models';

@Injectable({ providedIn: 'root' })
export class ReporteService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/reportes`;

  resumen(): Observable<Resumen> {
    return this.http.get<Resumen>(`${this.url}/resumen`);
  }

  topProductos(limite = 5): Observable<ProductoVendido[]> {
    return this.http.get<ProductoVendido[]>(`${this.url}/top-productos`, {
      params: new HttpParams().set('limite', limite),
    });
  }
}
