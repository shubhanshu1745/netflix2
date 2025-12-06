/**
 * Admin Routes
 * Routes for admin feature module with lazy loading
 */
import { Routes } from '@angular/router';
import { adminGuard } from '@core/guards/admin.guard';

export const ADMIN_ROUTES: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./login/admin-login.component').then(m => m.AdminLoginComponent)
  },
  {
    path: '',
    canActivate: [adminGuard],
    loadComponent: () => import('./layout/admin-layout.component').then(m => m.AdminLayoutComponent),
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full'
      },
      {
        path: 'dashboard',
        loadComponent: () => import('./dashboard/dashboard.component').then(m => m.AdminDashboardComponent)
      },
      {
        path: 'videos',
        loadComponent: () => import('./videos/videos.component').then(m => m.AdminVideosComponent)
      },
      {
        path: 'users',
        loadComponent: () => import('./users/users.component').then(m => m.AdminUsersComponent)
      },
      {
        path: 'categories',
        loadComponent: () => import('./categories/categories.component').then(m => m.AdminCategoriesComponent)
      },
      {
        path: 'subscriptions',
        loadComponent: () => import('./subscriptions/subscriptions.component').then(m => m.AdminSubscriptionsComponent)
      },
      {
        path: 'producers',
        loadComponent: () => import('./producers/producers.component').then(m => m.AdminProducersComponent)
      },
      {
        path: 'audit-logs',
        loadComponent: () => import('./audit-logs/audit-logs.component').then(m => m.AdminAuditLogsComponent)
      }
    ]
  }
];
