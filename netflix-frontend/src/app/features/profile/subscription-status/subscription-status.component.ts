/**
 * Subscription Status Component
 * Displays current subscription plan, renewal date, and management options
 * 
 * Requirements: 5.1, 5.2, 5.3, 5.4
 */
import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { SubscriptionService } from '@core/services/subscription.service';
import { NotificationService } from '@core/services/notification.service';
import { SubscriptionStatusResponse } from '@core/models/subscription.model';

@Component({
  selector: 'app-subscription-status',
  standalone: true,
  imports: [
    CommonModule, 
    RouterModule, 
    MatIconModule, 
    MatButtonModule,
    MatProgressSpinnerModule
  ],
  template: `
    <div class="subscription-status">
      <!-- Loading State -->
      @if (loading()) {
        <div class="loading-container">
          <mat-spinner diameter="32"></mat-spinner>
          <span>Loading subscription...</span>
        </div>
      }
      
      <!-- Error State -->
      @if (error()) {
        <div class="error-container">
          <mat-icon>error_outline</mat-icon>
          <span>{{ error() }}</span>
          <button mat-button color="primary" (click)="loadSubscriptionStatus()">
            Retry
          </button>
        </div>
      }
      
      <!-- Subscription Data -->
      @if (!loading() && !error() && subscription()) {
        <div class="subscription-info">
          <!-- Plan Name and Tier -->
          <div class="plan-header">
            <div class="plan-details">
              <span class="plan-name">{{ subscription()!.plan?.name || 'No Plan' }}</span>
              @if (subscription()!.plan) {
                <span class="plan-badge">{{ subscription()!.plan!.maxQuality }}</span>
              }
            </div>
            <span class="status-badge" [class]="subscription()!.status.toLowerCase()">
              {{ subscription()!.status }}
            </span>
          </div>
          
          <!-- Plan Features -->
          @if (subscription()!.plan) {
            <div class="plan-features">
              <span class="feature">
                <mat-icon>devices</mat-icon>
                {{ subscription()!.plan!.maxStreams }} {{ getScreensLabel(subscription()!.plan!.maxStreams) }}
              </span>
              <span class="feature">
                <mat-icon>attach_money</mat-icon>
                {{ formatPrice(subscription()!.plan!.price) }}/month
              </span>
            </div>
          }
          
          <!-- Renewal Date for Active Subscriptions -->
          @if (subscription()!.status === 'ACTIVE' && subscription()!.renewalDate) {
            <div class="renewal-info">
              <mat-icon>event</mat-icon>
              <span>Renews on {{ formatDate(subscription()!.renewalDate!) }}</span>
              @if (subscription()!.autoRenew) {
                <span class="auto-renew-badge">Auto-renew ON</span>
              }
            </div>
          }
          
          <!-- Actions -->
          <div class="subscription-actions">
            <a routerLink="/subscription" class="action-link">
              Change plan
            </a>
            @if (subscription()!.status === 'ACTIVE') {
              <button 
                mat-button 
                color="warn" 
                (click)="cancelSubscription()"
                [disabled]="cancelling()">
                @if (cancelling()) {
                  <mat-spinner diameter="16"></mat-spinner>
                } @else {
                  Cancel Subscription
                }
              </button>
            }
          </div>
        </div>
      }
      
      <!-- No Subscription State -->
      @if (!loading() && !error() && !subscription()) {
        <div class="no-subscription">
          <mat-icon>subscriptions</mat-icon>
          <p>You don't have an active subscription</p>
          <a routerLink="/subscription" mat-raised-button color="primary">
            View Plans
          </a>
        </div>
      }
    </div>
  `,
  styles: [`
    .subscription-status {
      padding: 16px 0;
    }
    
    .loading-container {
      display: flex;
      align-items: center;
      gap: 12px;
      color: var(--text-muted);
    }
    
    .error-container {
      display: flex;
      align-items: center;
      gap: 12px;
      color: var(--netflix-red);
      
      mat-icon {
        color: var(--netflix-red);
      }
    }
    
    .subscription-info {
      display: flex;
      flex-direction: column;
      gap: 16px;
    }
    
    .plan-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      flex-wrap: wrap;
      gap: 12px;
    }
    
    .plan-details {
      display: flex;
      align-items: center;
      gap: 10px;
    }
    
    .plan-name {
      font-size: 1.25rem;
      font-weight: 600;
    }
    
    .plan-badge {
      background: var(--netflix-red);
      padding: 2px 8px;
      border-radius: 4px;
      font-size: 0.75rem;
      font-weight: 500;
    }
    
    .status-badge {
      padding: 4px 12px;
      border-radius: 4px;
      font-size: 0.75rem;
      font-weight: 600;
      text-transform: uppercase;
      
      &.active {
        background: rgba(46, 204, 113, 0.2);
        color: #2ecc71;
      }
      
      &.cancelled {
        background: rgba(231, 76, 60, 0.2);
        color: #e74c3c;
      }
      
      &.expired {
        background: rgba(149, 165, 166, 0.2);
        color: #95a5a6;
      }
      
      &.pending {
        background: rgba(241, 196, 15, 0.2);
        color: #f1c40f;
      }
      
      &.past_due {
        background: rgba(230, 126, 34, 0.2);
        color: #e67e22;
      }
    }
    
    .plan-features {
      display: flex;
      gap: 24px;
      flex-wrap: wrap;
    }
    
    .feature {
      display: flex;
      align-items: center;
      gap: 6px;
      color: var(--text-muted);
      font-size: 0.9rem;
      
      mat-icon {
        font-size: 18px;
        width: 18px;
        height: 18px;
      }
    }
    
    .renewal-info {
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 12px;
      background: var(--bg-tertiary);
      border-radius: 4px;
      
      mat-icon {
        color: var(--text-muted);
        font-size: 20px;
        width: 20px;
        height: 20px;
      }
    }
    
    .auto-renew-badge {
      margin-left: auto;
      background: rgba(46, 204, 113, 0.2);
      color: #2ecc71;
      padding: 2px 8px;
      border-radius: 4px;
      font-size: 0.75rem;
    }
    
    .subscription-actions {
      display: flex;
      align-items: center;
      gap: 16px;
      padding-top: 8px;
      border-top: 1px solid var(--border-color);
    }
    
    .action-link {
      color: var(--netflix-red);
      font-weight: 500;
      
      &:hover {
        text-decoration: underline;
      }
    }
    
    .no-subscription {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 16px;
      padding: 32px;
      text-align: center;
      background: var(--bg-tertiary);
      border-radius: 8px;
      
      mat-icon {
        font-size: 48px;
        width: 48px;
        height: 48px;
        color: var(--text-muted);
      }
      
      p {
        color: var(--text-muted);
        margin: 0;
      }
    }
  `]
})
export class SubscriptionStatusComponent implements OnInit {
  private subscriptionService = inject(SubscriptionService);
  private notificationService = inject(NotificationService);
  
