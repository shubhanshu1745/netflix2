/**
 * Producer Analytics Component
 * View detailed analytics and performance metrics
 */
import { Component, OnInit, signal, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatSelectModule } from '@angular/material/select';
import { FormsModule } from '@angular/forms';

interface TopVideo {
  id: string;
  title: string;
  views: number;
  watchTime: number;
  revenue: number;
  thumbnailUrl: string;
}

interface MetricCard {
  title: string;
  value: string;
  change: number;
  icon: string;
}

@Component({
  selector: 'app-producer-analytics',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, MatIconModule, MatSelectModule, FormsModule],
  template: `
    <div class="analytics-page">
      <div class="page-header">
        <h1>Analytics</h1>
        <mat-select [(ngModel)]="selectedPeriod" (selectionChange)="onPeriodChange()">
          <mat-option value="7d">Last 7 days</mat-option>
          <mat-option value="30d">Last 30 days</mat-option>
          <mat-option value="90d">Last 90 days</mat-option>
          <mat-option value="1y">Last year</mat-option>
        </mat-select>
      </div>
      
      <div class="metrics-grid">
        @for (metric of metrics(); track metric.title) {
          <div class="metric-card">
            <div class="metric-icon">
              <mat-icon>{{ metric.icon }}</mat-icon>
            </div>
            <div class="metric-info">
              <span class="metric-value">{{ metric.value }}</span>
              <span class="metric-title">{{ metric.title }}</span>
            </div>
            <div class="metric-change" [class.positive]="metric.change > 0" [class.negative]="metric.change < 0">
              <mat-icon>{{ metric.change > 0 ? 'trending_up' : 'trending_down' }}</mat-icon>
              <span>{{ metric.change > 0 ? '+' : '' }}{{ metric.change }}%</span>
            </div>
          </div>
        }
      </div>
      
      <div class="charts-section">
        <div class="chart-card">
          <div class="chart-header">
            <h3>Views Over Time</h3>
          </div>
          <div class="chart-area">
            <svg viewBox="0 0 600 200" class="area-chart">
              <defs>
                <linearGradient id="areaGradient" x1="0%" y1="0%" x2="0%" y2="100%">
                  <stop offset="0%" style="stop-color:#e50914;stop-opacity:0.3" />
                  <stop offset="100%" style="stop-color:#e50914;stop-opacity:0" />
                </linearGradient>
              </defs>
              <path 
                d="M0,180 L50,150 L100,160 L150,120 L200,140 L250,80 L300,100 L350,60 L400,70 L450,40 L500,50 L550,30 L600,40 L600,200 L0,200 Z" 
                fill="url(#areaGradient)"
              />
              <polyline
                fill="none"
                stroke="#e50914"
                stroke-width="3"
                points="0,180 50,150 100,160 150,120 200,140 250,80 300,100 350,60 400,70 450,40 500,50 550,30 600,40"
              />
            </svg>
          </div>
        </div>
        
        <div class="chart-card">
          <div class="chart-header">
            <h3>Revenue by Category</h3>
          </div>
          <div class="donut-chart">
            <svg viewBox="0 0 200 200">
              <circle cx="100" cy="100" r="80" fill="none" stroke="var(--bg-tertiary)" stroke-width="20"/>
              <circle cx="100" cy="100" r="80" fill="none" stroke="#e50914" stroke-width="20" 
                      stroke-dasharray="251.2 502.4" stroke-dashoffset="0" transform="rotate(-90 100 100)"/>
              <circle cx="100" cy="100" r="80" fill="none" stroke="#3498db" stroke-width="20" 
                      stroke-dasharray="150.7 502.4" stroke-dashoffset="-251.2" transform="rotate(-90 100 100)"/>
              <circle cx="100" cy="100" r="80" fill="none" stroke="#2ecc71" stroke-width="20" 
                      stroke-dasharray="100.5 502.4" stroke-dashoffset="-401.9" transform="rotate(-90 100 100)"/>
            </svg>
            <div class="chart-center">
              <span class="total">\$4,250</span>
              <span class="label">Total Revenue</span>
            </div>
          </div>
          <div class="chart-legend">
            <div class="legend-item">
              <span class="dot" style="background: #e50914"></span>
              <span>Movies (50%)</span>
            </div>
            <div class="legend-item">
              <span class="dot" style="background: #3498db"></span>
              <span>TV Shows (30%)</span>
            </div>
            <div class="legend-item">
              <span class="dot" style="background: #2ecc71"></span>
              <span>Documentaries (20%)</span>
            </div>
          </div>
        </div>
      </div>
      
      <div class="top-videos">
        <h3>Top Performing Videos</h3>
        <div class="videos-table">
          <div class="table-header">
            <span>Video</span>
            <span>Views</span>
            <span>Watch Time</span>
            <span>Revenue</span>
          </div>
          @for (video of topVideos(); track video.id; let i = $index) {
            <div class="table-row">
              <div class="video-cell">
                <span class="rank">{{ i + 1 }}</span>
                <img [src]="video.thumbnailUrl" [alt]="video.title">
                <span class="title">{{ video.title }}</span>
              </div>
              <span class="views">{{ formatNumber(video.views) }}</span>
              <span class="watch-time">{{ formatWatchTime(video.watchTime) }}</span>
              <span class="revenue">\${{ video.revenue.toFixed(2) }}</span>
            </div>
          }
        </div>
      </div>
      
      <div class="audience-insights">
        <h3>Audience Insights</h3>
        <div class="insights-grid">
          <div class="insight-card">
            <h4>Top Regions</h4>
            <div class="bar-chart">
              <div class="bar-item">
                <span class="label">United States</span>
                <div class="bar-track">
                  <div class="bar-fill" style="width: 45%"></div>
                </div>
                <span class="value">45%</span>
              </div>
              <div class="bar-item">
                <span class="label">United Kingdom</span>
                <div class="bar-track">
                  <div class="bar-fill" style="width: 25%"></div>
                </div>
                <span class="value">25%</span>
              </div>
              <div class="bar-item">
                <span class="label">Canada</span>
                <div class="bar-track">
                  <div class="bar-fill" style="width: 15%"></div>
                </div>
                <span class="value">15%</span>
              </div>
              <div class="bar-item">
                <span class="label">Australia</span>
                <div class="bar-track">
                  <div class="bar-fill" style="width: 10%"></div>
                </div>
                <span class="value">10%</span>
              </div>
            </div>
          </div>
          
          <div class="insight-card">
            <h4>Age Demographics</h4>
            <div class="bar-chart">
              <div class="bar-item">
                <span class="label">18-24</span>
                <div class="bar-track">
                  <div class="bar-fill" style="width: 30%"></div>
                </div>
                <span class="value">30%</span>
              </div>
              <div class="bar-item">
                <span class="label">25-34</span>
                <div class="bar-track">
                  <div class="bar-fill" style="width: 40%"></div>
                </div>
                <span class="value">40%</span>
              </div>
              <div class="bar-item">
                <span class="label">35-44</span>
                <div class="bar-track">
                  <div class="bar-fill" style="width: 20%"></div>
                </div>
                <span class="value">20%</span>
              </div>
              <div class="bar-item">
                <span class="label">45+</span>
                <div class="bar-track">
                  <div class="bar-fill" style="width: 10%"></div>
                </div>
                <span class="value">10%</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .analytics-page {
      display: flex;
      flex-direction: column;
      gap: 32px;
    }
    
    .page-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      h1 { font-size: 1.5rem; margin: 0; }
      
      mat-select { width: 150px; }
    }
    
    .metrics-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
      gap: 20px;
    }
    
    .metric-card {
      background: var(--bg-secondary);
      border-radius: 12px;
      padding: 24px;
      display: flex;
      align-items: flex-start;
      gap: 16px;
      border: 1px solid var(--border-color);
    }
    
    .metric-icon {
      width: 48px;
      height: 48px;
      border-radius: 12px;
      background: linear-gradient(135deg, rgba(229, 9, 20, 0.2), rgba(229, 9, 20, 0.1));
      display: flex;
      align-items: center;
      justify-content: center;
      
      mat-icon { font-size: 24px; width: 24px; height: 24px; color: var(--netflix-red); }
    }
    
    .metric-info {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 4px;
    }
    
    .metric-value { font-size: 1.75rem; font-weight: 700; line-height: 1; }
    .metric-title { font-size: 0.875rem; color: var(--text-muted); }
    
    .metric-change {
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
    
    .charts-section {
      display: grid;
      grid-template-columns: 2fr 1fr;
      gap: 24px;
      
      @media (max-width: 1024px) { grid-template-columns: 1fr; }
    }
    
    .chart-card {
      background: var(--bg-secondary);
      border-radius: 12px;
      padding: 24px;
      border: 1px solid var(--border-color);
    }
    
    .chart-header {
      margin-bottom: 20px;
      
      h3 { font-size: 1.125rem; margin: 0; }
    }
    
    .chart-area {
      height: 200px;
      
      .area-chart { width: 100%; height: 100%; }
    }
    
    .donut-chart {
      position: relative;
      display: flex;
      justify-content: center;
      margin-bottom: 20px;
      
      svg { width: 200px; height: 200px; }
      
      .chart-center {
        position: absolute;
        top: 50%;
        left: 50%;
        transform: translate(-50%, -50%);
        text-align: center;
        
        .total { display: block; font-size: 1.5rem; font-weight: 700; }
        .label { display: block; font-size: 0.75rem; color: var(--text-muted); }
      }
    }
    
    .chart-legend {
      display: flex;
      justify-content: center;
      gap: 20px;
      flex-wrap: wrap;
    }
    
    .legend-item {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 0.875rem;
      color: var(--text-secondary);
      
      .dot { width: 10px; height: 10px; border-radius: 50%; }
    }
    
    .top-videos {
      h3 { font-size: 1.125rem; margin-bottom: 20px; }
    }
    
    .videos-table {
      background: var(--bg-secondary);
      border-radius: 12px;
      overflow: hidden;
      border: 1px solid var(--border-color);
    }
    
    .table-header {
      display: grid;
      grid-template-columns: 2fr 1fr 1fr 1fr;
      padding: 16px 20px;
      background: var(--bg-tertiary);
      font-size: 0.75rem;
      text-transform: uppercase;
      letter-spacing: 0.5px;
      color: var(--text-muted);
    }
    
    .table-row {
      display: grid;
      grid-template-columns: 2fr 1fr 1fr 1fr;
      padding: 16px 20px;
      align-items: center;
      border-bottom: 1px solid var(--border-color);
      
      &:last-child { border-bottom: none; }
      &:hover { background: var(--bg-tertiary); }
    }
    
    .video-cell {
      display: flex;
      align-items: center;
      gap: 12px;
      
      .rank {
        width: 24px;
        height: 24px;
        background: var(--bg-tertiary);
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 0.75rem;
        font-weight: 600;
      }
      
      img { width: 60px; height: 34px; object-fit: cover; border-radius: 4px; }
      .title { font-weight: 500; }
    }
    
    .revenue { color: #2ecc71; font-weight: 600; }
    
    .audience-insights {
      h3 { font-size: 1.125rem; margin-bottom: 20px; }
    }
    
    .insights-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
      gap: 24px;
    }
    
    .insight-card {
      background: var(--bg-secondary);
      border-radius: 12px;
      padding: 24px;
      border: 1px solid var(--border-color);
      
      h4 { font-size: 1rem; margin-bottom: 20px; }
    }
    
    .bar-chart {
      display: flex;
      flex-direction: column;
      gap: 16px;
    }
    
    .bar-item {
      display: grid;
      grid-template-columns: 100px 1fr 50px;
      gap: 12px;
      align-items: center;
      
      .label { font-size: 0.875rem; color: var(--text-secondary); }
      
      .bar-track {
        height: 8px;
        background: var(--bg-tertiary);
        border-radius: 4px;
        overflow: hidden;
      }
      
      .bar-fill {
        height: 100%;
        background: linear-gradient(90deg, var(--netflix-red), #b20710);
        border-radius: 4px;
      }
      
      .value { font-size: 0.875rem; text-align: right; }
    }
  `]
})
export class ProducerAnalyticsComponent implements OnInit {
  selectedPeriod = '30d';
  metrics = signal<MetricCard[]>([]);
  topVideos = signal<TopVideo[]>([]);
  
