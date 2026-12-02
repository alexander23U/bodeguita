import { Component, inject, input, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { aplicarErroresServidor, mensajeError } from '../../core/utils/errores';

function clavesIguales(g: AbstractControl): ValidationErrors | null {
  return g.get('password')?.value === g.get('confirmacion')?.value ? null : { noCoinciden: true };
}

/** Registro de clientes de la tienda: crea la cuenta e inicia sesión automáticamente. */
@Component({
  selector: 'app-registro',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './registro.html',
  styleUrls: ['../login/login.css', './registro.css'],
})
export class Registro {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  /** ?volver=/checkout: a dónde regresar después de crear la cuenta. */
  readonly volver = input<string>();

  protected readonly cargando = signal(false);
  protected readonly error = signal('');
  protected readonly verClave = signal(false);

  protected readonly form = this.fb.nonNullable.group(
    {
      numeroDocumento: ['', [Validators.required, Validators.pattern(/^(\d{8}|\d{11})$/)]],
      nombres: ['', [Validators.required, Validators.maxLength(120)]],
      apellidos: ['', [Validators.maxLength(120)]],
      telefono: ['', [Validators.required, Validators.pattern(/^9\d{8}$/)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(120)]],
      direccion: ['', [Validators.maxLength(200)]],
      password: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(60)]],
      confirmacion: ['', Validators.required],
      terminos: [false, Validators.requiredTrue],
    },
    { validators: clavesIguales },
  );

  invalido(campo: keyof typeof this.form.controls): boolean {
    const c = this.form.controls[campo];
    return c.touched && c.invalid;
  }

  registrar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { confirmacion, terminos, ...v } = this.form.getRawValue();
    this.cargando.set(true);
    this.error.set('');
    this.auth
      .registrar({ ...v, email: v.email.trim(), apellidos: v.apellidos || null, direccion: v.direccion || null })
      .subscribe({
        next: () => this.router.navigateByUrl(this.volver()?.startsWith('/') ? this.volver()! : '/'),
        error: (e) => {
          aplicarErroresServidor(this.form, e);
          this.error.set(mensajeError(e));
          this.cargando.set(false);
        },
      });
  }
}
