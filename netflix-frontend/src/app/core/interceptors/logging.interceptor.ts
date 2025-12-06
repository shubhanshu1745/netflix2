/**
 * Logging Interceptor
 * Professional HTTP request/response logging with timing
 * 
 * Features:
 * - Logs request method, URL, and timing
 * - Only logs errors in production
 * - Color-coded status logging in development
 * - Integrates with LoggerService
 */
import { HttpInterceptorFn, HttpResponse, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { tap, catchError, throwError } from 'rxjs';
import { LoggerService } from '../services/logger.service';
import { environment } from '@env/environment';

export const loggingInterceptor: HttpInterceptorFn = (req, next) => {
  const logger = inject(LoggerService);
  const startTime = Date.now();
  
  if (environment.production) {
    return next(req).pipe(
      catchError((error: HttpErrorResponse) => {
        const duration = Date.now() - startTime;
        logger.httpError(req.method, req.url, error.status, error, duration);
        return throwError(() => error);
      })
    );
  }
  
  logger.httpRequest(req.method, req.url, req.body);
  
  return next(req).pipe(
    tap({
      next: (event) => {
        if (event instanceof HttpResponse) {
          const duration = Date.now() - startTime;
          logger.httpResponse(req.method, req.url, event.status, duration);
        }
      }
    }),
    catchError((error: HttpErrorResponse) => {
      const duration = Date.now() - startTime;
      logger.httpError(req.method, req.url, error.status, error, duration);
      return throwError(() => error);
    })
  );
};
