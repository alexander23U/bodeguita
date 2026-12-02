import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthService } from '../services/auth.service';

/**
 * INTERCEPTOR HTTP:
 *  1. Agrega "Authorization: Bearer <token>" a cada petición hacia la API.
 *  2. Si la API responde 401 (token vencido o inválido), cierra la sesión.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const token = auth.token;

  const esApi = req.url.startsWith(environment.apiUrl);
  const peticion = token && esApi
    ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : req;

  return next(peticion).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401 && esApi && !req.url.endsWith('/auth/login')) {
        auth.logout('expirada');
      }
      return throwError(() => error);
    }),
  );
};
