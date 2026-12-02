import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, shareReplay } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Categoria, Producto, TiendaConfig } from '../models/models';

export interface FiltroCatalogo {
  buscar?: string;
  categoriaId?: number | null;
  ofertas?: boolean;
  orden?: string;
}

/** Catálogo PÚBLICO de la tienda (/api/tienda): no necesita iniciar sesión. */
@Injectable({ providedIn: 'root' })
export class TiendaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/tienda`;

  /** Se piden una sola vez y se comparten (caché en memoria). */
  readonly config$ = this.http.get<TiendaConfig>(`${this.url}/config`).pipe(shareReplay(1));
  readonly categorias$ = this.http.get<Categoria[]>(`${this.url}/categorias`).pipe(shareReplay(1));

  productos(filtro: FiltroCatalogo = {}): Observable<Producto[]> {
    let params = new HttpParams();
    if (filtro.buscar) params = params.set('buscar', filtro.buscar);
    if (filtro.categoriaId) params = params.set('categoriaId', filtro.categoriaId);
    if (filtro.ofertas) params = params.set('ofertas', true);
    if (filtro.orden) params = params.set('orden', filtro.orden);
    return this.http.get<Producto[]>(`${this.url}/productos`, { params });
  }

  producto(id: number): Observable<Producto> {
    return this.http.get<Producto>(`${this.url}/productos/${id}`);
  }

  masVendidos(limite = 8): Observable<Producto[]> {
    return this.http.get<Producto[]>(`${this.url}/mas-vendidos`, { params: new HttpParams().set('limite', limite) });
  }
}
