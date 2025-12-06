/**
 * Admin Login Component
 * Login page for admin portal with separate API endpoint
 */
import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { HttpClient } from '@angular/common/http';
import { environment } from '@env/environment';
import { StorageService } from '@core/services/storage.service';
import { AuthService } from '@core/services/auth.service';

@Component({
  selector: 'app-admin-login',
  standalone: true,
  imports: [CommonModule, RouterModule, ReactiveFormsModule, MatIconModule],
  template: `
    <div class="login-page">
      <header class="login-header">
        <span class="logo">NETFLIX <span class="portal-badge">ADMIN</span></span>
      </header>
      
      <div class="login-container">
        <div class="login-form-wrapper">
          <h1>Admin Sign In</h1>
          
          @if (error()) {
            <div class="error-banner">{{ error() }}</div>
          }
          
          <form [formGroup]="loginForm" (ngSubmit)="onSubmit()">
            <div class="form-group">
              <input 
                type="email" 
                formControlName="email"
                class="form-control"
                [class.has-value]="loginForm.get('email')?.value"
                [class.is-invalid]="loginForm.get('email')?.invalid && loginForm.get('email')?.touched">
              <label>Admin Email</label>
              @if (loginForm.get('email')?.invalid && loginForm.get('email')?.touched) {
                <span class="form-error">Please enter a valid email address.</span>
              }
            </div>
            
            <div class="form-group">
              <input 
                [type]="showPassword() ? 'text' : 'password'"
                formControlName="password"
                class="form-control"
                [class.has-value]="loginForm.get('password')?.value"
                [class.is-invalid]="loginForm.get('password')?.invalid && loginForm.get('password')?.touched">
              <label>Password</label>
              <button type="button" class="toggle-password" (click)="showPassword.set(!showPassword())">
                {{ showPassword() ? 'HIDE' : 'SHOW' }}
              </button>
              @if (loginForm.get('password')?.invalid && loginForm.get('password')?.touched) {
                <span class="form-error">Password is required.</span>
              }
            </div>
            
            <button type="submit" class="btn-netflix btn-primary btn-submit" [disabled]="loading()">
              @if (loading()) {
                <span class="spinner"></span>
              } @else {
                Sign In
              }
            </button>
          </form>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .login-page {
      min-height: 100vh;
      background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
    }
    
    .login-header {
      padding: 24px 4%;
      .logo {
        font-family: 'Bebas Neue', Impact, sans-serif;
        font-size: 2rem;
        color: var(--netflix-red);
        letter-spacing: 3px;
        .portal-badge {
          background: #e50914;
          color: white;
          padding: 4px 12px;
          border-radius: 4px;
          font-size: 0.8rem;
          margin-left: 10px;
          vertical-align: middle;
        }
      }
    }
    
    .login-container {
      display: flex;
      justify-content: center;
      padding: 60px 20px;
    }
    
    .login-form-wrapper {
      background: rgba(0, 0, 0, 0.8);
      border-radius: 8px;
      padding: 60px 68px 40px;
      width: 100%;
      max-width: 450px;
      
      h1 {
        font-size: 2rem;
        margin-bottom: 28px;
        color: white;
      }
    }
    
    .error-banner {
      background: #e87c03;
      color: white;
      padding: 12px 20px;
      border-radius: 4px;
      margin-bottom: 20px;
    }
    
    .form-group {
      position: relative;
      margin-bottom: 16px;
      
      .form-control {
        width: 100%;
        padding: 16px 20px 4px;
        height: 50px;
        background: #333;
        border: none;
        border-radius: 4px;
        color: white;
        font-size: 1rem;
        
        &:focus {
          outline: none;
          background: #454545;
        }
        
        &:focus + label, &.has-value + label {
          top: 6px;
          font-size: 0.7rem;
        }
      }
      
      label {
        position: absolute;
        top: 50%;
        left: 20px;
        transform: translateY(-50%);
        color: #8c8c8c;
        transition: all 150ms;
        pointer-events: none;
      }
      
      .toggle-password {
        position: absolute;
        right: 12px;
        top: 50%;
        transform: translateY(-50%);
        background: none;
        border: none;
        color: #8c8c8c;
        cursor: pointer;
      }
      
      .form-error {
        color: #e87c03;
        font-size: 0.8rem;
        margin-top: 6px;
        display: block;
      }
    }
    
    .btn-submit {
      width: 100%;
      padding: 16px;
      margin-top: 24px;
      font-size: 1rem;
      font-weight: 600;
      border-radius: 4px;
      
      .spinner {
        width: 20px;
        height: 20px;
        border: 2px solid transparent;
        border-top-color: white;
        border-radius: 50%;
        animation: spin 0.8s linear infinite;
      }
    }
    
    @keyframes spin { to { transform: rotate(360deg); } }
  `]
})
export class AdminLoginComponent {
  private fb = inject(FormBuilder);
  private http = inject(HttpClient);
  private router = inject(Router);
  private storage = inject(StorageService);
  private authService = inject(AuthService);
  
