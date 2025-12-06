/**
 * Authentication-related models and interfaces
 * Defines all auth data structures
 */

// Login request payload
export interface LoginRequest {
  email: string;
  password: string;
  rememberMe?: boolean;
}

// Registration request payload
export interface RegisterRequest {
  email: string;
  password: string;
  confirmPassword?: string;
  firstName?: string;
  lastName?: string;
  acceptTerms?: boolean;
}

// Authentication response from server
export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;        // Seconds until token expires
  user: AuthUser;
}

// Minimal user info returned with auth
export interface AuthUser {
  id: string;
  email: string;
  name?: string;
  role: 'USER' | 'ADMIN' | 'SUPER_ADMIN' | 'CONTENT_ADMIN' | 'PRODUCER';
  avatar?: string;
  verified?: boolean;
  permissions?: string[];
  twoFactorEnabled?: boolean;
  producerStatus?: 'PENDING' | 'VERIFIED' | 'REJECTED' | 'SUSPENDED';
  subscriptionPlan?: string;
  createdAt?: string;
  lastLogin?: string;
}

// Token refresh request
export interface RefreshTokenRequest {
  refreshToken: string;
}

// Password reset request
export interface PasswordResetRequest {
  email: string;
}

// Password reset confirmation
export interface PasswordResetConfirmRequest {
  token: string;
  newPassword: string;
  confirmPassword: string;
}

// Change password request
export interface ChangePasswordRequest {
  currentPassword: string;
  newPassword: string;
  confirmPassword: string;
}

// Decoded JWT token payload
export interface JwtPayload {
  sub: string;              // User ID
  email: string;
  roles: string[];
  iat: number;              // Issued at timestamp
  exp: number;              // Expiration timestamp
}

// Auth state for NgRx store
export interface AuthState {
  user: AuthUser | null;
  accessToken: string | null;
  refreshToken: string | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  error: string | null;
}