  ngOnInit(): void {
    this.loadData();
  }
  
  private loadData(): void {
    this.metrics.set([
      { title: 'Total Views', value: '125.4K', change: 18, icon: 'visibility' },
      { title: 'Watch Time', value: '1,240h', change: 12, icon: 'schedule' },
      { title: 'Revenue', value: '$4,250', change: 8, icon: 'attach_money' },
      { title: 'Engagement', value: '4.8%', change: -2, icon: 'trending_up' }
    ]);
    
    this.topVideos.set([
      { id: '1', title: 'The Adventure Begins', views: 45200, watchTime: 180000, revenue: 1250.50, thumbnailUrl: 'https://picsum.photos/seed/top1/120/68' },
      { id: '2', title: 'Journey to the Unknown', views: 32100, watchTime: 128000, revenue: 890.25, thumbnailUrl: 'https://picsum.photos/seed/top2/120/68' },
      { id: '3', title: 'Into the Wild', views: 28500, watchTime: 98000, revenue: 756.00, thumbnailUrl: 'https://picsum.photos/seed/top3/120/68' },
      { id: '4', title: 'New Horizons', views: 22300, watchTime: 78000, revenue: 612.75, thumbnailUrl: 'https://picsum.photos/seed/top4/120/68' },
      { id: '5', title: 'The Final Chapter', views: 18900, watchTime: 62000, revenue: 498.50, thumbnailUrl: 'https://picsum.photos/seed/top5/120/68' }
    ]);
  }
  
  onPeriodChange(): void {
    this.loadData();
  }
  
  formatNumber(num: number): string {
    if (num >= 1000000) return (num / 1000000).toFixed(1) + 'M';
    if (num >= 1000) return (num / 1000).toFixed(1) + 'K';
    return num.toString();
  }
  
  formatWatchTime(seconds: number): string {
    const hours = Math.floor(seconds / 3600);
    if (hours >= 1000) return (hours / 1000).toFixed(1) + 'K hrs';
    return hours + ' hrs';
  }
}
