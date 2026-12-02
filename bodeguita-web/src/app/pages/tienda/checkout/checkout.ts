import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Pedido, PedidoRequest } from '../../../core/models/models';
import { CarritoService } from '../../../core/services/carrito.service';
import { CuentaService } from '../../../core/services/cuenta.service';
import { NotificacionService } from '../../../core/services/notificacion.service';
import { PedidoService } from '../../../core/services/pedido.service';
import { TiendaService } from '../../../core/services/tienda.service';
import { aplicarErroresServidor, mensajeError } from '../../../core/utils/errores';
import { ProductoImagen } from '../../../shared/components/producto-imagen/producto-imagen';
import { SolesPipe } from '../../../shared/pipes/soles.pipe';

/**
 * Finalizar compra (solo clientes con cuenta: clienteGuard).
 * Formulario reactivo con validaciones que cambian según la entrega y el pago elegidos.
 */
@Component({
  selector: 'app-checkout',
  imports: [ReactiveFormsModule, RouterLink, SolesPipe, ProductoImagen],
  templateUrl: './checkout.html',
  styleUrl: './checkout.css',
})
export class Checkout {
  private readonly fb = inject(FormBuilder);
  protected readonly carrito = inject(CarritoService);
  private readonly pedidos = inject(PedidoService);
  private readonly cuenta = inject(CuentaService);
  private readonly notificacion = inject(NotificacionService);

  protected readonly config = toSignal(inject(TiendaService).config$);
  protected readonly enviando = signal(false);
  protected readonly confirmado = signal<Pedido | null>(null);
  protected readonly error = signal('');

  protected readonly form = this.fb.nonNullable.group({
    tipoEntrega: ['DELIVERY' as 'RECOJO' | 'DELIVERY'],
    direccionEntrega: ['', [Validators.maxLength(200)]],
    referencia: ['', [Validators.maxLength(200)]],
    telefonoContacto: ['', [Validators.required, Validators.pattern(/^9\d{8}$/)]],
    metodoPago: ['CONTRA_ENTREGA' as 'CONTRA_ENTREGA' | 'YAPE'],
    numeroOperacion: ['', [Validators.pattern(/^\d{6,12}$/)]],
    notas: ['', [Validators.maxLength(300)]],
  });

  // Los valores del formulario como señales para recalcular el resumen
  private readonly valores = toSignal(this.form.valueChanges, { initialValue: this.form.getRawValue() });
  protected readonly esDelivery = computed(() => this.valores().tipoEntrega === 'DELIVERY');
  protected readonly esYape = computed(() => this.valores().metodoPago === 'YAPE');

  protected readonly costoEnvio = computed(() => {
    const c = this.config();
    if (!this.esDelivery() || !c) return 0;
    return this.carrito.subtotal() >= c.deliveryGratisDesde ? 0 : c.costoDelivery;
  });
  protected readonly total = computed(() => this.carrito.subtotal() + this.costoEnvio());

  constructor() {
    // Autocompleta con los datos de la cuenta del cliente
    this.cuenta.obtener().subscribe((c) =>
      this.form.patchValue({ telefonoContacto: c.telefono ?? '', direccionEntrega: c.direccion ?? '' }),
    );
    // Validaciones condicionales
    this.form.controls.tipoEntrega.valueChanges.subscribe((t) => {
      const ctrl = this.form.controls.direccionEntrega;
      ctrl.setValidators(t === 'DELIVERY' ? [Validators.required, Validators.maxLength(200)] : [Validators.maxLength(200)]);
      ctrl.updateValueAndValidity();
    });
    this.form.controls.metodoPago.valueChanges.subscribe((m) => {
      const ctrl = this.form.controls.numeroOperacion;
      ctrl.setValidators(m === 'YAPE' ? [Validators.required, Validators.pattern(/^\d{6,12}$/)] : []);
      ctrl.updateValueAndValidity();
    });
    this.form.controls.tipoEntrega.setValue('DELIVERY');
  }

  invalido(campo: keyof typeof this.form.controls): boolean {
    const c = this.form.controls[campo];
    return c.touched && c.invalid;
  }

  confirmar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const pedido: PedidoRequest = {
      tipoEntrega: v.tipoEntrega,
      direccionEntrega: v.tipoEntrega === 'DELIVERY' ? v.direccionEntrega.trim() : null,
      referencia: v.tipoEntrega === 'DELIVERY' ? v.referencia.trim() || null : null,
      telefonoContacto: v.telefonoContacto,
      metodoPago: v.metodoPago,
      numeroOperacion: v.metodoPago === 'YAPE' ? v.numeroOperacion : null,
      notas: v.notas.trim() || null,
      items: this.carrito.items().map((i) => ({ productoId: i.productoId, cantidad: i.cantidad })),
    };
    this.enviando.set(true);
    this.error.set('');
    this.pedidos.crear(pedido).subscribe({
      next: (p) => {
        this.carrito.vaciar();
        this.confirmado.set(p);
        window.scrollTo({ top: 0, behavior: 'smooth' });
      },
      error: (e: HttpErrorResponse) => {
        aplicarErroresServidor(this.form, e);
        this.error.set(e.status === 409 ? `${mensajeError(e)}. Ajusta las cantidades en tu carrito.` : mensajeError(e));
        this.notificacion.error(mensajeError(e));
        this.enviando.set(false);
      },
    });
  }
}