  showPassword = signal(false);
  loading = signal(false);
  error = signal<string | null>(null);
  
  loginForm: FormGroup = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required]]
  });
  
  onSubmit(): void {
    console.log('[ADMIN-LOGIN] Form submitted');
    console.log('[ADMIN-LOGIN] Form valid:', this.loginForm.valid);
    
    if (this.loginForm.valid) {
      this.loading.set(true);
      this.error.set(null);
      
      const { email, password } = this.loginForm.value;
      console.log('[ADMIN-LOGIN] Making login request for email:', email);
      console.log('[ADMIN-LOGIN] API URL:', `${environment.apiUrl}/admin/auth/login`);
      console.log('[ADMIN-LOGIN] Request payload:', { email, password: '***' });
      console.log('[ADMIN-LOGIN] Subscribing to HTTP request...');
      
      this.http.post<any>(`${environment.apiUrl}/admin/auth/login`, { email, password })
        .subscribe({
          next: (response) => {
            console.log('[ADMIN-LOGIN] ========================================');
            console.log('[ADMIN-LOGIN] ✅ SUBSCRIBE NEXT CALLBACK TRIGGERED');
            console.log('[ADMIN-LOGIN] ========================================');
            console.log('[ADMIN-LOGIN] ✅ Login response received (RAW):', response);
            console.log('[ADMIN-LOGIN] Response type:', Array.isArray(response) ? 'ARRAY' : typeof response);
            console.log('[ADMIN-LOGIN] Response is array:', Array.isArray(response));
            
            // Handle response that might be an array or object
            let responseData = response;
            if (Array.isArray(response) && response.length > 0) {
              console.log('[ADMIN-LOGIN] Response is array, extracting first element');
              responseData = response[0];
            }
            
            console.log('[ADMIN-LOGIN] Processed response:', responseData);
            console.log('[ADMIN-LOGIN] Response success:', responseData?.success);
            console.log('[ADMIN-LOGIN] Response data:', responseData?.data);
            console.log('[ADMIN-LOGIN] Response message:', responseData?.message);
            
            // Check if response has success and data
            if (responseData?.success && responseData?.data) {
              const data = responseData.data;
              console.log('[ADMIN-LOGIN] ✅ Response is valid, processing data...');
              // API returns 'token' not 'accessToken'
              const token = data.token || data.accessToken;
              console.log('[ADMIN-LOGIN] Token extracted:', token ? 'Token exists' : 'NO TOKEN');
              console.log('[ADMIN-LOGIN] Token value (first 20 chars):', token ? token.substring(0, 20) + '...' : 'null');
              
              if (!token) {
                console.error('[ADMIN-LOGIN] ❌ ERROR: No token received in response');
                this.error.set('Invalid response: No token received');
                this.loading.set(false);
                return;
              }
              
              // Map backend admin user to AuthUser format
              // Backend returns role as enum: SUPER_ADMIN, CONTENT_MODERATOR
              const adminUser = data.user;
              console.log('[ADMIN-LOGIN] Admin user from response:', adminUser);
              console.log('[ADMIN-LOGIN] Backend role:', adminUser?.role);
              
              const mappedUser = {
                id: adminUser.id,
                email: adminUser.email,
                name: adminUser.name,
                // Map backend roles to frontend expected format
                role: this.mapAdminRole(adminUser.role),
                permissions: adminUser.permissions || [],
                lastLogin: adminUser.lastLogin,
                createdAt: adminUser.createdAt
              };
              console.log('[ADMIN-LOGIN] Mapped user object:', mappedUser);
              console.log('[ADMIN-LOGIN] Mapped role:', mappedUser.role);
              
              // Use the correct storage keys from environment config
              console.log('[ADMIN-LOGIN] Storing token with key:', environment.jwt.tokenKey);
              console.log('[ADMIN-LOGIN] Storing refresh token with key:', environment.jwt.refreshTokenKey);
              console.log('[ADMIN-LOGIN] Storing user with key: netflix_user');
              
              this.storage.setItem(environment.jwt.tokenKey, token);
              this.storage.setItem(environment.jwt.refreshTokenKey, data.refreshToken);
              this.storage.setItem('netflix_user', mappedUser);
              
              // Verify storage
              const storedToken = this.storage.getItem<string>(environment.jwt.tokenKey);
              const storedUser = this.storage.getItem<any>('netflix_user');
              console.log('[ADMIN-LOGIN] ✅ Token stored successfully:', storedToken ? 'Token found in storage' : '❌ Token NOT in storage');
              console.log('[ADMIN-LOGIN] ✅ User stored successfully:', storedUser ? 'User found in storage' : '❌ User NOT in storage');
              console.log('[ADMIN-LOGIN] Stored user role:', storedUser?.role);
              
              // Update auth service state so guards work properly
              // This must be called before navigation to ensure guard can access the state
              console.log('[ADMIN-LOGIN] Calling authService.setAuthState()...');
              this.authService.setAuthState(mappedUser);
              
              // Verify auth service state
              const currentUser = this.authService.getCurrentUser();
              const isAuth = this.authService.isAuthenticated();
              const authToken = this.authService.getAccessToken();
              console.log('[ADMIN-LOGIN] ✅ Auth service state after setAuthState:');
              console.log('[ADMIN-LOGIN]   - Current user:', currentUser);
              console.log('[ADMIN-LOGIN]   - Is authenticated:', isAuth);
              console.log('[ADMIN-LOGIN]   - Access token:', authToken ? 'Token exists' : '❌ NO TOKEN');
              
              // Navigate to admin dashboard
              // The guard will check both in-memory state and storage, so navigation should work
              console.log('[ADMIN-LOGIN] 🚀 Attempting navigation to /admin/dashboard...');
              console.log('[ADMIN-LOGIN] Current route before navigation:', this.router.url);
              
              this.router.navigate(['/admin/dashboard']).then(
                (success) => {
                  console.log('[ADMIN-LOGIN] ✅ Navigation SUCCESS:', success);
                  console.log('[ADMIN-LOGIN] Current route after navigation:', this.router.url);
                  this.loading.set(false);
                },
                (error) => {
                  console.error('[ADMIN-LOGIN] ❌ Navigation FAILED:', error);
                  console.error('[ADMIN-LOGIN] Navigation error details:', JSON.stringify(error, null, 2));
                  this.error.set('Failed to navigate to dashboard');
                  this.loading.set(false);
                }
              );
            } else {
              console.error('[ADMIN-LOGIN] ❌ Invalid response structure');
              console.error('[ADMIN-LOGIN] Response (raw):', response);
              console.error('[ADMIN-LOGIN] Response (processed):', responseData);
              console.error('[ADMIN-LOGIN] Has success?', !!responseData?.success);
              console.error('[ADMIN-LOGIN] Has data?', !!responseData?.data);
              this.error.set('Invalid response from server');
              this.loading.set(false);
            }
          },
          error: (err) => {
            console.error('[ADMIN-LOGIN] ========================================');
            console.error('[ADMIN-LOGIN] ❌ SUBSCRIBE ERROR CALLBACK TRIGGERED');
            console.error('[ADMIN-LOGIN] ========================================');
            console.error('[ADMIN-LOGIN] Error object:', err);
            console.error('[ADMIN-LOGIN] Error status:', err?.status);
            console.error('[ADMIN-LOGIN] Error statusText:', err?.statusText);
            console.error('[ADMIN-LOGIN] Error message:', err?.message);
            console.error('[ADMIN-LOGIN] Error error:', err?.error);
            console.error('[ADMIN-LOGIN] Full error details:', JSON.stringify(err, null, 2));
            this.error.set(err.error?.message || err.message || 'Login failed');
            this.loading.set(false);
          },
          complete: () => {
            console.log('[ADMIN-LOGIN] ✅ SUBSCRIBE COMPLETE CALLBACK TRIGGERED');
          }
        });
    } else {
      console.log('[ADMIN-LOGIN] ❌ Form is invalid');
      console.log('[ADMIN-LOGIN] Form errors:', this.loginForm.errors);
      this.loginForm.markAllAsTouched();
    }
  }
  
  /**
   * Map backend admin role to frontend expected format
   */
  private mapAdminRole(backendRole: string): 'ADMIN' | 'SUPER_ADMIN' | 'CONTENT_ADMIN' {
    // Backend uses: SUPER_ADMIN, CONTENT_MODERATOR
    // Frontend expects: ADMIN, SUPER_ADMIN, CONTENT_ADMIN
    const roleMap: Record<string, 'ADMIN' | 'SUPER_ADMIN' | 'CONTENT_ADMIN'> = {
      'SUPER_ADMIN': 'SUPER_ADMIN',
      'CONTENT_MODERATOR': 'CONTENT_ADMIN'
    };
    return roleMap[backendRole] || 'ADMIN';
  }
}
