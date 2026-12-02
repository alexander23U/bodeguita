import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { EstadoPedido, Pedido, PedidoRequest } from '../models/models';

/** Pedidos de la tienda en línea (cliente) y su gestión (personal). */
@Injectable({ providedIn: 'root' })
export class PedidoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/pedidos`;

  // ----- Cliente -----
  crear(pedido: PedidoRequest): Observable<Pedido> {
    return this.http.post<Pedido>(this.url, pedido);
  }

  misPedidos(): Observable<Pedido[]> {
    return this.http.get<Pedido[]>(`${this.url}/mis-pedidos`);
  }

  obtener(id: number): Observable<Pedido> {
    return this.http.get<Pedido>(`${this.url}/${id}`);
  }

  cancelar(id: number): Observable<Pedido> {
    return this.http.put<Pedido>(`${this.url}/${id}/cancelar`, {});
  }

  // ----- Personal -----
  listar(estado?: EstadoPedido | null): Observable<Pedido[]> {
    const params = estado ? new HttpParams().set('estado', estado) : undefined;
    return this.http.get<Pedido[]>(this.url, { params });
  }

  cambiarEstado(id: number, estado: EstadoPedido, motivo?: string): Observable<Pedido> {
    return this.http.put<Pedido>(`${this.url}/${id}/estado`, { estado, motivo: motivo ?? null });
  }
}
