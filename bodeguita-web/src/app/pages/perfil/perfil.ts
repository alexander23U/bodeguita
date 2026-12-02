import { Component, OnInit, inject, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Usuario } from '../../core/models/models';
import { AuthService } from '../../core/services/auth.service';
import { NotificacionService } from '../../core/services/notificacion.service';
import { PerfilService } from '../../core/services/perfil.service';
import { aplicarErroresServidor, mensajeError } from '../../core/utils/errores';

/** Validador de grupo: la nueva contraseña y su confirmación deben coincidir. */
function coincidenPasswords(grupo: AbstractControl): ValidationErrors | null {
  const nueva = grupo.get('passwordNueva')?.value;
  const confirmacion = grupo.get('confirmacion')?.value;
  return nueva && confirmacion && nueva !== confirmacion ? { noCoinciden: true } : null;
}

/** "Mi perfil": disponible para ADMIN y VENDEDOR. */
@Component({
  selector: 'app-perfil',
  imports: [ReactiveFormsModule],
  templateUrl: './perfil.html',
  styles: `
    .perfil-cabecera { display: flex; align-items: center; gap: 16px; }
    .avatar { width: 64px; height: 64px; border-radius: 50%; display: grid; place-items: center; font-size: 26px;
      font-weight: 800; background: var(--primario-suave); color: var(--primario-oscuro); flex-shrink: 0; }
    .perfil-cabecera h2 { margin: 0; }
    .datos { display: grid; grid-template-columns: auto 1fr; gap: 6px 14px; margin: 16px 0 0; font-size: 14px; }
    .datos dt { color: var(--texto-suave); }
    .datos dd { margin: 0; font-weight: 600; }
    .fuerza { height: 6px; border-radius: 99px; background: var(--borde); overflow: hidden; }
    .fuerza span { display: block; height: 100%; transition: width .2s; }
  `,
})
export class Perfil implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly perfilService = inject(PerfilService);
  private readonly auth = inject(AuthService);
  private readonly notificacion = inject(NotificacionService);

  protected readonly usuario = signal<Usuario | null>(null);
  protected readonly guardandoDatos = signal(false);
  protected readonly guardandoClave = signal(false);
  protected readonly verClaves = signal(false);

  protected readonly formDatos = this.fb.nonNullable.group({
    nombreCompleto: ['', [Validators.required, Validators.maxLength(120)]],
    email: ['', [Validators.email, Validators.maxLength(120)]],
  });

  protected readonly formClave = this.fb.nonNullable.group(
    {
      passwordActual: ['', [Validators.required]],
      passwordNueva: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(60)]],
      confirmacion: ['', [Validators.required]],
    },
    { validators: coincidenPasswords },
  );

  ngOnInit(): void {
    this.perfilService.obtener().subscribe({
      next: (u) => {
        this.usuario.set(u);
        this.formDatos.reset({ nombreCompleto: u.nombreCompleto, email: u.email ?? '' });
      },
      error: (e) => this.notificacion.error(mensajeError(e)),
    });
  }

  /** Indicador visual de qué tan segura es la nueva contraseña (0 a 4). */
  fuerza(): number {
    const clave = this.formClave.controls.passwordNueva.value;
    let puntos = 0;
    if (clave.length >= 8) puntos++;
    if (/[A-Z]/.test(clave) && /[a-z]/.test(clave)) puntos++;
    if (/\d/.test(clave)) puntos++;
    if (/[^A-Za-z0-9]/.test(clave)) puntos++;
    return clave ? Math.max(1, puntos) : 0;
  }

  guardarDatos(): void {
    if (this.formDatos.invalid) {
      this.formDatos.markAllAsTouched();
      return;
    }
    const v = this.formDatos.getRawValue();
    this.guardandoDatos.set(true);
    this.perfilService.actualizar({ nombreCompleto: v.nombreCompleto, email: v.email || null }).subscribe({
      next: (u) => {
        this.usuario.set(u);
        this.auth.actualizarNombre(u.nombreCompleto); // la cabecera se actualiza al instante (signal)
        this.notificacion.exito('Perfil actualizado');
        this.formDatos.markAsPristine();
        this.guardandoDatos.set(false);
      },
      error: (e) => {
        aplicarErroresServidor(this.formDatos, e);
        this.notificacion.error(mensajeError(e));
        this.guardandoDatos.set(false);
      },
    });
  }

  cambiarClave(): void {
    if (this.formClave.invalid) {
      this.formClave.markAllAsTouched();
      return;
    }
    this.guardandoClave.set(true);
    this.perfilService.cambiarPassword(this.formClave.getRawValue()).subscribe({
      next: (r) => {
        this.notificacion.exito(r.mensaje);
        this.formClave.reset();
        this.guardandoClave.set(false);
      },
      error: (e) => {
        this.notificacion.error(mensajeError(e));
        this.guardandoClave.set(false);
      },
    });
  }
}
