/**
 * Netflix Clone - Application Routes
 * Defines all routes with lazy loading for optimal performance
 * Three user roles: Consumer, Admin, Producer
 */
import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { guestGuard } from './core/guards/guest.guard';
import { adminGuard } from './core/guards/admin.guard';
import { producerGuard } from './core/guards/producer.guard';

export const routes: Routes = [
  // Default redirect to browse page
  {
    path: '',
    redirectTo: 'browse',
    pathMatch: 'full'
  },
  
  // Authentication routes (only for guests)
  {
    path: 'auth',
    canActivate: [guestGuard],
    loadChildren: () => import('./features/auth/auth.routes').then(m => m.AUTH_ROUTES)
  },
  
  // Landing page for non-authenticated users
  {
    path: 'landing',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/landing/landing.component').then(m => m.LandingComponent)
  },
  
  // Browse/Home page (requires authentication)
  {
    path: 'browse',
    canActivate: [authGuard],
    loadChildren: () => import('./features/browse/browse.routes').then(m => m.BROWSE_ROUTES)
  },
  
  // Video player (requires authentication)
  {
    path: 'watch/:id',
    canActivate: [authGuard],
    loadComponent: () => import('./features/watch/watch.component').then(m => m.WatchComponent)
  },
  
  // Search page (requires authentication)
  {
    path: 'search',
    canActivate: [authGuard],
    loadComponent: () => import('./features/search/search.component').then(m => m.SearchComponent)
  },
  
  // User profile (requires authentication)
  {
    path: 'profile',
    canActivate: [authGuard],
    loadChildren: () => import('./features/profile/profile.routes').then(m => m.PROFILE_ROUTES)
  },
  
  // My List / Watchlist (requires authentication)
  {
    path: 'my-list',
    canActivate: [authGuard],
    loadComponent: () => import('./features/my-list/my-list.component').then(m => m.MyListComponent)
  },
  
  // Subscription plans
  {
    path: 'subscription',
    loadChildren: () => import('./features/subscription/subscription.routes').then(m => m.SUBSCRIPTION_ROUTES)
  },
  
  // Admin Portal (guard applied at child route level to allow login page access)
  {
    path: 'admin',
    loadChildren: () => import('./features/admin/admin.routes').then(m => m.ADMIN_ROUTES)
  },
  
  // Producer Portal (guard applied at child route level to allow login page access)
  {
    path: 'producer',
    loadChildren: () => import('./features/producer/producer.routes').then(m => m.PRODUCER_ROUTES)
  },
  
  // 404 Not Found
  {
    path: '**',
    loadComponent: () => import('./shared/components/not-found/not-found.component').then(m => m.NotFoundComponent)
  }
];
