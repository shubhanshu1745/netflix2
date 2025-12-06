/**
 * Login Component
 * Netflix-style login page with form validation
 */
import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { Store } from '@ngrx/store';
import * as AuthActions from '@core/store/auth/auth.actions';
import { selectAuthLoading, selectAuthError } from '@core/store/auth/auth.selectors';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, RouterModule, ReactiveFormsModule, MatIconModule, MatCheckboxModule],
  template: `
    <div class="login-page">
      <header class="login-header">
        <a routerLink="/landing" class="logo">NETFLIX</a>
      </header>
      
      <div class="login-container">
        <div class="login-form-wrapper">
          <h1>Sign In</h1>
          
          <!-- Error Message -->
          @if (error$ | async; as error) {
            <div class="error-banner">{{ error }}</div>
          }
          
          <form [formGroup]="loginForm" (ngSubmit)="onSubmit()">
            <!-- Email Field -->
            <div class="form-group">
              <input 
                type="email" 
                formControlName="email"
                class="form-control"
                [class.has-value]="loginForm.get('email')?.value"
                [class.is-invalid]="loginForm.get('email')?.invalid && loginForm.get('email')?.touched">
              <label>Email or phone number</label>
              @if (loginForm.get('email')?.invalid && loginForm.get('email')?.touched) {
                <span class="form-error">Please enter a valid email address.</span>
              }
            </div>
            
            <!-- Password Field -->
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
                <span class="form-error">Your password must contain between 4 and 60 characters.</span>
              }
            </div>
            
            <!-- Submit Button -->
            <button type="submit" class="btn-netflix btn-primary btn-submit" [disabled]="loading$ | async">
              @if (loading$ | async) {
                <span class="spinner"></span>
              } @else {
                Sign In
              }
            </button>
            
            <!-- Remember Me & Help -->
            <div class="form-options">
              <mat-checkbox formControlName="rememberMe" color="primary">Remember me</mat-checkbox>
              <a href="#" class="help-link">Need help?</a>
            </div>
          </form>
          
          <!-- Sign Up Link -->
          <div class="signup-now">
            New to Netflix? <a routerLink="/auth/register">Sign up now</a>.
          </div>
          
          <!-- Captcha Notice -->
          <p class="captcha-notice">
            This page is protected by Google reCAPTCHA to ensure you're not a bot.
            <a href="#">Learn more.</a>
          </p>
        </div>
      </div>
      
      <!-- Footer -->
      <footer class="login-footer">
        <p>Questions? Call 1-844-505-2993</p>
        <div class="footer-links">
          <a href="#">FAQ</a>
          <a href="#">Help Center</a>
          <a href="#">Terms of Use</a>
          <a href="#">Privacy</a>
          <a href="#">Cookie Preferences</a>
          <a href="#">Corporate Information</a>
        </div>
      </footer>
    </div>
  `,
  styles: [`
    .login-page {
      min-height: 100vh;
      background: 
        linear-gradient(rgba(0,0,0,0.6), rgba(0,0,0,0.6)),
        url('https://assets.nflxext.com/ffe/siteui/vlv3/fc164b4b-f085-44ee-bb7f-ec7df8539eff/d23a1608-7d90-4da1-93d6-bae2fe60a69b/US-en-20230814-popsignuptwoweeks-perspective_alpha_website_large.jpg') center/cover no-repeat fixed;
    }
    
    .login-header {
      padding: 24px 4%;
      animation: fadeInDown 0.5s ease-out;
      
      .logo {
        font-family: 'Bebas Neue', Impact, sans-serif;
        font-size: clamp(2rem, 4vw, 2.8rem);
        color: var(--netflix-red);
        letter-spacing: 3px;
        text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.5);
      }
    }
    
    @keyframes fadeInDown {
      from { opacity: 0; transform: translateY(-20px); }
      to { opacity: 1; transform: translateY(0); }
    }
    
    .login-container {
      display: flex;
      justify-content: center;
      padding: 0 20px 60px;
    }
    
    .login-form-wrapper {
      background: rgba(0, 0, 0, 0.8);
      backdrop-filter: blur(8px);
      border-radius: 8px;
      padding: 65px 72px 45px;
      width: 100%;
      max-width: 460px;
      animation: fadeInUp 0.6s ease-out;
      box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
      
      @media (max-width: 740px) {
        padding: 50px 24px 40px;
        background: rgba(0, 0, 0, 0.85);
      }
      
      h1 {
        font-size: 2.1rem;
        font-weight: 700;
        margin-bottom: 32px;
        letter-spacing: -0.3px;
      }
    }
    
    @keyframes fadeInUp {
      from { opacity: 0; transform: translateY(30px); }
      to { opacity: 1; transform: translateY(0); }
    }
    
    .error-banner {
      background: linear-gradient(135deg, #e87c03 0%, #d35400 100%);
      color: white;
      padding: 12px 22px;
      border-radius: 6px;
      margin-bottom: 20px;
      font-size: 0.9rem;
      animation: shake 0.5s ease-out;
    }
    
    @keyframes shake {
      0%, 100% { transform: translateX(0); }
      20%, 60% { transform: translateX(-5px); }
      40%, 80% { transform: translateX(5px); }
    }
    
    .form-group {
      position: relative;
      margin-bottom: 18px;
      
      .form-control {
        width: 100%;
        padding: 18px 22px 4px;
        height: 56px;
        font-size: 1rem;
        background: #333;
        border: none;
        border-radius: 6px;
        color: white;
        border-bottom: 2px solid transparent;
        transition: all 200ms ease;
        
        &:focus {
          outline: none;
          background: #454545;
          box-shadow: 0 0 0 2px rgba(229, 9, 20, 0.3);
        }
        
        &.is-invalid {
          border-bottom-color: #e87c03;
        }
        
        &:focus + label,
        &.has-value + label {
          top: 8px;
          font-size: 0.72rem;
          color: #b3b3b3;
        }
      }
      
      label {
        position: absolute;
        top: 50%;
        left: 22px;
        transform: translateY(-50%);
        color: #8c8c8c;
        font-size: 1rem;
        transition: all 200ms ease;
        pointer-events: none;
      }
      
      .toggle-password {
        position: absolute;
        right: 14px;
        top: 50%;
        transform: translateY(-50%);
        background: none;
        border: none;
        color: #8c8c8c;
        font-size: 0.85rem;
        font-weight: 600;
        cursor: pointer;
        transition: color 200ms ease;
        
        &:hover {
          color: #b3b3b3;
        }
      }
      
      .form-error {
        display: block;
        color: #e87c03;
        font-size: 0.82rem;
        margin-top: 8px;
        animation: fadeIn 0.3s ease-out;
      }
    }
    
    @keyframes fadeIn {
      from { opacity: 0; }
      to { opacity: 1; }
    }
    
    .btn-submit {
      width: 100%;
      padding: 18px;
      font-size: 1.05rem;
      font-weight: 600;
      margin-top: 28px;
      margin-bottom: 14px;
      border-radius: 6px;
      transition: all 250ms ease;
      
      &:hover:not(:disabled) {
        transform: translateY(-2px);
        box-shadow: 0 8px 25px rgba(229, 9, 20, 0.4);
      }
      
      .spinner {
        width: 22px;
        height: 22px;
        border: 2px solid transparent;
        border-top-color: white;
        border-radius: 50%;
        animation: spin 0.8s linear infinite;
      }
    }
    
    @keyframes spin {
      to { transform: rotate(360deg); }
    }
    
    .form-options {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-size: 0.85rem;
      color: #b3b3b3;
      
      .help-link {
        color: #b3b3b3;
        transition: color 200ms ease;
        &:hover { 
          color: white;
          text-decoration: underline; 
        }
      }
    }
    
    .signup-now {
      margin-top: 20px;
      color: #737373;
      font-size: 1rem;
      
      a {
        color: white;
        font-weight: 500;
        transition: color 200ms ease;
        &:hover { 
          color: var(--netflix-red);
          text-decoration: underline; 
        }
      }
    }
    
    .captcha-notice {
      margin-top: 20px;
      font-size: 0.82rem;
      color: #8c8c8c;
      line-height: 1.5;
      
      a { 
        color: #0071eb;
        transition: color 200ms ease;
        &:hover { color: #3498db; }
      }
    }
    
    .login-footer {
      padding: 35px 4%;
      background: linear-gradient(180deg, rgba(0, 0, 0, 0.75) 0%, rgba(0, 0, 0, 0.9) 100%);
      
      p { 
        color: #737373; 
        margin-bottom: 24px;
      }
      
      .footer-links {
        display: flex;
        flex-wrap: wrap;
        gap: 18px;
        
        a {
          color: #737373;
          font-size: 0.85rem;
          transition: color 200ms ease;
          &:hover { 
            color: #b3b3b3;
            text-decoration: underline; 
          }
        }
      }
    }
  `]
})
export class LoginComponent {
  private fb = inject(FormBuilder);
  private store = inject(Store);
  
  showPassword = signal(false);
  loading$ = this.store.select(selectAuthLoading);
  error$ = this.store.select(selectAuthError);
  
  loginForm: FormGroup = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(4), Validators.maxLength(60)]],
    rememberMe: [false]
  });
  
  onSubmit(): void {
    if (this.loginForm.valid) {
      const { email, password, rememberMe } = this.loginForm.value;
      this.store.dispatch(AuthActions.login({ request: { email, password, rememberMe } }));
    } else {
      this.loginForm.markAllAsTouched();
    }
  }
}
