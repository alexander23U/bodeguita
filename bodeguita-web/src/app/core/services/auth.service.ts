import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { LoginRequest, LoginResponse, MensajeResponse, RegistroClienteRequest, RestablecerPasswordRequest, Sesion } from '../models/models';

/**
 * Maneja la sesión del usuario: login contra la API (JWT), almacenamiento
 * del token en localStorage y cierre de sesión.
 * Es un servicio SINGLETON (providedIn: 'root'): una sola instancia para toda la app.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly CLAVE = 'bodeguita_sesion';

  private readonly _sesion = signal<Sesion | null>(this.leerSesion());

  /** Estado de la sesión como signals (la interfaz se actualiza sola). */
  readonly sesion = this._sesion.asReadonly();
  readonly autenticado = computed(() => this._sesion() !== null);
  readonly esAdmin = computed(() => this._sesion()?.rol === 'ADMIN');
  readonly esCliente = computed(() => this._sesion()?.rol === 'CLIENTE');
  /** ADMIN o VENDEDOR: personal de la bodega con acceso al panel. */
  readonly esPersonal = computed(() => ['ADMIN', 'VENDEDOR'].includes(this._sesion()?.rol ?? ''));

  login(credenciales: LoginRequest): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${environment.apiUrl}/auth/login`, credenciales)
      .pipe(tap((respuesta) => this.guardarSesion(respuesta)));
  }

  /** Registro de clientes de la tienda: crea la cuenta y deja la sesión iniciada. */
  registrar(datos: RegistroClienteRequest): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${environment.apiUrl}/auth/registro`, datos)
      .pipe(tap((respuesta) => this.guardarSesion(respuesta)));
  }

  /** A dónde ir después de iniciar sesión: el personal al panel, el cliente a la tienda. */
  rutaInicio(): string {
    return this.esPersonal() ? '/admin/dashboard' : '/';
  }

  logout(motivo?: string): void {
    const eraCliente = this.esCliente();
    localStorage.removeItem(this.CLAVE);
    this._sesion.set(null);
    if (motivo) {
      this.router.navigate(['/login'], { queryParams: { motivo } });
    } else {
      this.router.navigate([eraCliente ? '/' : '/login']);
    }
  }

  /** Paso 1 de la recuperación: pide el código al correo. */
  solicitarCodigo(email: string): Observable<MensajeResponse> {
    return this.http.post<MensajeResponse>(`${environment.apiUrl}/auth/recuperar`, { email });
  }

  /** Paso 2: cambia la contraseña con el código recibido. */
  restablecer(datos: RestablecerPasswordRequest): Observable<MensajeResponse> {
    return this.http.post<MensajeResponse>(`${environment.apiUrl}/auth/restablecer`, datos);
  }

  /** Refleja en la cabecera el nuevo nombre después de editar el perfil. */
  actualizarNombre(nombreCompleto: string): void {
    const sesion = this._sesion();
    if (!sesion) return;
    const nueva = { ...sesion, nombreCompleto };
    localStorage.setItem(this.CLAVE, JSON.stringify(nueva));
    this._sesion.set(nueva);
  }

  /** Token vigente o null si no hay sesión o ya expiró. */
  get token(): string | null {
    const sesion = this._sesion();
    return sesion && sesion.expiraEn > Date.now() ? sesion.token : null;
  }

  sesionVigente(): boolean {
    return this.token !== null;
  }

  private guardarSesion(r: LoginResponse): void {
    const sesion: Sesion = {
      token: r.token,
      username: r.username,
      nombreCompleto: r.nombreCompleto,
      rol: r.rol,
      expiraEn: Date.now() + r.expiraEnMs,
    };
    localStorage.setItem(this.CLAVE, JSON.stringify(sesion));
    this._sesion.set(sesion);
  }

  private leerSesion(): Sesion | null {
    try {
      const guardada = localStorage.getItem(this.CLAVE);
      if (!guardada) return null;
      const sesion = JSON.parse(guardada) as Sesion;
      return sesion.expiraEn > Date.now() ? sesion : null;
    } catch {
      return null;
    }
  }
}
