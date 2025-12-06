/**
 * Guest Guard
 * Prevents authenticated users from accessing guest-only pages (login, register)
 */
import { inject } from '@angular/core';
import { Router, CanActivateFn } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const guestGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);
  
  if (!authService.isAuthenticated()) {
    return true;
  }
  
  // User is already authenticated, redirect to browse
  router.navigate(['/browse']);
  return false;
};
