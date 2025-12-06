/**
 * Auth Interceptor
 * Adds JWT token to outgoing requests and handles token refresh
 */
import { HttpInterceptorFn, HttpRequest, HttpHandlerFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, switchMap, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';

export const authInterceptor: HttpInterceptorFn = (req: HttpRequest<unknown>, next: HttpHandlerFn) => {
  const authService = inject(AuthService);
  
  // Skip auth header for public endpoints
  const publicUrls = [
    '/auth/login', 
    '/auth/register', 
    '/auth/refresh', 
    '/admin/auth/',
    '/producer/auth/',
    '/public'
  ];
  const isPublicUrl = publicUrls.some(url => req.url.includes(url));
  
  if (isPublicUrl) {
    return next(req);
  }
  
  // Add auth token if available
  const token = authService.getAccessToken();
  if (token) {
    req = addTokenToRequest(req, token);
  }
  
  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      // Handle 401 Unauthorized - try to refresh token
      // Skip refresh for admin/producer routes as they have different auth flows
      const isAdminOrProducerRoute = req.url.includes('/admin/') || req.url.includes('/producer/');
      if (error.status === 401 && !req.url.includes('/auth/') && !isAdminOrProducerRoute) {
        return authService.refreshToken().pipe(
          switchMap(response => {
            const newToken = response.data.accessToken;
            return next(addTokenToRequest(req, newToken));
          }),
          catchError(refreshError => {
            authService.logout();
            return throwError(() => refreshError);
          })
        );
      }
      return throwError(() => error);
    })
  );
};

function addTokenToRequest(req: HttpRequest<unknown>, token: string): HttpRequest<unknown> {
  return req.clone({
    setHeaders: { Authorization: `Bearer ${token}` }
  });
}
