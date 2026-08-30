import { registerLocaleData } from '@angular/common';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import localePt from '@angular/common/locales/pt';
import {
  ApplicationConfig,
  LOCALE_ID,
  provideBrowserGlobalErrorListeners,
  provideZoneChangeDetection,
} from '@angular/core';
import { provideRouter, withComponentInputBinding } from '@angular/router';

import { routes } from './app.routes';
import { erroHttpInterceptor } from './nucleo/auth/erro-http-interceptor';
import { tokenInterceptor } from './nucleo/auth/token-interceptor';

// Faz o DatePipe formatar em portugues (dd/MM/yyyy). Sem isso o Angular so
// conhece en-US e a data sai no formato americano.
registerLocaleData(localePt);

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes, withComponentInputBinding()),
    // A ORDEM importa: o token e anexado primeiro, e o tratamento de erro
    // envolve a chamada ja com o header — e ele que ve o 401 da resposta.
    provideHttpClient(withInterceptors([tokenInterceptor, erroHttpInterceptor])),
    { provide: LOCALE_ID, useValue: 'pt-BR' },
  ],
};
