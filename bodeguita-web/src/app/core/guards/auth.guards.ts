import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

/** Panel /admin: solo ADMIN o VENDEDOR con sesión vigente. */
export const personalGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.sesionVigente()) return router.createUrlTree(['/login']);
  return auth.esPersonal() ? true : router.createUrlTree(['/']);
};

/** Solo el rol ADMIN (el VENDEDOR vuelve al panel). */
export const adminGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.esAdmin() ? true : inject(Router).createUrlTree(['/admin/dashboard']);
};

/** Páginas del cliente (checkout, mis pedidos, mi cuenta): exige cuenta de CLIENTE. */
export const clienteGuard: CanActivateFn = (_ruta, estado) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.sesionVigente()) {
    return router.createUrlTree(['/login'], { queryParams: { volver: estado.url } });
  }
  return auth.esCliente() ? true : router.createUrlTree([auth.rutaInicio()]);
};

/** Login, registro y recuperar: si ya inició sesión, lo lleva a su inicio. */
export const invitadoGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.sesionVigente() ? inject(Router).createUrlTree([auth.rutaInicio()]) : true;
};
