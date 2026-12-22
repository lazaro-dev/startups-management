import { provideHttpClient, withInterceptors } from '@angular/common/http';
import {
  ApplicationConfig,
  inject,
  provideAppInitializer,
  provideBrowserGlobalErrorListeners,
} from '@angular/core';
import { provideRouter } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { routes } from '@/app/app.routes';
import { authInterceptor } from '@/app/core/auth/interceptors/auth.interceptor';
import { AuthStateService } from '@/app/core/auth/services/auth-state.service';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideHttpClient(withInterceptors([authInterceptor])),
    provideRouter(routes),
    // Recupera o usuário do token salvo antes da primeira navegação, para os guards já o conhecerem.
    provideAppInitializer(() => firstValueFrom(inject(AuthStateService).restore())),
  ],
};