  // Signals for reactive state management
  subscription = signal<SubscriptionStatusResponse | null>(null);
  loading = signal(true);
  error = signal<string | null>(null);
  cancelling = signal(false);
  
  ngOnInit(): void {
    this.loadSubscriptionStatus();
  }
  
  /**
   * Load subscription status from the API
   * Requirements: 5.1
   */
  loadSubscriptionStatus(): void {
    this.loading.set(true);
    this.error.set(null);
    
    this.subscriptionService.getSubscriptionStatus().subscribe({
      next: (status) => {
        this.subscription.set(status);
        this.loading.set(false);
      },
      error: (err) => {
        // If 404, user has no subscription - this is not an error
        if (err.status === 404) {
          this.subscription.set(null);
        } else {
          this.error.set('Failed to load subscription status');
        }
        this.loading.set(false);
      }
    });
  }
  
  /**
   * Cancel the current subscription
   * Requirements: 5.4
   */
  cancelSubscription(): void {
    if (!confirm('Are you sure you want to cancel your subscription? You will lose access at the end of your billing period.')) {
      return;
    }
    
    this.cancelling.set(true);
    
    this.subscriptionService.cancelSubscription().subscribe({
      next: () => {
        this.notificationService.success('Subscription cancelled successfully');
        this.loadSubscriptionStatus(); // Reload to show updated status
        this.cancelling.set(false);
      },
      error: (err) => {
        this.notificationService.error(err.message || 'Failed to cancel subscription');
        this.cancelling.set(false);
      }
    });
  }
  
  /**
   * Format date for display
   */
  formatDate(dateString: string): string {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'long',
      day: 'numeric'
    });
  }
  
  /**
   * Get screens label (singular/plural)
   */
  getScreensLabel(count: number): string {
    return count === 1 ? 'screen' : 'screens';
  }
  
  /**
   * Format price for display
   */
  formatPrice(price: number): string {
    return `$${price}`;
  }
}
