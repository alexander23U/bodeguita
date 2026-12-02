import { Component, OnDestroy, OnInit, computed, inject, input, signal } from '@angular/core';
import { AbstractControl, ValidationErrors, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Observable, of, switchMap } from 'rxjs';
import { Categoria, Producto, ProductoRequest } from '../../../core/models/models';
import { CategoriaService } from '../../../core/services/categoria.service';
import { NotificacionService } from '../../../core/services/notificacion.service';
import { ProductoService } from '../../../core/services/producto.service';
import { aplicarErroresServidor, mensajeError } from '../../../core/utils/errores';
import { ProductoImagen } from '../../../shared/components/producto-imagen/producto-imagen';
import { SolesPipe } from '../../../shared/pipes/soles.pipe';

const TIPOS_IMAGEN = ['image/jpeg', 'image/png', 'image/webp'];
const MAXIMO_BYTES = 2 * 1024 * 1024;

/**
 * Formulario reactivo para crear y editar productos.
 * Ruta /productos/nuevo -> crear  |  /productos/:id/editar -> editar
 * El :id llega como input() gracias a withComponentInputBinding().
 */
/** Validador de grupo: el precio de oferta debe ser menor que el precio normal. */
function ofertaMenorQuePrecio(g: AbstractControl): ValidationErrors | null {
  const precio = Number(g.get('precio')?.value);
  const oferta = g.get('precioOferta')?.value;
  return oferta && Number(oferta) >= precio ? { ofertaInvalida: true } : null;
}

@Component({
  selector: 'app-producto-form',
  imports: [ReactiveFormsModule, RouterLink, SolesPipe, ProductoImagen],
  templateUrl: './producto-form.html',
})
export class ProductoForm implements OnInit, OnDestroy {
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly productoService = inject(ProductoService);
  private readonly categoriaService = inject(CategoriaService);
  private readonly notificacion = inject(NotificacionService);

  readonly id = input<string>();

  protected readonly categorias = signal<Categoria[]>([]);
  protected readonly guardando = signal(false);
  protected readonly cargando = signal(false);

  // ---------- Imagen ----------
  protected readonly imagenActual = signal<string | null>(null); // la que ya tiene en el servidor
  protected readonly archivo = signal<File | null>(null);        // la nueva elegida
  protected readonly vistaPrevia = signal<string | null>(null);  // URL local para previsualizar
  protected readonly quitarImagen = signal(false);
  protected readonly imagenMostrada = computed(() =>
    this.vistaPrevia() ?? (this.quitarImagen() ? null : this.imagenActual()),
  );
  protected readonly errorImagen = signal('');

  protected readonly form = this.fb.nonNullable.group({
    codigo: ['', [Validators.required, Validators.maxLength(30)]],
    nombre: ['', [Validators.required, Validators.maxLength(120)]],
    descripcion: ['', [Validators.maxLength(255)]],
    precio: [0, [Validators.required, Validators.min(0.1)]],
    precioOferta: [null as number | null, [Validators.min(0.1)]],
    stock: [0, [Validators.required, Validators.min(0)]],
    stockMinimo: [5, [Validators.required, Validators.min(0)]],
    categoriaId: [0, [Validators.required, Validators.min(1)]],
    activo: [true],
  }, { validators: ofertaMenorQuePrecio });

  /** Nombre de la categoría elegida (para el ícono cuando no hay foto). */
  categoriaNombre(): string {
    return this.categorias().find((c) => c.id === this.form.controls.categoriaId.value)?.nombre ?? '';
  }

  get esEdicion(): boolean {
    return !!this.id();
  }

  ngOnInit(): void {
    this.categoriaService.listar().subscribe((c) => this.categorias.set(c.filter((x) => x.activo)));
    const id = this.id();
    if (id) {
      this.cargando.set(true);
      this.productoService.obtener(Number(id)).subscribe({
        next: (p) => {
          this.form.reset({
            codigo: p.codigo, nombre: p.nombre, descripcion: p.descripcion ?? '', precio: p.precio, precioOferta: p.precioOferta,
            stock: p.stock, stockMinimo: p.stockMinimo, categoriaId: p.categoriaId, activo: p.activo,
          });
          this.imagenActual.set(p.imagenUrl);
          this.cargando.set(false);
        },
        error: (e) => {
          this.notificacion.error(mensajeError(e));
          this.router.navigate(['/admin/productos']);
        },
      });
    }
  }

  ngOnDestroy(): void {
    this.liberarVistaPrevia();
  }

  /** Valida en el navegador el tipo y tamaño antes de subir. */
  seleccionarImagen(evento: Event): void {
    const input = evento.target as HTMLInputElement;
    const archivo = input.files?.[0];
    input.value = '';
    if (!archivo) return;
    if (!TIPOS_IMAGEN.includes(archivo.type)) {
      this.errorImagen.set('Formato no permitido. Use JPG, PNG o WEBP.');
      return;
    }
    if (archivo.size > MAXIMO_BYTES) {
      this.errorImagen.set('La imagen no debe superar 2 MB.');
      return;
    }
    this.errorImagen.set('');
    this.liberarVistaPrevia();
    this.archivo.set(archivo);
    this.vistaPrevia.set(URL.createObjectURL(archivo));
    this.quitarImagen.set(false);
  }

  quitarFoto(): void {
    this.liberarVistaPrevia();
    this.archivo.set(null);
    this.quitarImagen.set(!!this.imagenActual());
  }

  private liberarVistaPrevia(): void {
    const url = this.vistaPrevia();
    if (url) URL.revokeObjectURL(url);
    this.vistaPrevia.set(null);
  }

  /** Después de guardar los datos, sube o quita la foto si el usuario la cambió. */
  private procesarImagen(producto: Producto): Observable<Producto> {
    const archivo = this.archivo();
    if (archivo) return this.productoService.subirImagen(producto.id, archivo);
    if (this.quitarImagen()) return this.productoService.quitarImagen(producto.id);
    return of(producto);
  }

  error(campo: keyof typeof this.form.controls): string | null {
    const c = this.form.controls[campo];
    if (!c.touched || c.valid) return null;
    if (c.hasError('servidor')) return c.getError('servidor');
    if (c.hasError('required')) return 'Campo obligatorio';
    if (c.hasError('min')) return `El valor mínimo es ${c.getError('min').min}`;
    if (c.hasError('maxlength')) return `Máximo ${c.getError('maxlength').requiredLength} caracteres`;
    return 'Valor inválido';
  }

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const datos: ProductoRequest = { ...v, descripcion: v.descripcion || null, precioOferta: v.precioOferta || null };
    const id = this.id();
    const peticion = id ? this.productoService.actualizar(Number(id), datos) : this.productoService.crear(datos);

    this.guardando.set(true);
    peticion.pipe(switchMap((p) => this.procesarImagen(p))).subscribe({
      next: (p) => {
        this.notificacion.exito(`Producto "${p.nombre}" guardado correctamente`);
        this.router.navigate(['/admin/productos']);
      },
      error: (e) => {
        aplicarErroresServidor(this.form, e);
        this.notificacion.error(mensajeError(e));
        this.guardando.set(false);
      },
    });
  }
}
