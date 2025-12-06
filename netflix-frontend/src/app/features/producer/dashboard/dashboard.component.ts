/**
 * Producer Dashboard Component
 * Overview of producer's content and performance metrics
 */
import { Component, OnInit, signal, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';

interface StatCard {
  title: string;
  value: string;
  change: number;
  icon: string;
}

interface RecentVideo {
  id: string;
  title: string;
  views: number;
  revenue: number;
  status: string;
  thumbnailUrl: string;
}

@Component({
  selector: 'app-producer-dashboard',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, RouterModule, MatIconModule],
  template: `
    <div class="dashboard">
      <div class="welcome-banner">
        <div class="banner-content">
          <h2>Welcome back, Producer!</h2>
          <p>Here's how your content is performing this month.</p>
        </div>
        <a routerLink="/producer/upload" class="btn-netflix btn-primary">
          <mat-icon>cloud_upload</mat-icon>
          Upload New Video
        </a>
      </div>
      
      <div class="stats-grid">
        @for (stat of stats(); track stat.title) {
          <div class="stat-card">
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
        <div class="performance-chart">
          <div class="section-header">
            <h3>Performance Overview</h3>
            <select class="period-select">
              <option>Last 7 days</option>
              <option>Last 30 days</option>
              <option>Last 90 days</option>
            </select>
          </div>
          <div class="chart-placeholder">
            <div class="chart-area">
              <svg viewBox="0 0 400 150" class="line-chart">
                <polyline
                  fill="none"
                  stroke="url(#gradient)"
                  stroke-width="3"
                  points="0,120 50,100 100,110 150,60 200,80 250,40 300,50 350,20 400,30"
                />
                <defs>
                  <linearGradient id="gradient" x1="0%" y1="0%" x2="100%" y2="0%">
                    <stop offset="0%" style="stop-color:#e50914;stop-opacity:1" />
                    <stop offset="100%" style="stop-color:#b20710;stop-opacity:1" />
                  </linearGradient>
                </defs>
              </svg>
            </div>
            <div class="chart-legend">
              <span class="legend-item">
                <span class="dot views"></span>
                Views: 125.4K
              </span>
              <span class="legend-item">
                <span class="dot revenue"></span>
                Revenue: $4,250
              </span>
            </div>
          </div>
        </div>
        
        <div class="recent-videos">
          <div class="section-header">
            <h3>Recent Videos</h3>
            <a routerLink="/producer/videos" class="view-all">View All</a>
          </div>
          <div class="videos-list">
            @for (video of recentVideos(); track video.id) {
              <div class="video-item">
                <img [src]="video.thumbnailUrl" [alt]="video.title" class="thumbnail">
                <div class="video-info">
                  <span class="title">{{ video.title }}</span>
                  <span class="status-badge" [class]="video.status.toLowerCase()">{{ video.status }}</span>
                </div>
                <div class="video-stats">
                  <span class="views">
                    <mat-icon>visibility</mat-icon>
                    {{ formatNumber(video.views) }}
                  </span>
                  <span class="revenue">\${{ video.revenue }}</span>
                </div>
              </div>
            }
          </div>
        </div>
      </div>
      
      <div class="quick-actions">
        <h3>Quick Actions</h3>
        <div class="actions-grid">
          <a routerLink="/producer/upload" class="action-card">
            <mat-icon>cloud_upload</mat-icon>
            <span>Upload Video</span>
          </a>
          <a routerLink="/producer/analytics" class="action-card">
            <mat-icon>analytics</mat-icon>
            <span>View Analytics</span>
          </a>
          <a routerLink="/producer/videos" class="action-card">
            <mat-icon>movie</mat-icon>
            <span>Manage Videos</span>
          </a>
          <a routerLink="/producer/settings" class="action-card">
            <mat-icon>settings</mat-icon>
            <span>Settings</span>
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
    
    .welcome-banner {
      background: linear-gradient(135deg, rgba(229, 9, 20, 0.2), rgba(178, 7, 16, 0.1));
      border: 1px solid rgba(229, 9, 20, 0.3);
      border-radius: 16px;
      padding: 32px;
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      h2 { font-size: 1.75rem; margin-bottom: 8px; }
      p { color: var(--text-secondary); }
    }
    
    .btn-netflix {
      display: flex;
      align-items: center;
      gap: 8px;
      text-decoration: none;
      
      mat-icon { font-size: 20px; width: 20px; height: 20px; }
    }
    
    .stats-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
      gap: 20px;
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
    }
    
    .stat-icon {
      width: 48px;
      height: 48px;
      border-radius: 12px;
      background: linear-gradient(135deg, rgba(229, 9, 20, 0.2), rgba(229, 9, 20, 0.1));
      display: flex;
      align-items: center;
      justify-content: center;
      
      mat-icon { font-size: 24px; width: 24px; height: 24px; color: var(--netflix-red); }
    }
    
    .stat-info {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 4px;
    }
    
    .stat-value { font-size: 1.75rem; font-weight: 700; line-height: 1; }
    .stat-title { font-size: 0.875rem; color: var(--text-muted); }
    
    .stat-change {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 0.75rem;
      padding: 4px 8px;
      border-radius: 20px;
      
      mat-icon { font-size: 16px; width: 16px; height: 16px; }
      
      &.positive { background: rgba(46, 204, 113, 0.1); color: #2ecc71; }
      &.negative { background: rgba(231, 76, 60, 0.1); color: #e74c3c; }
    }
    
    .dashboard-grid {
      display: grid;
      grid-template-columns: 2fr 1fr;
      gap: 24px;
      
      @media (max-width: 1024px) { grid-template-columns: 1fr; }
    }
    
    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
      
      h3 { font-size: 1.125rem; margin: 0; }
      
      .view-all {
        color: var(--netflix-red);
        font-size: 0.875rem;
        
        &:hover { text-decoration: underline; }
      }
    }
    
    .period-select {
      background: var(--bg-tertiary);
      border: 1px solid var(--border-color);
      color: var(--text-primary);
      padding: 8px 12px;
      border-radius: 6px;
      font-size: 0.875rem;
    }
    
    .performance-chart {
      background: var(--bg-secondary);
      border-radius: 12px;
      padding: 24px;
      border: 1px solid var(--border-color);
    }
    
    .chart-placeholder {
      height: 200px;
      display: flex;
      flex-direction: column;
    }
    
    .chart-area {
      flex: 1;
      display: flex;
      align-items: center;
      
      .line-chart { width: 100%; height: 150px; }
    }
    
    .chart-legend {
      display: flex;
      gap: 24px;
      padding-top: 16px;
      
      .legend-item {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 0.875rem;
        color: var(--text-secondary);
      }
      
      .dot {
        width: 10px;
        height: 10px;
        border-radius: 50%;
        
        &.views { background: var(--netflix-red); }
        &.revenue { background: #2ecc71; }
      }
    }
    
    .recent-videos {
      background: var(--bg-secondary);
      border-radius: 12px;
      padding: 24px;
      border: 1px solid var(--border-color);
    }
    
    .videos-list {
      display: flex;
      flex-direction: column;
      gap: 12px;
    }
    
    .video-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px;
      background: var(--bg-tertiary);
      border-radius: 8px;
      transition: background 0.2s ease;
      
      &:hover { background: rgba(255,255,255,0.05); }
      
      .thumbnail {
        width: 80px;
        height: 45px;
        object-fit: cover;
        border-radius: 4px;
      }
      
      .video-info {
        flex: 1;
        display: flex;
        flex-direction: column;
        gap: 4px;
        
        .title {
          font-weight: 500;
          font-size: 0.9rem;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
          max-width: 150px;
        }
      }
      
      .video-stats {
        display: flex;
        flex-direction: column;
        align-items: flex-end;
        gap: 4px;
        
        .views {
          display: flex;
          align-items: center;
          gap: 4px;
          font-size: 0.8rem;
          color: var(--text-muted);
          
          mat-icon { font-size: 14px; width: 14px; height: 14px; }
        }
        
        .revenue {
          font-size: 0.9rem;
          font-weight: 600;
          color: #2ecc71;
        }
      }
    }
    
    .status-badge {
      display: inline-block;
      padding: 2px 8px;
      border-radius: 4px;
      font-size: 0.7rem;
      font-weight: 600;
      text-transform: uppercase;
      
      &.ready { background: rgba(46, 204, 113, 0.2); color: #2ecc71; }
      &.processing { background: rgba(52, 152, 219, 0.2); color: #3498db; }
      &.pending { background: rgba(241, 196, 15, 0.2); color: #f1c40f; }
    }
    
    .quick-actions {
      h3 { font-size: 1.125rem; margin-bottom: 20px; }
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
      background: var(--bg-secondary);
      border-radius: 12px;
      text-decoration: none;
      color: var(--text-primary);
      transition: all 0.2s ease;
      border: 1px solid var(--border-color);
      
      mat-icon { font-size: 32px; width: 32px; height: 32px; color: var(--netflix-red); }
      span { font-size: 0.9rem; font-weight: 500; }
      
      &:hover {
        border-color: var(--netflix-red);
        transform: translateY(-2px);
      }
    }
  `]
})
export class ProducerDashboardComponent implements OnInit {
  stats = signal<StatCard[]>([]);
  recentVideos = signal<RecentVideo[]>([]);
  
