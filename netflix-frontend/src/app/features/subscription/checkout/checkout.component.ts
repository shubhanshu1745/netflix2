/**
 * Checkout Component
 * Payment/checkout page for subscription
 * 
 * Requirements: 1.3, 1.4, 1.5, 2.1, 2.2, 2.3, 2.4, 2.5
 */
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, ActivatedRoute, Router } from '@angular/router';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { NavbarComponent } from '@shared/components/navbar/navbar.component';
import { NotificationService } from '@core/services/notification.service';
import { SubscriptionService } from '@core/services/subscription.service';
import { CardDetails } from '@core/models/subscription.model';
import { 
  cardNumberValidator, 
  expiryDateValidator, 
  cvvValidator, 
  cardholderNameValidator 
} from '@shared/validators/payment.validators';

@Component({
  selector: 'app-checkout',
  standalone: true,
  imports: [
    CommonModule, 
    RouterModule, 
    ReactiveFormsModule, 
    MatIconModule, 
    MatProgressSpinnerModule,
    NavbarComponent
  ],
  template: `
    <div class="checkout-page">
      <app-navbar></app-navbar>
      
      <div class="checkout-content">
        <div class="checkout-card">
          <h1>Set up your payment</h1>
          <p class="subtitle">Your membership starts as soon as you set up payment.</p>
          
          <!-- Plan Summary -->
          <div class="plan-summary">
            <span>{{ planName }}</span>
            <span class="price">\${{ planPrice }}/mo</span>
          </div>
          
          <!-- Error Banner -->
          @if (errorMessage()) {
            <div class="error-banner">
              <mat-icon>error_outline</mat-icon>
              <span>{{ errorMessage() }}</span>
              <button type="button" class="close-btn" (click)="clearError()">
                <mat-icon>close</mat-icon>
              </button>
            </div>
          }
          
          <!-- Payment Form -->
          <form [formGroup]="paymentForm" (ngSubmit)="onSubmit()">
            <div class="form-group">
              <label>Card Number</label>
              <input 
                type="text" 
                formControlName="cardNumber" 
                placeholder="1234 5678 9012 3456" 
                maxlength="19"
                [class.invalid]="isFieldInvalid('cardNumber')"
                [attr.disabled]="processing() ? '' : null">
              @if (isFieldInvalid('cardNumber')) {
                <span class="error-message">{{ getFieldError('cardNumber') }}</span>
              }
            </div>
            
            <div class="form-row">
              <div class="form-group">
                <label>Expiry Date</label>
                <input 
                  type="text" 
                  formControlName="expiry" 
                  placeholder="MM/YY" 
                  maxlength="5"
                  [class.invalid]="isFieldInvalid('expiry')"
                  [attr.disabled]="processing() ? '' : null">
                @if (isFieldInvalid('expiry')) {
                  <span class="error-message">{{ getFieldError('expiry') }}</span>
                }
              </div>
              <div class="form-group">
                <label>CVV</label>
                <input 
                  type="text" 
                  formControlName="cvv" 
                  placeholder="123" 
                  maxlength="4"
                  [class.invalid]="isFieldInvalid('cvv')"
                  [attr.disabled]="processing() ? '' : null">
                @if (isFieldInvalid('cvv')) {
                  <span class="error-message">{{ getFieldError('cvv') }}</span>
                }
              </div>
            </div>
            
            <div class="form-group">
              <label>Name on Card</label>
              <input 
                type="text" 
                formControlName="name" 
                placeholder="John Doe"
                [class.invalid]="isFieldInvalid('name')"
                [attr.disabled]="processing() ? '' : null">
              @if (isFieldInvalid('name')) {
                <span class="error-message">{{ getFieldError('name') }}</span>
              }
            </div>
            
            <!-- Terms -->
            <p class="terms">
              By clicking "Start Membership", you agree to our Terms of Use and Privacy Statement.
              Your membership will automatically continue until you cancel.
            </p>
            
            <button 
              type="submit" 
              class="btn-netflix btn-primary btn-submit" 
              [disabled]="processing() || paymentForm.invalid">
              @if (processing()) {
                <mat-spinner diameter="20" color="primary"></mat-spinner>
                <span class="processing-text">Processing payment...</span>
              } @else {
                Start Membership
              }
            </button>
          </form>
          
          <!-- Security Note -->
          <div class="security-note">
            <mat-icon>lock</mat-icon>
            <span>Secure payment. Your information is protected.</span>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .checkout-page { background: var(--bg-primary); min-height: 100vh; }
    .checkout-content { padding: calc(var(--navbar-height) + 40px) 4% 50px; display: flex; justify-content: center; }
    
    .checkout-card {
      background: var(--bg-secondary);
      border-radius: 8px;
      padding: 40px;
      width: 100%;
      max-width: 500px;
    }
    
    h1 { font-size: 1.75rem; margin-bottom: 8px; }
    .subtitle { color: var(--text-secondary); margin-bottom: 24px; }
    
    .plan-summary {
      display: flex;
      justify-content: space-between;
      padding: 16px;
      background: var(--bg-tertiary);
      border-radius: 4px;
      margin-bottom: 24px;
      
      .price { font-weight: 600; }
    }
    
    .error-banner {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px 16px;
      background: rgba(229, 9, 20, 0.15);
      border: 1px solid var(--netflix-red);
      border-radius: 4px;
      margin-bottom: 24px;
      color: var(--netflix-red);
      
      mat-icon { flex-shrink: 0; }
      span { flex: 1; }
      
      .close-btn {
        background: none;
        border: none;
        color: var(--netflix-red);
        cursor: pointer;
        padding: 0;
        display: flex;
        
        mat-icon { font-size: 18px; width: 18px; height: 18px; }
      }
    }
    
    .form-group {
      margin-bottom: 16px;
      
      label {
        display: block;
        margin-bottom: 8px;
        font-size: 0.875rem;
        color: var(--text-secondary);
      }
      
      input {
        width: 100%;
        padding: 14px;
        background: var(--bg-tertiary);
        border: 1px solid var(--border-color);
        border-radius: 4px;
        color: var(--text-primary);
        font-size: 1rem;
        
        &:focus {
          outline: none;
          border-color: var(--text-primary);
        }
        
        &.invalid {
          border-color: var(--netflix-red);
        }
        
        &:disabled {
          opacity: 0.6;
          cursor: not-allowed;
        }
      }
      
      .error-message {
        display: block;
        margin-top: 6px;
        font-size: 0.8125rem;
        color: var(--netflix-red);
      }
    }
    
    .form-row {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 16px;
    }
    
    .terms {
      font-size: 0.8125rem;
      color: var(--text-muted);
      margin-bottom: 24px;
      line-height: 1.5;
    }
    
    .btn-submit {
      width: 100%;
      padding: 16px;
      font-size: 1.125rem;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 12px;
      
      &:disabled {
        opacity: 0.7;
        cursor: not-allowed;
      }
      
      .processing-text {
        font-size: 1rem;
      }
      
      ::ng-deep .mat-mdc-progress-spinner {
        --mdc-circular-progress-active-indicator-color: white;
      }
    }
    
    .security-note {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      margin-top: 24px;
      color: var(--text-muted);
      font-size: 0.875rem;
      
      mat-icon { font-size: 18px; width: 18px; height: 18px; }
    }
  `]
})
export class CheckoutComponent implements OnInit {
  private fb = inject(FormBuilder);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private notification = inject(NotificationService);
  private subscriptionService = inject(SubscriptionService);
  
