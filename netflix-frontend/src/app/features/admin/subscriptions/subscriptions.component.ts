/**
 * Admin Subscriptions Component
 * Manage subscription plans and view subscriber data
 */
import { Component, OnInit, signal, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatTabsModule } from '@angular/material/tabs';
import { MatMenuModule } from '@angular/material/menu';

interface Plan {
  id: string;
  name: string;
  price: number;
  maxQuality: string;
  maxStreams: number;
  downloads: boolean;
  ads: boolean;
  subscribers: number;
  revenue: number;
  isActive: boolean;
}

interface Subscription {
  id: string;
  user: string;
  email: string;
  plan: string;
  status: string;
  startDate: string;
  renewalDate: string;
  amount: number;
}

@Component({
  selector: 'app-admin-subscriptions',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, MatIconModule, MatTabsModule, MatMenuModule],
  template: `
    <div class="subscriptions-page">
      <div class="page-header">
        <h1>Subscriptions</h1>
        <div class="revenue-summary">
          <div class="revenue-card">
            <span class="label">Monthly Revenue</span>
            <span class="value">$127,450</span>
          </div>
          <div class="revenue-card">
            <span class="label">Active Subscribers</span>
            <span class="value">8,234</span>
          </div>
        </div>
      </div>
      
      <mat-tab-group animationDuration="200ms">
        <mat-tab label="Plans">
          <div class="tab-content">
            <div class="plans-header">
              <h2>Subscription Plans</h2>
              <button class="btn-netflix btn-primary" (click)="openAddPlanModal()">
                <mat-icon>add</mat-icon>
                Add Plan
              </button>
            </div>
            
            <div class="plans-grid">
              @for (plan of plans(); track plan.id) {
                <div class="plan-card" [class.inactive]="!plan.isActive">
                  <div class="plan-header">
                    <h3>{{ plan.name }}</h3>
                    <button class="action-btn" [matMenuTriggerFor]="menu">
                      <mat-icon>more_vert</mat-icon>
                    </button>
                    <mat-menu #menu="matMenu">
                      <button mat-menu-item (click)="editPlan(plan)">
                        <mat-icon>edit</mat-icon>
                        <span>Edit</span>
                      </button>
                      <button mat-menu-item (click)="togglePlanStatus(plan)">
                        <mat-icon>{{ plan.isActive ? 'pause' : 'play_arrow' }}</mat-icon>
                        <span>{{ plan.isActive ? 'Deactivate' : 'Activate' }}</span>
                      </button>
                    </mat-menu>
                  </div>
                  
                  <div class="plan-price">
                    <span class="amount">\${{ plan.price }}</span>
                    <span class="period">/month</span>
                  </div>
                  
                  <ul class="plan-features">
                    <li>
                      <mat-icon>check</mat-icon>
                      {{ plan.maxQuality }} quality
                    </li>
                    <li>
                      <mat-icon>check</mat-icon>
                      {{ plan.maxStreams }} screen{{ plan.maxStreams > 1 ? 's' : '' }}
                    </li>
                    <li>
                      <mat-icon>{{ plan.downloads ? 'check' : 'close' }}</mat-icon>
                      {{ plan.downloads ? 'Downloads' : 'No downloads' }}
                    </li>
                    <li>
                      <mat-icon>{{ plan.ads ? 'close' : 'check' }}</mat-icon>
                      {{ plan.ads ? 'With ads' : 'Ad-free' }}
                    </li>
                  </ul>
                  
                  <div class="plan-stats">
                    <div class="stat">
                      <span class="stat-value">{{ formatNumber(plan.subscribers) }}</span>
                      <span class="stat-label">Subscribers</span>
                    </div>
                    <div class="stat">
                      <span class="stat-value">\${{ formatNumber(plan.revenue) }}</span>
                      <span class="stat-label">Revenue</span>
                    </div>
                  </div>
                </div>
              }
            </div>
          </div>
        </mat-tab>
        
        <mat-tab label="Subscribers">
          <div class="tab-content">
            <div class="subscribers-header">
              <h2>Recent Subscriptions</h2>
              <div class="search-box">
                <mat-icon>search</mat-icon>
                <input type="text" placeholder="Search subscribers..." [(ngModel)]="searchQuery">
              </div>
            </div>
            
            <div class="table-container">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>User</th>
                    <th>Plan</th>
                    <th>Status</th>
                    <th>Start Date</th>
                    <th>Next Billing</th>
                    <th>Amount</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  @for (sub of subscriptions(); track sub.id) {
                    <tr>
                      <td>
                        <div class="user-cell">
                          <span class="name">{{ sub.user }}</span>
                          <span class="email">{{ sub.email }}</span>
                        </div>
                      </td>
                      <td>
                        <span class="plan-badge" [class]="sub.plan.toLowerCase()">{{ sub.plan }}</span>
                      </td>
                      <td>
                        <span class="status-badge" [class]="sub.status.toLowerCase()">{{ sub.status }}</span>
                      </td>
                      <td>{{ formatDate(sub.startDate) }}</td>
                      <td>{{ formatDate(sub.renewalDate) }}</td>
                      <td>\${{ sub.amount }}</td>
                      <td>
                        <button class="action-btn" [matMenuTriggerFor]="subMenu">
                          <mat-icon>more_vert</mat-icon>
                        </button>
                        <mat-menu #subMenu="matMenu">
                          <button mat-menu-item (click)="viewSubscription(sub)">
                            <mat-icon>visibility</mat-icon>
                            <span>View</span>
                          </button>
                          <button mat-menu-item (click)="cancelSubscription(sub)">
                            <mat-icon>cancel</mat-icon>
                            <span>Cancel</span>
                          </button>
                        </mat-menu>
                      </td>
                    </tr>
                  }
                </tbody>
              </table>
            </div>
          </div>
        </mat-tab>
      </mat-tab-group>
    </div>
  `,
  styles: [`
    .subscriptions-page {
      display: flex;
      flex-direction: column;
      gap: 24px;
    }
    
    .page-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      flex-wrap: wrap;
      gap: 20px;
      
      h1 { font-size: 1.5rem; margin: 0; }
    }
    
    .revenue-summary {
      display: flex;
      gap: 20px;
    }
    
    .revenue-card {
      background: var(--bg-secondary);
      padding: 16px 24px;
      border-radius: 8px;
      border: 1px solid var(--border-color);
      display: flex;
      flex-direction: column;
      gap: 4px;
      
      .label { font-size: 0.75rem; color: var(--text-muted); text-transform: uppercase; }
      .value { font-size: 1.5rem; font-weight: 700; }
    }
    
    .tab-content { padding: 24px 0; }
    
    .plans-header, .subscribers-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 24px;
      
      h2 { font-size: 1.25rem; margin: 0; }
    }
    
    .btn-netflix {
      display: flex;
      align-items: center;
      gap: 8px;
      
      mat-icon { font-size: 20px; width: 20px; height: 20px; }
    }
    
    .plans-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
      gap: 20px;
    }
    
    .plan-card {
      background: var(--bg-secondary);
      border-radius: 12px;
      padding: 24px;
      border: 1px solid var(--border-color);
      
      &.inactive { opacity: 0.6; }
    }
    
    .plan-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;
      
      h3 { font-size: 1.25rem; margin: 0; }
    }
    
    .plan-price {
      margin-bottom: 20px;
      
      .amount { font-size: 2.5rem; font-weight: 700; }
      .period { color: var(--text-muted); font-size: 0.9rem; }
    }
    
    .plan-features {
      list-style: none;
      margin-bottom: 20px;
      padding-bottom: 20px;
      border-bottom: 1px solid var(--border-color);
      
      li {
        display: flex;
        align-items: center;
        gap: 10px;
        padding: 8px 0;
        color: var(--text-secondary);
        font-size: 0.9rem;
        
        mat-icon { font-size: 18px; width: 18px; height: 18px; color: var(--success); }
      }
    }
    
    .plan-stats {
      display: flex;
      gap: 24px;
    }
    
    .stat {
      display: flex;
      flex-direction: column;
      
      .stat-value { font-size: 1.25rem; font-weight: 600; }
      .stat-label { font-size: 0.75rem; color: var(--text-muted); }
    }
    
    .search-box {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 10px 16px;
      background: var(--bg-secondary);
      border: 1px solid var(--border-color);
      border-radius: 8px;
      
      mat-icon { color: var(--text-muted); }
      
      input {
        background: transparent;
        border: none;
        color: var(--text-primary);
        font-size: 0.9rem;
        width: 200px;
        
        &::placeholder { color: var(--text-muted); }
        &:focus { outline: none; }
      }
    }
    
    .table-container {
      background: var(--bg-secondary);
      border-radius: 12px;
      overflow: hidden;
      border: 1px solid var(--border-color);
    }
    
    .data-table {
      width: 100%;
      border-collapse: collapse;
      
      th, td {
        padding: 16px;
        text-align: left;
        border-bottom: 1px solid var(--border-color);
      }
      
      th {
        background: var(--bg-tertiary);
        font-weight: 600;
        font-size: 0.75rem;
        text-transform: uppercase;
        letter-spacing: 0.5px;
        color: var(--text-muted);
      }
      
      tbody tr:last-child td { border-bottom: none; }
      tbody tr:hover { background: var(--bg-tertiary); }
    }
    
    .user-cell {
      display: flex;
      flex-direction: column;
      
      .name { font-weight: 500; }
      .email { font-size: 0.8rem; color: var(--text-muted); }
    }
    
    .plan-badge {
      padding: 4px 10px;
      border-radius: 4px;
      font-size: 0.75rem;
      font-weight: 500;
      
      &.premium { background: rgba(241, 196, 15, 0.2); color: #f1c40f; }
      &.standard { background: rgba(46, 204, 113, 0.2); color: #2ecc71; }
      &.basic { background: rgba(149, 165, 166, 0.2); color: #95a5a6; }
    }
    
    .status-badge {
      padding: 4px 10px;
      border-radius: 4px;
      font-size: 0.75rem;
      font-weight: 600;
      text-transform: uppercase;
      
      &.active { background: rgba(46, 204, 113, 0.2); color: #2ecc71; }
      &.cancelled { background: rgba(231, 76, 60, 0.2); color: #e74c3c; }
      &.pending { background: rgba(241, 196, 15, 0.2); color: #f1c40f; }
    }
    
    .action-btn {
      background: transparent;
      border: none;
      color: var(--text-muted);
      cursor: pointer;
      padding: 4px;
      border-radius: 4px;
      
      &:hover { background: var(--bg-tertiary); color: var(--text-primary); }
    }
  `]
})
export class AdminSubscriptionsComponent implements OnInit {
  plans = signal<Plan[]>([]);
  subscriptions = signal<Subscription[]>([]);
  searchQuery = '';
  