  ngOnInit(): void {
    this.loadData();
  }
  
  private loadData(): void {
    this.stats.set([
      { title: 'Total Views', value: '125.4K', change: 18, icon: 'visibility' },
      { title: 'Total Videos', value: '24', change: 8, icon: 'movie' },
      { title: 'Revenue', value: '$4,250', change: 12, icon: 'attach_money' },
      { title: 'Subscribers', value: '2.1K', change: -3, icon: 'people' }
    ]);
    
    this.recentVideos.set([
      { id: '1', title: 'The Adventure Begins', views: 45200, revenue: 1250, status: 'Ready', thumbnailUrl: 'https://picsum.photos/seed/vid1/160/90' },
      { id: '2', title: 'Journey to the Unknown', views: 32100, revenue: 890, status: 'Ready', thumbnailUrl: 'https://picsum.photos/seed/vid2/160/90' },
      { id: '3', title: 'New Horizons', views: 12500, revenue: 450, status: 'Processing', thumbnailUrl: 'https://picsum.photos/seed/vid3/160/90' },
      { id: '4', title: 'The Final Chapter', views: 0, revenue: 0, status: 'Pending', thumbnailUrl: 'https://picsum.photos/seed/vid4/160/90' }
    ]);
  }
  
  formatNumber(num: number): string {
    if (num >= 1000000) return (num / 1000000).toFixed(1) + 'M';
    if (num >= 1000) return (num / 1000).toFixed(1) + 'K';
    return num.toString();
  }
}
