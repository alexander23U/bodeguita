import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Cliente, ClienteCuentaRequest } from '../models/models';

/** "Mi cuenta" del cliente de la tienda (/api/mi-cuenta). */
@Injectable({ providedIn: 'root' })
export class CuentaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/mi-cuenta`;

  obtener(): Observable<Cliente> {
    return this.http.get<Cliente>(this.url);
  }

  actualizar(datos: ClienteCuentaRequest): Observable<Cliente> {
    return this.http.put<Cliente>(this.url, datos);
  }
}