  ngOnInit(): void {
    this.loadData();
  }
  
  private loadData(): void {
    this.plans.set([
      { id: '1', name: 'Basic', price: 6.99, maxQuality: '720p', maxStreams: 1, downloads: false, ads: true, subscribers: 2450, revenue: 17128, isActive: true },
      { id: '2', name: 'Standard', price: 15.49, maxQuality: '1080p', maxStreams: 2, downloads: true, ads: false, subscribers: 4120, revenue: 63839, isActive: true },
      { id: '3', name: 'Premium', price: 22.99, maxQuality: '4K + HDR', maxStreams: 4, downloads: true, ads: false, subscribers: 1664, revenue: 38255, isActive: true }
    ]);
    
    this.subscriptions.set(Array.from({ length: 10 }, (_, i) => ({
      id: `sub-${i}`,
      user: `User ${i + 1}`,
      email: `user${i + 1}@example.com`,
      plan: ['Basic', 'Standard', 'Premium'][i % 3],
      status: ['Active', 'Active', 'Active', 'Cancelled', 'Pending'][i % 5],
      startDate: new Date(Date.now() - Math.random() * 365 * 24 * 60 * 60 * 1000).toISOString(),
      renewalDate: new Date(Date.now() + Math.random() * 30 * 24 * 60 * 60 * 1000).toISOString(),
      amount: [6.99, 15.49, 22.99][i % 3]
    })));
  }
  
  openAddPlanModal(): void { console.log('Open add plan modal'); }
  editPlan(plan: Plan): void { console.log('Edit plan:', plan); }
  
  togglePlanStatus(plan: Plan): void {
    this.plans.update(list => 
      list.map(p => p.id === plan.id ? { ...p, isActive: !p.isActive } : p)
    );
  }
  
  viewSubscription(sub: Subscription): void { console.log('View subscription:', sub); }
  cancelSubscription(sub: Subscription): void { console.log('Cancel subscription:', sub); }
  
  formatNumber(num: number): string {
    if (num >= 1000) return (num / 1000).toFixed(1) + 'K';
    return num.toString();
  }
  
  formatDate(dateStr: string): string {
    return new Date(dateStr).toLocaleDateString('en-US', {
      month: 'short', day: 'numeric', year: 'numeric'
    });
  }
}
