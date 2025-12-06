/**
 * Admin Dashboard Component
 * Overview of platform statistics and key metrics
 */
import { Component, OnInit, signal, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card';

interface StatCard {
  title: string;
  value: string;
  change: number;
  icon: string;
  color: string;
}

interface RecentActivity {
  type: string;
  message: string;
  time: string;
  icon: string;
}

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, RouterModule, MatIconModule, MatCardModule],
  template: `
    <div class="dashboard">
      <div class="stats-grid">
        @for (stat of stats(); track stat.title) {
          <div class="stat-card" [style.--accent-color]="stat.color">
            <div class="stat-icon">
              <mat-icon>{{ stat.icon }}</mat-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stat.value }}</span>
              <span class="stat-title">{{ stat.title }}</span>
            </div>
            <div class="stat-change" [class.positive]="stat.change > 0" [class.negative]="stat.change < 0">
              <mat-icon>{{ stat.change > 0 ? 'trending_up' : 'trending_down' }}</mat-icon>
              <span>{{ stat.change > 0 ? '+' : '' }}{{ stat.change }}%</span>
            </div>
          </div>
        }
      </div>
      
      <div class="dashboard-grid">
        <div class="chart-section">
          <h2>Platform Overview</h2>
          <div class="chart-placeholder">
            <div class="mock-chart">
              <div class="bar" style="height: 60%"></div>
              <div class="bar" style="height: 80%"></div>
              <div class="bar" style="height: 45%"></div>
              <div class="bar" style="height: 90%"></div>
              <div class="bar" style="height: 70%"></div>
              <div class="bar" style="height: 55%"></div>
              <div class="bar" style="height: 85%"></div>
            </div>
            <div class="chart-labels">
              <span>Mon</span>
              <span>Tue</span>
              <span>Wed</span>
              <span>Thu</span>
              <span>Fri</span>
              <span>Sat</span>
              <span>Sun</span>
            </div>
          </div>
        </div>
        
        <div class="activity-section">
          <h2>Recent Activity</h2>
          <div class="activity-list">
            @for (activity of recentActivities; track activity.message) {
              <div class="activity-item">
                <div class="activity-icon" [class]="activity.type">
                  <mat-icon>{{ activity.icon }}</mat-icon>
                </div>
                <div class="activity-info">
                  <span class="activity-message">{{ activity.message }}</span>
                  <span class="activity-time">{{ activity.time }}</span>
                </div>
              </div>
            }
          </div>
        </div>
      </div>
      
      <div class="quick-actions">
        <h2>Quick Actions</h2>
        <div class="actions-grid">
          <a routerLink="/admin/videos" class="action-card">
            <mat-icon>add_circle</mat-icon>
            <span>Add Video</span>
          </a>
          <a routerLink="/admin/users" class="action-card">
            <mat-icon>person_add</mat-icon>
            <span>Add User</span>
          </a>
          <a routerLink="/admin/categories" class="action-card">
            <mat-icon>create_new_folder</mat-icon>
            <span>Add Category</span>
          </a>
          <a routerLink="/admin/producers" class="action-card">
            <mat-icon>group_add</mat-icon>
            <span>Add Producer</span>
          </a>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .dashboard {
      display: flex;
      flex-direction: column;
      gap: 32px;
    }
    
    .stats-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
      gap: 24px;
    }
    
    .stat-card {
      background: var(--bg-secondary);
      border-radius: 12px;
      padding: 24px;
      display: flex;
      align-items: flex-start;
      gap: 16px;
      border: 1px solid var(--border-color);
      position: relative;
      overflow: hidden;
      
      &::before {
        content: '';
        position: absolute;
        top: 0;
        left: 0;
        width: 4px;
        height: 100%;
        background: var(--accent-color);
      }
    }
    
    .stat-icon {
      width: 48px;
      height: 48px;
      border-radius: 12px;
      background: rgba(229, 9, 20, 0.1);
      display: flex;
      align-items: center;
      justify-content: center;
      
      mat-icon {
        font-size: 24px;
        width: 24px;
        height: 24px;
        color: var(--netflix-red);
      }
    }
    
    .stat-info {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 4px;
    }
    
    .stat-value {
      font-size: 1.75rem;
      font-weight: 700;
      line-height: 1;
    }
    
    .stat-title {
      font-size: 0.875rem;
      color: var(--text-muted);
    }
    
    .stat-change {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 0.75rem;
      padding: 4px 8px;
      border-radius: 20px;
      
      mat-icon {
        font-size: 16px;
        width: 16px;
        height: 16px;
      }
      
      &.positive {
        background: rgba(46, 204, 113, 0.1);
        color: #2ecc71;
      }
      
      &.negative {
        background: rgba(231, 76, 60, 0.1);
        color: #e74c3c;
      }
    }
    
    .dashboard-grid {
      display: grid;
      grid-template-columns: 2fr 1fr;
      gap: 24px;
      
      @media (max-width: 1024px) {
        grid-template-columns: 1fr;
      }
    }
    
    h2 {
      font-size: 1.25rem;
      margin-bottom: 20px;
      font-weight: 600;
    }
    
    .chart-section {
      background: var(--bg-secondary);
      border-radius: 12px;
      padding: 24px;
      border: 1px solid var(--border-color);
    }
    
    .chart-placeholder {
      height: 250px;
      display: flex;
      flex-direction: column;
    }
    
    .mock-chart {
      flex: 1;
      display: flex;
      align-items: flex-end;
      gap: 16px;
      padding: 0 20px;
      
      .bar {
        flex: 1;
        background: linear-gradient(180deg, var(--netflix-red), rgba(229, 9, 20, 0.3));
        border-radius: 4px 4px 0 0;
        transition: height 0.3s ease;
        
        &:hover {
          background: linear-gradient(180deg, #ff2d3a, rgba(229, 9, 20, 0.5));
        }
      }
    }
    
    .chart-labels {
      display: flex;
      justify-content: space-around;
      padding: 12px 20px 0;
      font-size: 0.75rem;
      color: var(--text-muted);
    }
    
    .activity-section {
      background: var(--bg-secondary);
      border-radius: 12px;
      padding: 24px;
      border: 1px solid var(--border-color);
    }
    
    .activity-list {
      display: flex;
      flex-direction: column;
      gap: 16px;
    }
    
    .activity-item {
      display: flex;
      gap: 12px;
      align-items: flex-start;
    }
    
    .activity-icon {
      width: 36px;
      height: 36px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;
      
      mat-icon {
        font-size: 18px;
        width: 18px;
        height: 18px;
      }
      
      &.user {
        background: rgba(52, 152, 219, 0.2);
        color: #3498db;
      }
      
      &.video {
        background: rgba(46, 204, 113, 0.2);
        color: #2ecc71;
      }
      
      &.subscription {
        background: rgba(155, 89, 182, 0.2);
        color: #9b59b6;
      }
      
      &.alert {
        background: rgba(231, 76, 60, 0.2);
        color: #e74c3c;
      }
    }
    
    .activity-info {
      display: flex;
      flex-direction: column;
      gap: 4px;
    }
    
    .activity-message {
      font-size: 0.875rem;
      line-height: 1.4;
    }
    
    .activity-time {
      font-size: 0.75rem;
      color: var(--text-muted);
    }
    
    .quick-actions {
      background: var(--bg-secondary);
      border-radius: 12px;
      padding: 24px;
      border: 1px solid var(--border-color);
    }
    
    .actions-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
      gap: 16px;
    }
    
    .action-card {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 12px;
      padding: 24px;
      background: var(--bg-tertiary);
      border-radius: 12px;
      text-decoration: none;
      color: var(--text-primary);
      transition: all 0.2s ease;
      border: 1px solid transparent;
      
      mat-icon {
        font-size: 32px;
        width: 32px;
        height: 32px;
        color: var(--netflix-red);
      }
      
      span {
        font-size: 0.875rem;
        font-weight: 500;
      }
      
      &:hover {
        border-color: var(--netflix-red);
        transform: translateY(-2px);
      }
    }
  `]
})
export class AdminDashboardComponent implements OnInit {
  stats = signal<StatCard[]>([]);
  
  recentActivities: RecentActivity[] = [
    { type: 'user', message: 'New user registered: john@email.com', time: '2 minutes ago', icon: 'person_add' },
    { type: 'video', message: 'Video uploaded: "The Last Adventure"', time: '15 minutes ago', icon: 'movie' },
    { type: 'subscription', message: 'Premium subscription activated', time: '1 hour ago', icon: 'card_membership' },
    { type: 'alert', message: 'Failed login attempt detected', time: '2 hours ago', icon: 'warning' },
    { type: 'video', message: 'Video approved: "Journey Home"', time: '3 hours ago', icon: 'check_circle' }
  ];
  
  ngOnInit(): void {
    this.loadStats();
  }
  
  private loadStats(): void {
    this.stats.set([
      { title: 'Total Users', value: '12,847', change: 12, icon: 'people', color: '#3498db' },
      { title: 'Active Subscriptions', value: '8,234', change: 8, icon: 'card_membership', color: '#2ecc71' },
      { title: 'Total Videos', value: '1,456', change: 5, icon: 'movie', color: '#9b59b6' },
      { title: 'Monthly Revenue', value: '$127,450', change: -3, icon: 'attach_money', color: '#e74c3c' }
    ]);
  }
}
