/**
 * Error Interceptor
 * Handles HTTP errors globally and shows notifications
 * Includes admin/producer-specific redirect handling
 * 
 * Requirements: 1.5, 2.1
 */
import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { NotificationService } from '../services/notification.service';
import { AuthService } from '../services/auth.service';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const notification = inject(NotificationService);
  const router = inject(Router);
  const authService = inject(AuthService);
  
  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      let errorMessage = 'An unexpected error occurred';
      
      if (error.error instanceof ErrorEvent) {
        // Client-side error
        errorMessage = error.error.message;
      } else {
        // Server-side error
        switch (error.status) {
          case 0:
            errorMessage = 'Unable to connect to server. Please check your connection.';
            break;
          case 400:
            errorMessage = error.error?.message || 'Invalid request';
            break;
          case 401:
            errorMessage = handleUnauthorized(req.url, router, authService);
            break;
          case 403:
            errorMessage = handleForbidden(req.url, router, notification);
            break;
          case 404:
            errorMessage = 'The requested resource was not found';
            break;
          case 429:
            errorMessage = 'Too many requests. Please try again later.';
            break;
          case 500:
            errorMessage = 'Server error. Please try again later.';
            break;
          default:
            errorMessage = error.error?.message || `Error: ${error.status}`;
        }
      }
      
      // Show error notification (skip for 401 as it's handled with redirect)
      if (error.status !== 401 && error.status !== 403) {
        notification.error(errorMessage);
      }
      
      return throwError(() => error);
    })
  );
};

/**
 * Handle 401 Unauthorized errors with context-aware redirects
 */
function handleUnauthorized(url: string, router: Router, authService: AuthService): string {
  const currentUrl = router.url;
  
  // Skip redirect if we're already on a login page (login just happened)
  if (currentUrl.includes('/login')) {
    return 'Authentication failed';
  }
  
  // Check if this is an admin route
  if (currentUrl.startsWith('/admin') || url.includes('/admin/')) {
    authService.logout();
    router.navigate(['/admin/login'], {
      queryParams: { 
        returnUrl: currentUrl,
        error: 'session_expired'
      }
    });
    return 'Admin session expired. Please login again.';
  }
  
  // Check if this is a producer route
  if (currentUrl.startsWith('/producer') || url.includes('/producer/')) {
    authService.logout();
    router.navigate(['/producer/login'], {
      queryParams: { 
        returnUrl: currentUrl,
        error: 'session_expired'
      }
    });
    return 'Producer session expired. Please login again.';
  }
  
  // Default user route
  return 'Please login to continue';
}

/**
 * Handle 403 Forbidden errors with context-aware redirects
 */
function handleForbidden(url: string, router: Router, notification: NotificationService): string {
  const currentUrl = router.url;
  
  // Check if trying to access admin routes without permission
  if (currentUrl.startsWith('/admin') || url.includes('/admin/')) {
    notification.error('You do not have admin privileges');
    router.navigate(['/browse']);
    return 'Admin access denied';
  }
  
  // Check if trying to access producer routes without permission
  if (currentUrl.startsWith('/producer') || url.includes('/producer/')) {
    notification.error('You do not have producer privileges');
    router.navigate(['/browse']);
    return 'Producer access denied';
  }
  
  notification.error('You do not have permission to perform this action');
  return 'Access denied';
}