  processing = signal(false);
  errorMessage = signal<string | null>(null);
  
  planId = '';
  planName = 'Standard';
  planPrice = 15.49;
  
  // Idempotency key generated on component init - Requirements: 6.1
  private idempotencyKey = '';
  
  // Payment form with custom validators - Requirements: 2.1, 2.2, 2.3, 2.4
  paymentForm: FormGroup = this.fb.group({
    cardNumber: ['', [Validators.required, cardNumberValidator()]],
    expiry: ['', [Validators.required, expiryDateValidator()]],
    cvv: ['', [Validators.required, cvvValidator()]],
    name: ['', [Validators.required, cardholderNameValidator()]]
  });
  
  ngOnInit(): void {
    // Generate idempotency key on component init - Requirements: 6.1
    this.idempotencyKey = this.subscriptionService.generateIdempotencyKey();
    
    // Get plan from query params
    const plan = this.route.snapshot.queryParams['plan'];
    this.setPlanDetails(plan);
  }
  
  /**
   * Set plan details based on query param
   */
  private setPlanDetails(plan: string): void {
    switch (plan) {
      case 'basic':
        this.planId = 'basic';
        this.planName = 'Basic';
        this.planPrice = 6.99;
        break;
      case 'premium':
        this.planId = 'premium';
        this.planName = 'Premium';
        this.planPrice = 22.99;
        break;
      default:
        this.planId = 'standard';
        this.planName = 'Standard';
        this.planPrice = 15.49;
    }
  }
  
