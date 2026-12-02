import { Component, inject, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Cliente } from '../../../core/models/models';
import { AuthService } from '../../../core/services/auth.service';
import { CuentaService } from '../../../core/services/cuenta.service';
import { NotificacionService } from '../../../core/services/notificacion.service';
import { PerfilService } from '../../../core/services/perfil.service';
import { aplicarErroresServidor, mensajeError } from '../../../core/utils/errores';

function clavesIguales(g: AbstractControl): ValidationErrors | null {
  return g.get('passwordNueva')?.value === g.get('confirmacion')?.value ? null : { noCoinciden: true };
}

/** "Mi cuenta" del cliente: datos de contacto y cambio de contraseña. */
@Component({
  selector: 'app-mi-cuenta',
  imports: [ReactiveFormsModule],
  templateUrl: './mi-cuenta.html',
  styleUrl: './mi-cuenta.css',
})
export class MiCuenta {
  private readonly fb = inject(FormBuilder);
  private readonly cuenta = inject(CuentaService);
  private readonly perfil = inject(PerfilService);
  private readonly auth = inject(AuthService);
  private readonly notificacion = inject(NotificacionService);

  protected readonly cliente = signal<Cliente | null>(null);
  protected readonly guardando = signal(false);
  protected readonly cambiandoClave = signal(false);

  protected readonly form = this.fb.nonNullable.group({
    nombres: ['', [Validators.required, Validators.maxLength(120)]],
    apellidos: ['', [Validators.maxLength(120)]],
    telefono: ['', [Validators.required, Validators.pattern(/^9\d{8}$/)]],
    direccion: ['', [Validators.maxLength(200)]],
  });

  protected readonly formClave = this.fb.nonNullable.group(
    {
      passwordActual: ['', Validators.required],
      passwordNueva: ['', [Validators.required, Validators.minLength(6)]],
      confirmacion: ['', Validators.required],
    },
    { validators: clavesIguales },
  );

  constructor() {
    this.cuenta.obtener().subscribe({
      next: (c) => {
        this.cliente.set(c);
        this.form.setValue({ nombres: c.nombres, apellidos: c.apellidos ?? '', telefono: c.telefono ?? '', direccion: c.direccion ?? '' });
      },
      error: (e) => this.notificacion.error(mensajeError(e)),
    });
  }

  invalido(campo: keyof typeof this.form.controls): boolean {
    const c = this.form.controls[campo];
    return c.touched && c.invalid;
  }

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    this.guardando.set(true);
    this.cuenta.actualizar({ ...v, apellidos: v.apellidos || null, direccion: v.direccion || null }).subscribe({
      next: (c) => {
        this.cliente.set(c);
        this.auth.actualizarNombre(c.nombreCompleto);
        this.notificacion.exito('Tus datos se actualizaron');
        this.guardando.set(false);
      },
      error: (e) => {
        aplicarErroresServidor(this.form, e);
        this.notificacion.error(mensajeError(e));
        this.guardando.set(false);
      },
    });
  }

  cambiarClave(): void {
    if (this.formClave.invalid) {
      this.formClave.markAllAsTouched();
      return;
    }
    this.cambiandoClave.set(true);
    this.perfil.cambiarPassword(this.formClave.getRawValue()).subscribe({
      next: (r) => {
        this.notificacion.exito(r.mensaje);
        this.formClave.reset();
        this.cambiandoClave.set(false);
      },
      error: (e) => {
        aplicarErroresServidor(this.formClave, e);
        this.notificacion.error(mensajeError(e));
        this.cambiandoClave.set(false);
      },
    });
  }
}
