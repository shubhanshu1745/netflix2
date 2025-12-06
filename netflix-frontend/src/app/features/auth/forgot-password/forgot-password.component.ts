/**
 * Forgot Password Component
 * Password reset request page
 */
import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-forgot-password',
  standalone: true,
  imports: [CommonModule, RouterModule, ReactiveFormsModule, MatIconModule],
  template: `
    <div class="forgot-page">
      <header class="forgot-header">
        <a routerLink="/landing" class="logo">NETFLIX</a>
      </header>
      
      <div class="forgot-container">
        <div class="forgot-form-wrapper">
          @if (!emailSent()) {
            <h1>Forgot Email/Password</h1>
            <p class="subtitle">
              We will send you an email with instructions on how to reset your password.
            </p>
            
            <form [formGroup]="forgotForm" (ngSubmit)="onSubmit()">
              <div class="form-group">
                <input 
                  type="email" 
                  formControlName="email"
                  class="form-control"
                  placeholder="name@example.com">
                @if (forgotForm.get('email')?.invalid && forgotForm.get('email')?.touched) {
                  <span class="form-error">Please enter a valid email address.</span>
                }
              </div>
              
              <button type="submit" class="btn-netflix btn-primary btn-submit" [disabled]="loading()">
                @if (loading()) {
                  <span class="spinner"></span>
                } @else {
                  Email Me
                }
              </button>
            </form>
          } @else {
            <mat-icon class="success-icon">check_circle</mat-icon>
            <h1>Email Sent</h1>
            <p class="subtitle">
              An email with password reset instructions has been sent to {{ forgotForm.get('email')?.value }}.
            </p>
          }
          
          <a routerLink="/auth/login" class="back-link">
            <mat-icon>arrow_back</mat-icon> Back to Sign In
          </a>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .forgot-page {
      min-height: 100vh;
      background: var(--bg-primary);
    }
    
    .forgot-header {
      padding: 20px 4%;
      border-bottom: 1px solid var(--border-color);
      
      .logo {
        font-family: 'Bebas Neue', sans-serif;
        font-size: 2.5rem;
        color: var(--netflix-red);
        letter-spacing: 3px;
      }
    }
    
    .forgot-container {
      display: flex;
      justify-content: center;
      padding: 60px 20px;
    }
    
    .forgot-form-wrapper {
      width: 100%;
      max-width: 440px;
      text-align: center;
      
      h1 {
        font-size: 2rem;
        margin-bottom: 16px;
      }
      
      .subtitle {
        color: var(--text-secondary);
        margin-bottom: 24px;
      }
      
      .success-icon {
        font-size: 64px;
        width: 64px;
        height: 64px;
        color: var(--success);
        margin-bottom: 16px;
      }
    }
    
    .form-group {
      margin-bottom: 16px;
      text-align: left;
      
      .form-control {
        width: 100%;
        padding: 16px;
        font-size: 1rem;
        background: var(--bg-tertiary);
        border: 1px solid var(--border-color);
        border-radius: 4px;
        color: var(--text-primary);
        
        &:focus {
          outline: none;
          border-color: var(--text-primary);
        }
      }
      
      .form-error {
        display: block;
        color: var(--error);
        font-size: 0.8125rem;
        margin-top: 6px;
      }
    }
    
    .btn-submit {
      width: 100%;
      padding: 16px;
      font-size: 1rem;
      
      .spinner {
        width: 20px;
        height: 20px;
        border: 2px solid transparent;
        border-top-color: white;
        border-radius: 50%;
        animation: spin 0.8s linear infinite;
      }
    }
    
    @keyframes spin {
      to { transform: rotate(360deg); }
    }
    
    .back-link {
      display: inline-flex;
      align-items: center;
      gap: 8px;
      margin-top: 24px;
      color: var(--text-secondary);
      
      &:hover { color: var(--text-primary); }
    }
  `]
})
export class ForgotPasswordComponent {
  private fb = inject(FormBuilder);
  
  loading = signal(false);
  emailSent = signal(false);
  
  forgotForm: FormGroup = this.fb.group({
    email: ['', [Validators.required, Validators.email]]
  });
  
  onSubmit(): void {
    if (this.forgotForm.valid) {
      this.loading.set(true);
      // Simulate API call
      setTimeout(() => {
        this.loading.set(false);
        this.emailSent.set(true);
      }, 1500);
    } else {
      this.forgotForm.markAllAsTouched();
    }
  }
}
