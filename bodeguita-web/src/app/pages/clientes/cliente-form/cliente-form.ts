import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Cliente, ClienteRequest } from '../../../core/models/models';
import { ClienteService } from '../../../core/services/cliente.service';
import { NotificacionService } from '../../../core/services/notificacion.service';
import { aplicarErroresServidor, mensajeError } from '../../../core/utils/errores';

/**
 * COMPONENTE HIJO reutilizable (se usa en Clientes y en el Punto de venta).
 *  - input()  cliente   : si llega, el formulario es de edición (padre -> hijo)
 *  - output() guardado  : devuelve el cliente creado/actualizado (hijo -> padre)
 *  - output() cancelado : avisa que el usuario canceló
 */
@Component({
  selector: 'app-cliente-form',
  imports: [ReactiveFormsModule],
  templateUrl: './cliente-form.html',
})
export class ClienteForm implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly servicio = inject(ClienteService);
  private readonly notificacion = inject(NotificacionService);

  readonly cliente = input<Cliente | null>(null);
  readonly documentoInicial = input<string>('');
  readonly guardado = output<Cliente>();
  readonly cancelado = output<void>();

  protected readonly guardando = signal(false);

  protected readonly form = this.fb.nonNullable.group({
    numeroDocumento: ['', [Validators.required, Validators.pattern(/^(\d{8}|\d{11})$/)]],
    nombres: ['', [Validators.required, Validators.maxLength(120)]],
    apellidos: ['', [Validators.maxLength(120)]],
    telefono: ['', [Validators.pattern(/^(9\d{8})?$/)]],
    email: ['', [Validators.email]],
    direccion: ['', [Validators.maxLength(200)]],
  });

  ngOnInit(): void {
    const c = this.cliente();
    if (c) {
      this.form.reset({
        numeroDocumento: c.numeroDocumento, nombres: c.nombres, apellidos: c.apellidos ?? '',
        telefono: c.telefono ?? '', email: c.email ?? '', direccion: c.direccion ?? '',
      });
    } else if (this.documentoInicial()) {
      this.form.controls.numeroDocumento.setValue(this.documentoInicial());
    }
  }

  get esRuc(): boolean {
    return this.form.controls.numeroDocumento.value.length === 11;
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
    const datos: ClienteRequest = {
      numeroDocumento: v.numeroDocumento,
      nombres: v.nombres,
      apellidos: v.apellidos || null,
      telefono: v.telefono || null,
      email: v.email || null,
      direccion: v.direccion || null,
    };
    const actual = this.cliente();
    const peticion = actual ? this.servicio.actualizar(actual.id, datos) : this.servicio.crear(datos);

    this.guardando.set(true);
    peticion.subscribe({
      next: (c) => {
        this.notificacion.exito(`Cliente ${c.nombreCompleto} ${actual ? 'actualizado' : 'registrado'}`);
        this.guardando.set(false);
        this.guardado.emit(c);
      },
      error: (e) => {
        aplicarErroresServidor(this.form, e);
        this.notificacion.error(mensajeError(e));
        this.guardando.set(false);
      },
    });
  }
}
