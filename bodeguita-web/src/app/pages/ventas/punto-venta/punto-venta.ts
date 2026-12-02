import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Cliente, Producto, TipoComprobante, Venta } from '../../../core/models/models';
import { ClienteService } from '../../../core/services/cliente.service';
import { NotificacionService } from '../../../core/services/notificacion.service';
import { ProductoService } from '../../../core/services/producto.service';
import { VentaService } from '../../../core/services/venta.service';
import { mensajeError } from '../../../core/utils/errores';
import { Modal } from '../../../shared/components/modal/modal';
import { ProductoImagen } from '../../../shared/components/producto-imagen/producto-imagen';
import { SolesPipe } from '../../../shared/pipes/soles.pipe';
import { ClienteForm } from '../../clientes/cliente-form/cliente-form';

interface ItemCarrito {
  producto: Producto;
  cantidad: number;
}

const TASA_IGV = 0.18;

/**
 * PUNTO DE VENTA: arma el carrito, identifica al cliente, elige el comprobante
 * y registra la venta (transacción en el backend que descuenta el stock).
 */
@Component({
  selector: 'app-punto-venta',
  imports: [FormsModule, RouterLink, SolesPipe, Modal, ClienteForm, ProductoImagen],
  templateUrl: './punto-venta.html',
  styleUrl: './punto-venta.css',
})
export class PuntoVenta implements OnInit {
  private readonly productoService = inject(ProductoService);
  private readonly clienteService = inject(ClienteService);
  private readonly ventaService = inject(VentaService);
  private readonly notificacion = inject(NotificacionService);

  protected readonly productos = signal<Producto[]>([]);
  protected readonly filtro = signal('');
  protected readonly carrito = signal<ItemCarrito[]>([]);
  protected readonly tipo = signal<TipoComprobante>('BOLETA');
  protected readonly cliente = signal<Cliente | null>(null);
  protected readonly procesando = signal(false);
  protected readonly ventaRegistrada = signal<Venta | null>(null);
  protected readonly registrarCliente = signal(false);

  /** Two-way binding [(ngModel)] con la caja de DNI/RUC. */
  protected documento = '';

  protected readonly tipos: { valor: TipoComprobante; texto: string; ayuda: string }[] = [
    { valor: 'BOLETA', texto: 'Boleta', ayuda: 'Consumidor final' },
    { valor: 'FACTURA', texto: 'Factura', ayuda: 'Requiere RUC' },
    { valor: 'TICKET', texto: 'Ticket', ayuda: 'Hasta S/ 100' },
  ];

  // ---------- Estado derivado (computed signals) ----------
  protected readonly productosFiltrados = computed(() => {
    const texto = this.filtro().toLowerCase();
    return this.productos()
      .filter((p) => p.activo)
      .filter((p) => !texto || p.nombre.toLowerCase().includes(texto) || p.codigo.toLowerCase().includes(texto));
  });

  protected readonly total = computed(() =>
    this.carrito().reduce((suma, item) => suma + item.producto.precioFinal * item.cantidad, 0),
  );
  protected readonly subtotal = computed(() => Math.round((this.total() / (1 + TASA_IGV)) * 100) / 100);
  protected readonly igv = computed(() => Math.round((this.total() - this.subtotal()) * 100) / 100);
  protected readonly unidades = computed(() => this.carrito().reduce((s, i) => s + i.cantidad, 0));

  /** Mismas reglas que valida el patrón Factory en el backend, avisadas antes de enviar. */
  protected readonly advertencia = computed(() => {
    const total = this.total();
    const cliente = this.cliente();
    switch (this.tipo()) {
      case 'FACTURA':
        return !cliente || cliente.tipoDocumento !== 'RUC' ? 'La factura requiere un cliente con RUC.' : '';
      case 'TICKET':
        return total > 100 ? 'El ticket solo se emite hasta S/ 100.00; use boleta.' : '';
      default:
        return !cliente && total > 700 ? 'Boletas mayores a S/ 700.00 requieren el DNI del cliente.' : '';
    }
  });

  ngOnInit(): void {
    this.cargarProductos();
  }

  cargarProductos(): void {
    this.productoService.listar().subscribe({
      next: (p) => this.productos.set(p),
      error: (e) => this.notificacion.error(mensajeError(e)),
    });
  }

  cantidadEnCarrito(producto: Producto): number {
    return this.carrito().find((i) => i.producto.id === producto.id)?.cantidad ?? 0;
  }

  agregar(producto: Producto): void {
    if (this.cantidadEnCarrito(producto) >= producto.stock) {
      this.notificacion.info(`No hay más stock de ${producto.nombre}`);
      return;
    }
    this.carrito.update((items) => {
      const existe = items.find((i) => i.producto.id === producto.id);
      return existe
        ? items.map((i) => (i.producto.id === producto.id ? { ...i, cantidad: i.cantidad + 1 } : i))
        : [...items, { producto, cantidad: 1 }];
    });
  }

  cambiarCantidad(item: ItemCarrito, delta: number): void {
    const nueva = item.cantidad + delta;
    if (nueva > item.producto.stock) {
      this.notificacion.info(`Solo hay ${item.producto.stock} unidades de ${item.producto.nombre}`);
      return;
    }
    this.carrito.update((items) =>
      nueva <= 0
        ? items.filter((i) => i.producto.id !== item.producto.id)
        : items.map((i) => (i.producto.id === item.producto.id ? { ...i, cantidad: nueva } : i)),
    );
  }

  quitar(item: ItemCarrito): void {
    this.carrito.update((items) => items.filter((i) => i.producto.id !== item.producto.id));
  }

  buscarCliente(): void {
    const doc = this.documento.trim();
    if (!/^(\d{8}|\d{11})$/.test(doc)) {
      this.notificacion.info('Ingrese un DNI (8 dígitos) o RUC (11 dígitos)');
      return;
    }
    this.clienteService.buscarPorDocumento(doc).subscribe({
      next: (c) => {
        this.cliente.set(c);
        if (c.tipoDocumento === 'RUC') this.tipo.set('FACTURA');
      },
      error: (e: HttpErrorResponse) => {
        if (e.status === 404) {
          this.registrarCliente.set(true); // abre el formulario hijo para registrarlo
        } else {
          this.notificacion.error(mensajeError(e));
        }
      },
    });
  }

  /** Evento (guardado) del componente hijo ClienteForm. */
  alRegistrarCliente(cliente: Cliente): void {
    this.cliente.set(cliente);
    this.registrarCliente.set(false);
  }

  quitarCliente(): void {
    this.cliente.set(null);
    this.documento = '';
  }

  cobrar(): void {
    if (!this.carrito().length || this.advertencia()) return;
    this.procesando.set(true);
    this.ventaService
      .registrar({
        tipoComprobante: this.tipo(),
        clienteId: this.cliente()?.id ?? null,
        items: this.carrito().map((i) => ({ productoId: i.producto.id, cantidad: i.cantidad })),
      })
      .subscribe({
        next: (venta) => {
          this.ventaRegistrada.set(venta);
          this.notificacion.exito(`Venta ${venta.comprobante} registrada`);
          this.procesando.set(false);
          this.limpiar();
          this.cargarProductos(); // refresca el stock
        },
        error: (e) => {
          // Ej.: 409 "Stock insuficiente…" -> la transacción hizo ROLLBACK en el servidor
          this.notificacion.error(mensajeError(e));
          this.procesando.set(false);
          this.cargarProductos();
        },
      });
  }

  limpiar(): void {
    this.carrito.set([]);
    this.quitarCliente();
    this.tipo.set('BOLETA');
  }
}