  /**
   * Handle form submission
   * Requirements: 1.3, 1.4, 1.5
   */
  onSubmit(): void {
    if (this.paymentForm.valid && !this.processing()) {
      this.processing.set(true);
      this.clearError();
      
      const cardDetails = this.buildCardDetails();
      
      this.subscriptionService.createSubscription(
        this.planId,
        cardDetails,
        this.idempotencyKey
      ).subscribe({
        next: (response) => {
          this.processing.set(false);
          // Success: redirect to /browse with success notification - Requirements: 1.4
          this.notification.success('Welcome to Netflix! Your membership is now active.');
          this.router.navigate(['/browse']);
        },
        error: (error) => {
          this.processing.set(false);
          // Error: display error message, allow retry - Requirements: 1.5
          this.errorMessage.set(error.message || 'Payment failed. Please try again.');
          // Generate new idempotency key for retry
          this.idempotencyKey = this.subscriptionService.generateIdempotencyKey();
        }
      });
    } else {
      this.paymentForm.markAllAsTouched();
    }
  }
  
  /**
   * Build CardDetails from form values
   */
  private buildCardDetails(): CardDetails {
    const formValue = this.paymentForm.value;
    const expiry = formValue.expiry.split('/');
    
    return {
      cardNumber: formValue.cardNumber.replace(/[\s-]/g, ''),
      expiryMonth: expiry[0] || '',
      expiryYear: expiry[1] || '',
      cvv: formValue.cvv,
      cardholderName: formValue.name
    };
  }
  
  /**
   * Check if a field is invalid and touched
   * Requirements: 2.5
   */
  isFieldInvalid(fieldName: string): boolean {
    const field = this.paymentForm.get(fieldName);
    return field ? field.invalid && field.touched : false;
  }
  
  /**
   * Get error message for a field
   * Requirements: 2.5
   */
  getFieldError(fieldName: string): string {
    const field = this.paymentForm.get(fieldName);
    if (!field || !field.errors) return '';
    
    if (field.errors['required']) {
      return this.getRequiredMessage(fieldName);
    }
    if (field.errors['cardNumber']) {
      return field.errors['cardNumber'].message;
    }
    if (field.errors['expiryDate']) {
      return field.errors['expiryDate'].message;
    }
    if (field.errors['cvv']) {
      return field.errors['cvv'].message;
    }
    if (field.errors['cardholderName']) {
      return field.errors['cardholderName'].message;
    }
    
    return 'Invalid value';
  }
  
  /**
   * Get required field message
   */
  private getRequiredMessage(fieldName: string): string {
    const messages: Record<string, string> = {
      cardNumber: 'Card number is required',
      expiry: 'Expiry date is required',
      cvv: 'CVV is required',
      name: 'Cardholder name is required'
    };
    return messages[fieldName] || 'This field is required';
  }
  
  /**
   * Clear error message
   */
  clearError(): void {
    this.errorMessage.set(null);
  }
}
