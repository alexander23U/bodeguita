import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Rol, Usuario, UsuarioRequest } from '../../core/models/models';
import { AuthService } from '../../core/services/auth.service';
import { NotificacionService } from '../../core/services/notificacion.service';
import { UsuarioService } from '../../core/services/usuario.service';
import { aplicarErroresServidor, mensajeError } from '../../core/utils/errores';
import { Modal } from '../../shared/components/modal/modal';

/** Gestión de usuarios del sistema (solo ADMIN: ruta protegida con adminGuard). */
@Component({
  selector: 'app-usuarios',
  imports: [ReactiveFormsModule, Modal],
  templateUrl: './usuarios.html',
})
export class Usuarios implements OnInit {
  private readonly servicio = inject(UsuarioService);
  private readonly notificacion = inject(NotificacionService);
  private readonly fb = inject(FormBuilder);
  protected readonly auth = inject(AuthService);

  protected readonly usuarios = signal<Usuario[]>([]);
  protected readonly modalAbierto = signal(false);
  protected readonly editando = signal<Usuario | null>(null);
  protected readonly guardando = signal(false);

  protected readonly form = this.fb.nonNullable.group({
    username: ['', [Validators.required, Validators.pattern(/^[a-z0-9._]{4,40}$/)]],
    nombreCompleto: ['', [Validators.required, Validators.maxLength(120)]],
    rol: ['VENDEDOR' as Rol, [Validators.required]],
    password: ['', [Validators.minLength(6)]],
    activo: [true],
    email: ['', [Validators.email, Validators.maxLength(120)]],
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.servicio.listar().subscribe({
      next: (u) => this.usuarios.set(u),
      error: (e) => this.notificacion.error(mensajeError(e)),
    });
  }

  nuevo(): void {
    this.editando.set(null);
    this.form.reset({ username: '', nombreCompleto: '', rol: 'VENDEDOR', password: '', activo: true, email: '' });
    this.form.controls.password.setValidators([Validators.required, Validators.minLength(6)]);
    this.form.controls.password.updateValueAndValidity();
    this.modalAbierto.set(true);
  }

  editar(usuario: Usuario): void {
    this.editando.set(usuario);
    this.form.reset({ username: usuario.username, nombreCompleto: usuario.nombreCompleto, rol: usuario.rol, password: '', activo: usuario.activo, email: usuario.email ?? '' });
    this.form.controls.password.setValidators([Validators.minLength(6)]);
    this.form.controls.password.updateValueAndValidity();
    this.modalAbierto.set(true);
  }

  esUnoMismo(usuario: Usuario | null): boolean {
    return usuario?.username === this.auth.sesion()?.username;
  }

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const datos: UsuarioRequest = { ...v, password: v.password || null, email: v.email || null };
    const actual = this.editando();
    const peticion = actual ? this.servicio.actualizar(actual.id, datos) : this.servicio.crear(datos);

    this.guardando.set(true);
    peticion.subscribe({
      next: (u) => {
        this.notificacion.exito(`Usuario ${u.username} guardado`);
        this.modalAbierto.set(false);
        this.guardando.set(false);
        this.cargar();
      },
      error: (e) => {
        aplicarErroresServidor(this.form, e);
        this.notificacion.error(mensajeError(e));
        this.guardando.set(false);
      },
    });
  }

  eliminar(usuario: Usuario): void {
    if (!confirm(`¿Eliminar al usuario ${usuario.username}?`)) return;
    this.servicio.eliminar(usuario.id).subscribe({
      next: () => {
        this.notificacion.exito('Usuario eliminado');
        this.cargar();
      },
      error: (e) => this.notificacion.error(mensajeError(e)),
    });
  }
}
