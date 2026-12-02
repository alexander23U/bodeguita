import { HttpErrorResponse } from '@angular/common/http';
import { FormGroup } from '@angular/forms';
import { ApiError } from '../models/models';

/** Convierte cualquier error HTTP en un mensaje claro para el usuario. */
export function mensajeError(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) {
      return 'No se pudo conectar con el servidor. Verifique que la API esté ejecutándose en el puerto 8080.';
    }
    const api = err.error as ApiError | null;
    if (api?.errores && Object.keys(api.errores).length) {
      return Object.values(api.errores).join(' · ');
    }
    if (api?.mensaje) return api.mensaje;
    return `Error ${err.status}: ${err.statusText}`;
  }
  return 'Ocurrió un error inesperado';
}

/**
 * Coloca los errores de validación devueltos por Spring Boot (HTTP 400)
 * en los controles del formulario reactivo correspondiente.
 */
export function aplicarErroresServidor(form: FormGroup, err: unknown): void {
  if (!(err instanceof HttpErrorResponse)) return;
  const errores = (err.error as ApiError | null)?.errores;
  if (!errores) return;
  for (const [campo, mensaje] of Object.entries(errores)) {
    const control = form.get(campo);
    if (control) {
      control.setErrors({ servidor: mensaje });
      control.markAsTouched();
    }
  }
}
