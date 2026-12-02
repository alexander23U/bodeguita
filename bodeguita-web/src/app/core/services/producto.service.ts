import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Producto, ProductoRequest } from '../models/models';

/** Consume los endpoints REST /api/productos (CRUD, JPQL y Named Queries). */
@Injectable({ providedIn: 'root' })
export class ProductoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/productos`;

  /** GET /api/productos  |  ?buscar= (JPQL LIKE)  |  ?categoriaId= (Named Query) */
  listar(filtro: { buscar?: string; categoriaId?: number | null } = {}): Observable<Producto[]> {
    let params = new HttpParams();
    if (filtro.buscar) params = params.set('buscar', filtro.buscar);
    if (filtro.categoriaId) params = params.set('categoriaId', filtro.categoriaId);
    return this.http.get<Producto[]>(this.url, { params });
  }

  /** JPQL: productos con stock en el mínimo. */
  stockBajo(): Observable<Producto[]> {
    return this.http.get<Producto[]>(`${this.url}/stock-bajo`);
  }

  obtener(id: number): Observable<Producto> {
    return this.http.get<Producto>(`${this.url}/${id}`);
  }

  crear(datos: ProductoRequest): Observable<Producto> {
    return this.http.post<Producto>(this.url, datos);
  }

  actualizar(id: number, datos: ProductoRequest): Observable<Producto> {
    return this.http.put<Producto>(`${this.url}/${id}`, datos);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  /** Sube la foto como multipart/form-data (campo "archivo"). */
  subirImagen(id: number, archivo: File): Observable<Producto> {
    const datos = new FormData();
    datos.append('archivo', archivo);
    return this.http.post<Producto>(`${this.url}/${id}/imagen`, datos);
  }

  quitarImagen(id: number): Observable<Producto> {
    return this.http.delete<Producto>(`${this.url}/${id}/imagen`);
  }
}
