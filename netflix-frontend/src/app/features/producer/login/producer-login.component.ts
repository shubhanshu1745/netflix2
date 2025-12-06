/**
 * Producer Login Component
 * Login page for producer portal with separate API endpoint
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
  selector: 'app-producer-login',
  standalone: true,
  imports: [CommonModule, RouterModule, ReactiveFormsModule, MatIconModule],
  template: `
    <div class="login-page">
      <header class="login-header">
        <span class="logo">NETFLIX <span class="portal-badge">PRODUCER</span></span>
      </header>
      
      <div class="login-container">
        <div class="login-form-wrapper">
          <h1>Producer Sign In</h1>
          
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
              <label>Producer Email</label>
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
      background: linear-gradient(135deg, #1a1a2e 0%, #0d7377 50%, #14a085 100%);
    }
    
    .login-header {
      padding: 24px 4%;
      .logo {
        font-family: 'Bebas Neue', Impact, sans-serif;
        font-size: 2rem;
        color: var(--netflix-red);
        letter-spacing: 3px;
        .portal-badge {
          background: #14a085;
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
export class ProducerLoginComponent {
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
    if (this.loginForm.valid) {
      this.loading.set(true);
      this.error.set(null);
      
      const { email, password } = this.loginForm.value;
      
      this.http.post<any>(`${environment.apiUrl}/producer/auth/login`, { email, password })
        .subscribe({
          next: (response) => {
            // Producer API returns: { token, refreshToken, producer, expiresIn }
            // Response may or may not be wrapped in ApiResponse
            const data = response.data || response;
            const token = data.token || data.accessToken;
            
            if (token) {
              const producerInfo = data.producer;
              
              // Map producer info to AuthUser format for guards
              const mappedUser = {
                id: producerInfo.id,
                email: producerInfo.email,
                name: producerInfo.name || producerInfo.companyName,
                role: 'PRODUCER' as const,
                producerStatus: producerInfo.status,
                companyName: producerInfo.companyName
              };
              
              // Use consistent storage keys from environment
              this.storage.setItem(environment.jwt.tokenKey, token);
              this.storage.setItem(environment.jwt.refreshTokenKey, data.refreshToken);
              this.storage.setItem('netflix_user', mappedUser);
              
              // Update auth service state so guards work properly
              this.authService.setAuthState(mappedUser);
              
              // Navigate to producer dashboard
              this.router.navigate(['/producer/dashboard']);
            }
            this.loading.set(false);
          },
          error: (err) => {
            this.error.set(err.error?.message || 'Login failed');
            this.loading.set(false);
          }
        });
    } else {
      this.loginForm.markAllAsTouched();
    }
  }
}
