import { Directive, TemplateRef, ViewContainerRef, effect, inject, input } from '@angular/core';
import { Rol } from '../../core/models/models';
import { AuthService } from '../../core/services/auth.service';

/**
 * DIRECTIVA ESTRUCTURAL personalizada (como *ngIf, pero por rol).
 * Uso: <button *appSiRol="'ADMIN'">Eliminar</button>
 * Solo muestra el elemento si el usuario conectado tiene ese rol.
 */
@Directive({ selector: '[appSiRol]' })
export class SiRolDirective {
  private readonly plantilla = inject(TemplateRef<unknown>);
  private readonly contenedor = inject(ViewContainerRef);
  private readonly auth = inject(AuthService);
  private visible = false;

  readonly appSiRol = input.required<Rol>();

  constructor() {
    effect(() => {
      const mostrar = this.auth.sesion()?.rol === this.appSiRol();
      if (mostrar && !this.visible) {
        this.contenedor.createEmbeddedView(this.plantilla);
        this.visible = true;
      } else if (!mostrar && this.visible) {
        this.contenedor.clear();
        this.visible = false;
      }
    });
  }
}
