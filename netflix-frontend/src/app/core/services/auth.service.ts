/**
 * Authentication Service
 * Handles user authentication, token management, and session handling
 */
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { BehaviorSubject, Observable, tap, catchError, throwError, of, map } from 'rxjs';
import { environment } from '@env/environment';
import { StorageService } from './storage.service';
import { 
  LoginRequest, 
  RegisterRequest, 
  AuthResponse, 
  AuthUser,
  RefreshTokenRequest,
  JwtPayload 
} from '../models/auth.model';
import { ApiResponse } from '../models/api.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private storage = inject(StorageService);
  
  // API endpoint
  private readonly API_URL = `${environment.apiUrl}/auth`;
  
  // Storage keys
  private readonly TOKEN_KEY = environment.jwt.tokenKey;
  private readonly REFRESH_TOKEN_KEY = environment.jwt.refreshTokenKey;
  private readonly USER_KEY = 'netflix_user';
  
  // Current user state
  private currentUserSubject = new BehaviorSubject<AuthUser | null>(null);
  public currentUser$ = this.currentUserSubject.asObservable();
  
  // Authentication state
  private isAuthenticatedSubject = new BehaviorSubject<boolean>(false);
  public isAuthenticated$ = this.isAuthenticatedSubject.asObservable();
  
  constructor() {
    // Initialize auth state from storage on service creation
    this.initializeAuthState();
  }
  
  /**
   * Initialize authentication state from stored tokens
   */
  private initializeAuthState(): void {
    const token = this.getAccessToken();
    const user = this.storage.getItem<AuthUser>(this.USER_KEY);
    
    if (token && user && !this.isTokenExpired(token)) {
      this.currentUserSubject.next(user);
      this.isAuthenticatedSubject.next(true);
    } else {
      // Clear invalid/expired tokens
      this.clearAuthData();
    }
  }
  
  /**
   * Register a new user
   */
  register(request: RegisterRequest): Observable<ApiResponse<AuthResponse>> {
    return this.http.post<ApiResponse<AuthResponse>>(`${this.API_URL}/register`, request)
      .pipe(
        tap(response => {
          if (response.success && response.data) {
            this.handleAuthSuccess(response.data);
          }
        }),
        catchError(this.handleError)
      );
  }
  
  /**
   * Login with email and password
   */
  login(request: LoginRequest): Observable<ApiResponse<AuthResponse>> {
    return this.http.post<ApiResponse<AuthResponse>>(`${this.API_URL}/login`, request)
      .pipe(
        tap(response => {
          if (response.success && response.data) {
            this.handleAuthSuccess(response.data);
          }
        }),
        catchError(this.handleError)
      );
  }
  
  /**
   * Logout user and clear session
   */
  logout(): Observable<void> {
    const refreshToken = this.getRefreshToken();
    
    // Call logout endpoint if we have a refresh token
    const logoutRequest = refreshToken 
      ? this.http.post<void>(`${this.API_URL}/logout`, { refreshToken })
      : of(void 0);
    
    return logoutRequest.pipe(
      tap(() => {
        this.clearAuthData();
        this.router.navigate(['/landing']);
      }),
      catchError(() => {
        // Clear data even if logout request fails
        this.clearAuthData();
        this.router.navigate(['/landing']);
        return of(void 0);
      })
    );
  }
  
  /**
   * Refresh access token using refresh token
   */
  refreshToken(): Observable<ApiResponse<AuthResponse>> {
    const refreshToken = this.getRefreshToken();
    
    if (!refreshToken) {
      return throwError(() => new Error('No refresh token available'));
    }
    
    const request: RefreshTokenRequest = { refreshToken };
    
    return this.http.post<ApiResponse<AuthResponse>>(`${this.API_URL}/refresh`, request)
      .pipe(
        tap(response => {
          if (response.success && response.data) {
            this.handleAuthSuccess(response.data);
          }
        }),
        catchError(error => {
          // If refresh fails, logout user
          this.clearAuthData();
          this.router.navigate(['/auth/login']);
          return throwError(() => error);
        })
      );
  }
  
  /**
   * Handle successful authentication
   */
  private handleAuthSuccess(authResponse: AuthResponse): void {
    // Store tokens
    this.storage.setItem(this.TOKEN_KEY, authResponse.accessToken);
    this.storage.setItem(this.REFRESH_TOKEN_KEY, authResponse.refreshToken);
    this.storage.setItem(this.USER_KEY, authResponse.user);
    
    // Update state
    this.currentUserSubject.next(authResponse.user);
    this.isAuthenticatedSubject.next(true);
  }
  
  /**
   * Clear all authentication data
   */
  private clearAuthData(): void {
    this.storage.removeItem(this.TOKEN_KEY);
    this.storage.removeItem(this.REFRESH_TOKEN_KEY);
    this.storage.removeItem(this.USER_KEY);
    this.currentUserSubject.next(null);
    this.isAuthenticatedSubject.next(false);
  }
  
  /**
   * Get stored access token
   */
  getAccessToken(): string | null {
    const token = this.storage.getItem<string>(this.TOKEN_KEY);
    console.log('[AUTH-SERVICE] getAccessToken() called, token key:', this.TOKEN_KEY);
    console.log('[AUTH-SERVICE] Token found:', token ? `Token exists (${token.substring(0, 20)}...)` : '❌ NO TOKEN');
    return token;
  }
  
  /**
   * Get stored refresh token
   */
  getRefreshToken(): string | null {
    return this.storage.getItem<string>(this.REFRESH_TOKEN_KEY);
  }
  
  /**
   * Get current user
   */
  getCurrentUser(): AuthUser | null {
    const user = this.currentUserSubject.value;
    console.log('[AUTH-SERVICE] getCurrentUser() called, returning:', user ? `User (${user.email}, role: ${user.role})` : 'null');
    return user;
  }
  
  /**
   * Check if user is authenticated
   */
  isAuthenticated(): boolean {
    const isAuth = this.isAuthenticatedSubject.value;
    console.log('[AUTH-SERVICE] isAuthenticated() called, returning:', isAuth);
    return isAuth;
  }
  
  /**
   * Set authentication state (used by admin/producer login)
   */
  setAuthState(user: AuthUser): void {
    console.log('[AUTH-SERVICE] setAuthState() called');
    console.log('[AUTH-SERVICE] User being set:', user);
    console.log('[AUTH-SERVICE] User role:', user?.role);
    console.log('[AUTH-SERVICE] User ID:', user?.id);
    console.log('[AUTH-SERVICE] User email:', user?.email);
    
    // Check if token exists before setting state
    const token = this.getAccessToken();
    console.log('[AUTH-SERVICE] Token check before setAuthState:', token ? 'Token exists' : '❌ NO TOKEN');
    
    this.currentUserSubject.next(user);
    this.isAuthenticatedSubject.next(true);
    
    // Verify state was set
    const currentUser = this.currentUserSubject.value;
    const isAuth = this.isAuthenticatedSubject.value;
    console.log('[AUTH-SERVICE] ✅ State updated:');
    console.log('[AUTH-SERVICE]   - Current user set:', currentUser ? 'YES' : '❌ NO');
    console.log('[AUTH-SERVICE]   - Is authenticated set:', isAuth);
    console.log('[AUTH-SERVICE]   - Current user role:', currentUser?.role);
  }
  
  /**
   * Check if token is expired
   */
  isTokenExpired(token: string): boolean {
    try {
      const payload = this.decodeToken(token);
      if (!payload || !payload.exp) return true;
      
      // Check if token expires in less than 60 seconds
      const expirationDate = new Date(payload.exp * 1000);
      const now = new Date();
      return expirationDate.getTime() - now.getTime() < 60000;
    } catch {
      return true;
    }
  }
  
  /**
   * Decode JWT token payload
   */
  private decodeToken(token: string): JwtPayload | null {
    try {
      const base64Url = token.split('.')[1];
      const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
      const jsonPayload = decodeURIComponent(
        atob(base64)
          .split('')
          .map(c => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
          .join('')
      );
      return JSON.parse(jsonPayload);
    } catch {
      return null;
    }
  }
  
  /**
   * Handle HTTP errors
   */
  private handleError(error: any): Observable<never> {
    let errorMessage = 'An error occurred';
    
    if (error.error?.message) {
      errorMessage = error.error.message;
    } else if (error.message) {
      errorMessage = error.message;
    }
    
    return throwError(() => new Error(errorMessage));
  }
}
