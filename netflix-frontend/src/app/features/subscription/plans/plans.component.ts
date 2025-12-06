/**
 * Plans Component
 * Subscription plan selection page
 */
import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { NavbarComponent } from '@shared/components/navbar/navbar.component';
import { FooterComponent } from '@shared/components/footer/footer.component';

interface Plan {
  id: string;
  name: string;
  price: number;
  quality: string;
  resolution: string;
  devices: number;
  downloads: boolean;
  ads: boolean;
  popular?: boolean;
}

@Component({
  selector: 'app-plans',
  standalone: true,
  imports: [CommonModule, RouterModule, MatIconModule, NavbarComponent, FooterComponent],
  template: `
    <div class="plans-page">
      <app-navbar></app-navbar>
      
      <div class="plans-content">
        <h1>Choose the plan that's right for you</h1>
        <p class="subtitle">Watch all you want. Ad-free. Cancel anytime.</p>
        
        <!-- Plans Grid -->
        <div class="plans-grid">
          @for (plan of plans; track plan.id) {
            <div 
              class="plan-card" 
              [class.selected]="selectedPlan() === plan.id"
              [class.popular]="plan.popular"
              (click)="selectPlan(plan.id)">
              
              @if (plan.popular) {
                <div class="popular-badge">Most Popular</div>
              }
              
              <h3 class="plan-name">{{ plan.name }}</h3>
              <p class="plan-price">\${{ plan.price }}<span>/mo</span></p>
              
              <ul class="plan-features">
                <li>
                  <mat-icon>check</mat-icon>
                  {{ plan.quality }} quality
                </li>
                <li>
                  <mat-icon>check</mat-icon>
                  {{ plan.resolution }} resolution
                </li>
                <li>
                  <mat-icon>check</mat-icon>
                  Watch on {{ plan.devices }} device{{ plan.devices > 1 ? 's' : '' }}
                </li>
                <li>
                  <mat-icon>{{ plan.downloads ? 'check' : 'close' }}</mat-icon>
                  {{ plan.downloads ? 'Downloads available' : 'No downloads' }}
                </li>
                <li>
                  <mat-icon>{{ plan.ads ? 'close' : 'check' }}</mat-icon>
                  {{ plan.ads ? 'With ads' : 'Ad-free' }}
                </li>
              </ul>
            </div>
          }
        </div>
        
        <!-- Continue Button -->
        <button 
          class="btn-netflix btn-primary btn-continue" 
          [disabled]="!selectedPlan()"
          [routerLink]="['/subscription/checkout']"
          [queryParams]="{plan: selectedPlan()}">
          Continue
        </button>
        
        <!-- Terms -->
        <p class="terms">
          HD (720p), Full HD (1080p), Ultra HD (4K) and HDR availability subject to your internet service and device capabilities.
        </p>
      </div>
      
      <app-footer></app-footer>
    </div>
  `,
  styles: [`
    .plans-page { background: var(--bg-primary); min-height: 100vh; }
    .plans-content { padding: calc(var(--navbar-height) + 40px) 4% 50px; max-width: 1200px; margin: 0 auto; text-align: center; }
    
    h1 { font-size: 2rem; margin-bottom: 10px; }
    .subtitle { color: var(--text-secondary); margin-bottom: 40px; font-size: 1.125rem; }
    
    .plans-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
      gap: 20px;
      margin-bottom: 40px;
    }
    
    .plan-card {
      background: var(--bg-secondary);
      border: 2px solid var(--border-color);
      border-radius: 8px;
      padding: 24px;
      cursor: pointer;
      transition: all var(--transition-fast);
      position: relative;
      text-align: left;
      
      &:hover { border-color: var(--text-muted); }
      
      &.selected {
        border-color: var(--netflix-red);
        background: rgba(229, 9, 20, 0.1);
      }
      
      &.popular {
        border-color: var(--netflix-red);
      }
    }
    
    .popular-badge {
      position: absolute;
      top: -12px;
      left: 50%;
      transform: translateX(-50%);
      background: var(--netflix-red);
      padding: 4px 16px;
      border-radius: 4px;
      font-size: 0.75rem;
      font-weight: 600;
    }
    
    .plan-name {
      font-size: 1.5rem;
      margin-bottom: 8px;
    }
    
    .plan-price {
      font-size: 2rem;
      font-weight: 700;
      margin-bottom: 20px;
      
      span { font-size: 1rem; font-weight: 400; color: var(--text-muted); }
    }
    
    .plan-features {
      list-style: none;
      
      li {
        display: flex;
        align-items: center;
        gap: 10px;
        padding: 8px 0;
        font-size: 0.9rem;
        color: var(--text-secondary);
        
        mat-icon {
          font-size: 18px;
          width: 18px;
          height: 18px;
          color: var(--success);
        }
        
        mat-icon[fontIcon="close"] {
          color: var(--text-muted);
        }
      }
    }
    
    .btn-continue {
      padding: 16px 100px;
      font-size: 1.25rem;
      margin-bottom: 20px;
      
      &:disabled {
        opacity: 0.5;
        cursor: not-allowed;
      }
    }
    
    .terms {
      font-size: 0.8125rem;
      color: var(--text-muted);
      max-width: 600px;
      margin: 0 auto;
    }
  `]
})
export class PlansComponent {
  selectedPlan = signal<string | null>(null);
  
  plans: Plan[] = [
    { id: 'basic', name: 'Basic', price: 6.99, quality: 'Good', resolution: '720p', devices: 1, downloads: false, ads: true },
    { id: 'standard', name: 'Standard', price: 15.49, quality: 'Great', resolution: '1080p', devices: 2, downloads: true, ads: false, popular: true },
    { id: 'premium', name: 'Premium', price: 22.99, quality: 'Best', resolution: '4K + HDR', devices: 4, downloads: true, ads: false }
  ];
  
  selectPlan(planId: string): void {
    this.selectedPlan.set(planId);
  }
}
