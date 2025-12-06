/**
 * Register Component
 * Netflix-style registration page
 */
import { Component, inject, signal, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, ActivatedRoute } from '@angular/router';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { Store } from '@ngrx/store';
import * as AuthActions from '@core/store/auth/auth.actions';
import { selectAuthLoading, selectAuthError } from '@core/store/auth/auth.selectors';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, RouterModule, ReactiveFormsModule, MatIconModule, MatCheckboxModule],
  template: `
    <div class="register-page">
      <header class="register-header">
        <a routerLink="/landing" class="logo">NETFLIX</a>
        <a routerLink="/auth/login" class="signin-link">Sign In</a>
      </header>
      
      <div class="register-container">
        <div class="register-form-wrapper">
          <!-- Step Indicator -->
          <p class="step-indicator">STEP <strong>1</strong> OF <strong>3</strong></p>
          <h1>Create a password to start your membership</h1>
          <p class="subtitle">Just a few more steps and you're done! We hate paperwork, too.</p>
          
          <!-- Error Message -->
          @if (error$ | async; as error) {
            <div class="error-banner">{{ error }}</div>
          }
          
          <form [formGroup]="registerForm" (ngSubmit)="onSubmit()">
            <!-- Email Field -->
            <div class="form-group">
              <input 
                type="email" 
                formControlName="email"
                class="form-control"
                [class.has-value]="registerForm.get('email')?.value"
                [class.is-invalid]="registerForm.get('email')?.invalid && registerForm.get('email')?.touched">
              <label>Email</label>
              @if (registerForm.get('email')?.invalid && registerForm.get('email')?.touched) {
                <span class="form-error">Please enter a valid email address.</span>
              }
            </div>
            
            <!-- Password Field -->
            <div class="form-group">
              <input 
                [type]="showPassword() ? 'text' : 'password'"
                formControlName="password"
                class="form-control"
                [class.has-value]="registerForm.get('password')?.value"
                [class.is-invalid]="registerForm.get('password')?.invalid && registerForm.get('password')?.touched">
              <label>Add a password</label>
              <button type="button" class="toggle-password" (click)="showPassword.set(!showPassword())">
                {{ showPassword() ? 'HIDE' : 'SHOW' }}
              </button>
              @if (registerForm.get('password')?.invalid && registerForm.get('password')?.touched) {
                <span class="form-error">Password must be between 6 and 60 characters.</span>
              }
            </div>
            
            <!-- Terms Checkbox -->
            <div class="checkbox-group">
              <mat-checkbox formControlName="acceptTerms" color="primary">
                <span class="checkbox-label">
                  I agree to the <a href="#">Terms of Use</a> and <a href="#">Privacy Policy</a>.
                </span>
              </mat-checkbox>
            </div>
            
            <!-- Marketing Checkbox -->
            <div class="checkbox-group">
              <mat-checkbox formControlName="emailOffers" color="primary">
                <span class="checkbox-label">
                  Please do not email me Netflix special offers.
                </span>
              </mat-checkbox>
            </div>
            
            <!-- Submit Button -->
            <button type="submit" class="btn-netflix btn-primary btn-submit" [disabled]="loading$ | async">
              @if (loading$ | async) {
                <span class="spinner"></span>
              } @else {
                Next
              }
            </button>
          </form>
        </div>
      </div>
      
      <!-- Footer -->
      <footer class="register-footer">
        <p>Questions? Call 1-844-505-2993</p>
        <div class="footer-links">
          <a href="#">FAQ</a>
          <a href="#">Help Center</a>
          <a href="#">Terms of Use</a>
          <a href="#">Privacy</a>
        </div>
      </footer>
    </div>
  `,
  styles: [`
    .register-page {
      min-height: 100vh;
      background: var(--text-primary);
      color: var(--bg-primary);
      display: flex;
      flex-direction: column;
    }
    
    .register-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 20px 4%;
      border-bottom: 1px solid #e6e6e6;
      
      .logo {
        font-family: 'Bebas Neue', sans-serif;
        font-size: 2.5rem;
        color: var(--netflix-red);
        letter-spacing: 3px;
      }
      
      .signin-link {
        color: var(--bg-primary);
        font-weight: 600;
        font-size: 1.2rem;
        
        &:hover { text-decoration: underline; }
      }
    }
    
    .register-container {
      flex: 1;
      display: flex;
      justify-content: center;
      padding: 40px 20px;
    }
    
    .register-form-wrapper {
      width: 100%;
      max-width: 440px;
      
      .step-indicator {
        font-size: 0.8125rem;
        margin-bottom: 8px;
      }
      
      h1 {
        font-size: 2rem;
        font-weight: 500;
        margin-bottom: 16px;
        color: var(--bg-primary);
      }
      
      .subtitle {
        font-size: 1.125rem;
        color: var(--bg-primary);
        margin-bottom: 24px;
      }
    }
    
    .error-banner {
      background: #ffa00a;
      color: white;
      padding: 10px 20px;
      border-radius: 4px;
      margin-bottom: 16px;
    }
    
    .form-group {
      position: relative;
      margin-bottom: 16px;
      
      .form-control {
        width: 100%;
        padding: 16px 20px 0;
        height: 60px;
        font-size: 1rem;
        background: white;
        border: 1px solid #8c8c8c;
        border-radius: 4px;
        color: var(--bg-primary);
        
        &:focus {
          outline: none;
          border-color: var(--bg-primary);
        }
        
        &.is-invalid {
          border-color: #b92d2b;
        }
        
        &:focus + label,
        &.has-value + label {
          top: 8px;
          font-size: 0.7rem;
        }
      }
      
      label {
        position: absolute;
        top: 50%;
        left: 20px;
        transform: translateY(-50%);
        color: #8c8c8c;
        font-size: 1rem;
        transition: all 0.15s ease;
        pointer-events: none;
      }
      
      .toggle-password {
        position: absolute;
        right: 12px;
        top: 50%;
        transform: translateY(-50%);
        background: none;
        border: none;
        color: #0071eb;
        font-size: 0.875rem;
        font-weight: 600;
        cursor: pointer;
      }
      
      .form-error {
        display: block;
        color: #b92d2b;
        font-size: 0.8125rem;
        margin-top: 6px;
      }
    }
    
    .checkbox-group {
      margin-bottom: 16px;
      
      .checkbox-label {
        font-size: 1rem;
        color: var(--bg-primary);
        
        a {
          color: #0071eb;
          &:hover { text-decoration: underline; }
        }
      }
    }
    
    .btn-submit {
      width: 100%;
      padding: 20px;
      font-size: 1.5rem;
      margin-top: 24px;
      
      .spinner {
        width: 24px;
        height: 24px;
        border: 3px solid transparent;
        border-top-color: white;
        border-radius: 50%;
        animation: spin 0.8s linear infinite;
      }
    }
    
    @keyframes spin {
      to { transform: rotate(360deg); }
    }
    
    .register-footer {
      padding: 30px 4%;
      background: #f3f3f3;
      
      p { color: #737373; margin-bottom: 20px; }
      
      .footer-links {
        display: flex;
        flex-wrap: wrap;
        gap: 16px;
        
        a {
          color: #737373;
          font-size: 0.8125rem;
          &:hover { text-decoration: underline; }
        }
      }
    }
  `]
})
export class RegisterComponent implements OnInit {
  private fb = inject(FormBuilder);
  private store = inject(Store);
  private route = inject(ActivatedRoute);
  
  showPassword = signal(false);
  loading$ = this.store.select(selectAuthLoading);
  error$ = this.store.select(selectAuthError);
  
  registerForm: FormGroup = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(60)]],
    acceptTerms: [false, Validators.requiredTrue],
    emailOffers: [false]
  });
  
  ngOnInit(): void {
    // Pre-fill email from query params
    const email = this.route.snapshot.queryParams['email'];
    if (email) {
      this.registerForm.patchValue({ email });
    }
  }
  
  onSubmit(): void {
    if (this.registerForm.valid) {
      const { email, password } = this.registerForm.value;
      this.store.dispatch(AuthActions.register({ request: { email, password } }));
    } else {
      this.registerForm.markAllAsTouched();
    }
  }
}
