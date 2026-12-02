import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { CambioPasswordRequest, MensajeResponse, PerfilRequest, Usuario } from '../models/models';

/** Consume /api/perfil: cada usuario gestiona su propia cuenta. */
@Injectable({ providedIn: 'root' })
export class PerfilService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/perfil`;

  obtener(): Observable<Usuario> {
    return this.http.get<Usuario>(this.url);
  }

  actualizar(datos: PerfilRequest): Observable<Usuario> {
    return this.http.put<Usuario>(this.url, datos);
  }

  cambiarPassword(datos: CambioPasswordRequest): Observable<MensajeResponse> {
    return this.http.put<MensajeResponse>(`${this.url}/password`, datos);
  }
}
