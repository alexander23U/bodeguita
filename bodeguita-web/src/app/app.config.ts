import { ApplicationConfig, LOCALE_ID, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { registerLocaleData } from '@angular/common';
import localeEsPE from '@angular/common/locales/es-PE';

import { routes } from './app.routes';
import { authInterceptor } from './core/interceptors/auth.interceptor';

registerLocaleData(localeEsPE);

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    // Router: los parámetros de la ruta (:id) llegan como input() del componente
    provideRouter(routes, withComponentInputBinding()),
    // HttpClient + interceptor que agrega el JWT a cada petición
    provideHttpClient(withInterceptors([authInterceptor])),
    // Fechas y números en formato peruano
    { provide: LOCALE_ID, useValue: 'es-PE' },
  ],
};
