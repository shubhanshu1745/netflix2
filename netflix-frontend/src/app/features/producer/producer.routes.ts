/**
 * Producer Routes
 * Routes for producer feature module with lazy loading
 */
import { Routes } from '@angular/router';
import { producerGuard } from '@core/guards/producer.guard';

export const PRODUCER_ROUTES: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./login/producer-login.component').then(m => m.ProducerLoginComponent)
  },
  {
    path: '',
    canActivate: [producerGuard],
    loadComponent: () => import('./layout/producer-layout.component').then(m => m.ProducerLayoutComponent),
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full'
      },
      {
        path: 'dashboard',
        loadComponent: () => import('./dashboard/dashboard.component').then(m => m.ProducerDashboardComponent)
      },
      {
        path: 'videos',
        loadComponent: () => import('./videos/videos.component').then(m => m.ProducerVideosComponent)
      },
      {
        path: 'upload',
        loadComponent: () => import('./upload/upload.component').then(m => m.ProducerUploadComponent)
      },
      {
        path: 'analytics',
        loadComponent: () => import('./analytics/analytics.component').then(m => m.ProducerAnalyticsComponent)
      },
      {
        path: 'settings',
        loadComponent: () => import('./settings/settings.component').then(m => m.ProducerSettingsComponent)
      }
    ]
  }
];
