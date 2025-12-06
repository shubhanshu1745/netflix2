/**
 * Producer Guard
 * Protects routes that require producer role
 */
import { inject } from '@angular/core';
import { Router, CanActivateFn } from '@angular/router';
import { AuthService } from '../services/auth.service';

// Valid producer roles
const PRODUCER_ROLES = ['PRODUCER', 'ADMIN', 'SUPER_ADMIN'];

// Producer statuses that allow access (from backend: PENDING, VERIFIED, SUSPENDED, REJECTED)
const ALLOWED_PRODUCER_STATUSES = ['VERIFIED'];

export const producerGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);
  
  const user = authService.getCurrentUser();
  
  if (user && user.role) {
    const userRole = user.role.toUpperCase();
    
    // Check if user has producer or admin role
    const hasProducerRole = PRODUCER_ROLES.includes(userRole);
    
    // For producers, also check status if available
    if (hasProducerRole) {
      // If producer status exists, verify it's allowed
      if (user.producerStatus) {
        const status = user.producerStatus.toUpperCase();
        if (!ALLOWED_PRODUCER_STATUSES.includes(status)) {
          // Producer account pending or rejected
          router.navigate(['/producer/login'], { 
            queryParams: { error: 'account_pending' } 
          });
          return false;
        }
      }
      return true;
    }
  }
  
  // Not authenticated - redirect to producer login
  if (!authService.isAuthenticated()) {
    router.navigate(['/producer/login']);
  } else {
    // Authenticated but not producer - redirect to browse
    router.navigate(['/browse']);
  }
  
  return false;
};
