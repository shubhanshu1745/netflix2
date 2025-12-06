/**
 * Admin Guard
 * Protects routes that require admin role
 */
import { inject } from '@angular/core';
import { Router, CanActivateFn } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { StorageService } from '../services/storage.service';
import { environment } from '@env/environment';
import { AuthUser } from '../models/auth.model';

// Valid admin roles from backend and frontend
const ADMIN_ROLES = ['ADMIN', 'SUPER_ADMIN', 'CONTENT_ADMIN', 'CONTENT_MODERATOR'];

export const adminGuard: CanActivateFn = () => {
  console.log('[ADMIN-GUARD] 🔒 Guard activated - checking admin access');
  console.log('[ADMIN-GUARD] Current route:', window.location.pathname);
  
  const authService = inject(AuthService);
  const router = inject(Router);
  const storage = inject(StorageService);
  
  console.log('[ADMIN-GUARD] Step 1: Checking token...');
  // Check if user has a valid token (check both in-memory and storage)
  const tokenFromService = authService.getAccessToken();
  const tokenFromStorage = storage.getItem<string>(environment.jwt.tokenKey);
  const token = tokenFromService || tokenFromStorage;
  
  console.log('[ADMIN-GUARD] Token from service:', tokenFromService ? 'Found' : '❌ Not found');
  console.log('[ADMIN-GUARD] Token from storage:', tokenFromStorage ? 'Found' : '❌ Not found');
  console.log('[ADMIN-GUARD] Final token check:', token ? '✅ Token exists' : '❌ NO TOKEN');
  
  console.log('[ADMIN-GUARD] Step 2: Checking user...');
  let user = authService.getCurrentUser();
  console.log('[ADMIN-GUARD] User from service:', user ? `Found (${user.email}, role: ${user.role})` : '❌ Not found');
  
  // If user not in memory, try to get from storage
  if (!user) {
    console.log('[ADMIN-GUARD] User not in memory, checking storage...');
    user = storage.getItem<AuthUser>('netflix_user');
    console.log('[ADMIN-GUARD] User from storage:', user ? `Found (${user.email}, role: ${user.role})` : '❌ Not found');
    
    // If found in storage, update auth service state
    if (user && token) {
      console.log('[ADMIN-GUARD] Updating auth service state from storage...');
      authService.setAuthState(user);
      // Re-check after update
      user = authService.getCurrentUser();
      console.log('[ADMIN-GUARD] User after state update:', user ? `Found (${user.email}, role: ${user.role})` : '❌ Still not found');
    }
  }
  
  console.log('[ADMIN-GUARD] Step 3: Checking authentication status...');
  const isAuthFromService = authService.isAuthenticated();
  const isAuthFromCheck = !!token && !!user;
  const isAuthenticated = isAuthFromService || isAuthFromCheck;
  
  console.log('[ADMIN-GUARD] Is authenticated (service):', isAuthFromService);
  console.log('[ADMIN-GUARD] Is authenticated (check):', isAuthFromCheck);
  console.log('[ADMIN-GUARD] Final authenticated check:', isAuthenticated);
  
  console.log('[ADMIN-GUARD] Step 4: Validation summary:');
  console.log('[ADMIN-GUARD]   - Has token:', !!token);
  console.log('[ADMIN-GUARD]   - Has user:', !!user);
  console.log('[ADMIN-GUARD]   - Is authenticated:', isAuthenticated);
  console.log('[ADMIN-GUARD]   - User role:', user?.role);
  
  // Must have token, user, and be authenticated
  if (!token || !user || !isAuthenticated) {
    console.error('[ADMIN-GUARD] ❌ ACCESS DENIED - Missing requirements:');
    console.error('[ADMIN-GUARD]   - Token missing:', !token);
    console.error('[ADMIN-GUARD]   - User missing:', !user);
    console.error('[ADMIN-GUARD]   - Not authenticated:', !isAuthenticated);
    console.log('[ADMIN-GUARD] 🔄 Redirecting to /admin/login...');
    router.navigate(['/admin/login']).then(
      (success) => console.log('[ADMIN-GUARD] Redirect successful:', success),
      (error) => console.error('[ADMIN-GUARD] Redirect failed:', error)
    );
    return false;
  }
  
  console.log('[ADMIN-GUARD] Step 5: Checking admin role...');
  // Check if user has any admin role
  if (user.role) {
    const userRole = user.role.toUpperCase();
    console.log('[ADMIN-GUARD] User role (uppercase):', userRole);
    console.log('[ADMIN-GUARD] Valid admin roles:', ADMIN_ROLES);
    const isAdmin = ADMIN_ROLES.includes(userRole) || userRole.includes('ADMIN');
    console.log('[ADMIN-GUARD] Is admin role check:', isAdmin);
    console.log('[ADMIN-GUARD]   - In ADMIN_ROLES array:', ADMIN_ROLES.includes(userRole));
    console.log('[ADMIN-GUARD]   - Contains "ADMIN":', userRole.includes('ADMIN'));
    
    if (isAdmin) {
      console.log('[ADMIN-GUARD] ✅ ACCESS GRANTED - User has admin role');
      return true;
    } else {
      console.error('[ADMIN-GUARD] ❌ ACCESS DENIED - User does not have admin role');
      console.error('[ADMIN-GUARD] User role:', userRole, 'is not in', ADMIN_ROLES);
    }
  } else {
    console.error('[ADMIN-GUARD] ❌ ACCESS DENIED - User has no role property');
    console.error('[ADMIN-GUARD] User object:', user);
  }
  
  // Authenticated but not admin - redirect to browse
  console.log('[ADMIN-GUARD] 🔄 User authenticated but not admin, redirecting to /browse...');
  router.navigate(['/browse']).then(
    (success) => console.log('[ADMIN-GUARD] Redirect to browse successful:', success),
    (error) => console.error('[ADMIN-GUARD] Redirect to browse failed:', error)
  );
  return false;
};
