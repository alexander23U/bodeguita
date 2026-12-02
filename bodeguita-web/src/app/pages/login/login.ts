import { Component, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { mensajeError } from '../../core/utils/errores';

/** Inicio de sesión único para clientes y personal: obtiene el JWT de la API. */
@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  /** Parámetros de la URL (withComponentInputBinding): ?motivo=expirada y ?volver=/checkout */
  readonly motivo = input<string>();
  readonly volver = input<string>();

  protected readonly cargando = signal(false);
  protected readonly error = signal('');
  protected readonly verClave = signal(false);

  protected readonly form = this.fb.nonNullable.group({
    username: ['', [Validators.required]],
    password: ['', [Validators.required, Validators.minLength(6)]],
  });

  ingresar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.cargando.set(true);
    this.error.set('');
    this.auth.login({ ...this.form.getRawValue(), username: this.form.getRawValue().username.trim() }).subscribe({
      next: () => {
        const volver = this.volver();
        // El cliente vuelve a donde estaba (ej. /checkout); el personal va a su panel
        const destino = this.auth.esCliente() && volver?.startsWith('/') ? volver : this.auth.rutaInicio();
        this.router.navigateByUrl(destino);
      },
      error: (err) => {
        this.error.set(mensajeError(err));
        this.cargando.set(false);
      },
    });
  }
}
