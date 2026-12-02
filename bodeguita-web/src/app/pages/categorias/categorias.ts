import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Categoria } from '../../core/models/models';
import { AuthService } from '../../core/services/auth.service';
import { CategoriaService } from '../../core/services/categoria.service';
import { NotificacionService } from '../../core/services/notificacion.service';
import { aplicarErroresServidor, mensajeError } from '../../core/utils/errores';
import { Modal } from '../../shared/components/modal/modal';
import { SiRolDirective } from '../../shared/directives/si-rol.directive';

/** CRUD de categorías: listar, crear, editar y eliminar. */
@Component({
  selector: 'app-categorias',
  imports: [ReactiveFormsModule, Modal, SiRolDirective],
  templateUrl: './categorias.html',
})
export class Categorias implements OnInit {
  private readonly servicio = inject(CategoriaService);
  private readonly notificacion = inject(NotificacionService);
  private readonly fb = inject(FormBuilder);
  protected readonly auth = inject(AuthService);

  protected readonly categorias = signal<Categoria[]>([]);
  protected readonly cargando = signal(true);
  protected readonly guardando = signal(false);
  protected readonly modalAbierto = signal(false);
  protected readonly editando = signal<Categoria | null>(null);

  protected readonly form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(60)]],
    descripcion: ['', [Validators.maxLength(200)]],
    activo: [true],
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    this.servicio.listar().subscribe({
      next: (lista) => {
        this.categorias.set(lista);
        this.cargando.set(false);
      },
      error: (e) => {
        this.notificacion.error(mensajeError(e));
        this.cargando.set(false);
      },
    });
  }

  nuevo(): void {
    this.editando.set(null);
    this.form.reset({ nombre: '', descripcion: '', activo: true });
    this.modalAbierto.set(true);
  }

  editar(categoria: Categoria): void {
    this.editando.set(categoria);
    this.form.reset({ nombre: categoria.nombre, descripcion: categoria.descripcion ?? '', activo: categoria.activo });
    this.modalAbierto.set(true);
  }

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const datos = { ...this.form.getRawValue(), descripcion: this.form.value.descripcion || null };
    const actual = this.editando();
    const peticion = actual ? this.servicio.actualizar(actual.id, datos) : this.servicio.crear(datos);

    this.guardando.set(true);
    peticion.subscribe({
      next: (c) => {
        this.notificacion.exito(`Categoría "${c.nombre}" ${actual ? 'actualizada' : 'creada'}`);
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

  eliminar(categoria: Categoria): void {
    if (!confirm(`¿Eliminar la categoría "${categoria.nombre}"?`)) return;
    this.servicio.eliminar(categoria.id).subscribe({
      next: () => {
        this.notificacion.exito('Categoría eliminada');
        this.cargar();
      },
      error: (e) => this.notificacion.error(mensajeError(e)),
    });
  }
}
