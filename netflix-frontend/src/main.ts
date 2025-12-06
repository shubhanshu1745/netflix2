/**
 * Netflix Clone - Application Bootstrap
 * Main entry point for the Angular application
 */
import { bootstrapApplication } from '@angular/platform-browser';
import { provideRouter, withViewTransitions, withComponentInputBinding } from '@angular/router';
import { provideAnimationsAsync } from '@angular/platform-browser/animations/async';
import { provideHttpClient, withInterceptors, withFetch } from '@angular/common/http';
import { provideStore } from '@ngrx/store';
import { provideEffects } from '@ngrx/effects';
import { provideStoreDevtools } from '@ngrx/store-devtools';
import { importProvidersFrom } from '@angular/core';
import { MatSnackBarModule } from '@angular/material/snack-bar';

import { AppComponent } from './app/app.component';
import { routes } from './app/app.routes';
import { authInterceptor } from './app/core/interceptors/auth.interceptor';
import { errorInterceptor } from './app/core/interceptors/error.interceptor';
import { loadingInterceptor } from './app/core/interceptors/loading.interceptor';
import { authReducer } from './app/core/store/auth/auth.reducer';
import { videoReducer } from './app/core/store/video/video.reducer';
import { AuthEffects } from './app/core/store/auth/auth.effects';
import { VideoEffects } from './app/core/store/video/video.effects';
import { environment } from './environments/environment';

// Bootstrap the application with all providers
bootstrapApplication(AppComponent, {
  providers: [
    // Router with view transitions for smooth navigation
    provideRouter(
      routes,
      withViewTransitions(),
      withComponentInputBinding()
    ),
    
    // Animations for Material components
    provideAnimationsAsync(),
    
    // HTTP Client with interceptors
    provideHttpClient(
      withFetch(),
      withInterceptors([
        authInterceptor,
        errorInterceptor,
        loadingInterceptor
      ])
    ),
    
    // NgRx Store for state management
    provideStore({
      auth: authReducer,
      video: videoReducer
    }),
    
    // NgRx Effects for side effects
    provideEffects([AuthEffects, VideoEffects]),
    
    // Store DevTools (only in development)
    provideStoreDevtools({
      maxAge: 25,
      logOnly: environment.production,
      autoPause: true,
      trace: false,
      traceLimit: 75
    }),
    
    // Material modules that need to be imported globally
    importProvidersFrom(MatSnackBarModule)
  ]
}).catch(err => console.error('Application bootstrap failed:', err));
