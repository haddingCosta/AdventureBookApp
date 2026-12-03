import { APP_INITIALIZER, ApplicationConfig, provideZoneChangeDetection } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors, withXhr } from '@angular/common/http';
import Keycloak from 'keycloak-js';

import { AppComponent } from './app/app.component';
import { routes } from './app/app.routes';
import { tokenInterceptor } from './app/core/interceptors/token.interceptor';
import { environment } from './environments/environment';

function initializeKeycloak(keycloak: Keycloak) {
  return async () => {
    try {
      const authenticated = await keycloak.init({
        onLoad: 'check-sso',
        checkLoginIframe: false
      });

      if (!authenticated) {
        await keycloak.login({
          redirectUri: window.location.origin + window.location.pathname
        });
        return false;
      }

      return true;
    } catch (err) {
      // Keycloak desligado/inacessível -> modo convidado sem bloqueio
      console.warn('Keycloak indisponível; a continuar em modo convidado:', err);
      return false;
    }
  };
}

const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideHttpClient(withXhr(), withInterceptors([tokenInterceptor])),
    {
      provide: Keycloak,
      useValue: new Keycloak({
        url: environment.keycloak.url,
        realm: environment.keycloak.realm,
        clientId: environment.keycloak.clientId
      })
    },
    {
      provide: APP_INITIALIZER,
      useFactory: initializeKeycloak,
      deps: [Keycloak],
      multi: true
    }
  ]
};

bootstrapApplication(AppComponent, {...appConfig, providers: [provideZoneChangeDetection(), ...appConfig.providers]})
  .catch((err) => console.error(err));