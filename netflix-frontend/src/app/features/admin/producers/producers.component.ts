/**
 * Admin Producers Component
 * Manage producer accounts and their content
 */
import { Component, OnInit, signal, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';

interface Producer {
  id: string;
  name: string;
  email: string;
  company: string;
  status: string;
  videoCount: number;
  totalViews: number;
  revenue: number;
  joinedAt: string;
  avatar: string;
}

@Component({
  selector: 'app-admin-producers',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, MatIconModule, MatMenuModule, MatPaginatorModule],
  template: `
    <div class="producers-page">
      <div class="page-header">
        <div class="header-left">
          <h1>Producers</h1>
          <span class="count">{{ totalProducers() }} producers</span>
        </div>
        <button class="btn-netflix btn-primary" (click)="openAddModal()">
          <mat-icon>person_add</mat-icon>
          Add Producer
        </button>
      </div>
      
      <div class="stats-row">
        <div class="stat-card">
          <mat-icon>videocam</mat-icon>
          <div class="stat-info">
            <span class="value">{{ totalProducers() }}</span>
            <span class="label">Active Producers</span>
          </div>
        </div>
        <div class="stat-card">
          <mat-icon>movie</mat-icon>
          <div class="stat-info">
            <span class="value">1,456</span>
            <span class="label">Total Videos</span>
          </div>
        </div>
        <div class="stat-card">
          <mat-icon>visibility</mat-icon>
          <div class="stat-info">
            <span class="value">12.5M</span>
            <span class="label">Total Views</span>
          </div>
        </div>
        <div class="stat-card">
          <mat-icon>attach_money</mat-icon>
          <div class="stat-info">
            <span class="value">$234K</span>
            <span class="label">Revenue Share</span>
          </div>
        </div>
      </div>
      
      <div class="filters-bar">
        <div class="search-box">
          <mat-icon>search</mat-icon>
          <input type="text" placeholder="Search producers..." [(ngModel)]="searchQuery" (ngModelChange)="onSearch()">
        </div>
      </div>
      
      <div class="producers-grid">
        @for (producer of producers(); track producer.id) {
          <div class="producer-card">
            <div class="producer-header">
              <img [src]="producer.avatar" [alt]="producer.name" class="avatar">
              <button class="action-btn" [matMenuTriggerFor]="menu">
                <mat-icon>more_vert</mat-icon>
              </button>
              <mat-menu #menu="matMenu">
                <button mat-menu-item (click)="viewProducer(producer)">
                  <mat-icon>visibility</mat-icon>
                  <span>View Profile</span>
                </button>
                <button mat-menu-item (click)="viewVideos(producer)">
                  <mat-icon>movie</mat-icon>
                  <span>View Videos</span>
                </button>
                <button mat-menu-item (click)="editProducer(producer)">
                  <mat-icon>edit</mat-icon>
                  <span>Edit</span>
                </button>
                @if (producer.status === 'Active') {
                  <button mat-menu-item (click)="suspendProducer(producer)">
                    <mat-icon>block</mat-icon>
                    <span>Suspend</span>
                  </button>
                } @else {
                  <button mat-menu-item (click)="activateProducer(producer)">
                    <mat-icon>check_circle</mat-icon>
                    <span>Activate</span>
                  </button>
                }
                <button mat-menu-item class="danger" (click)="deleteProducer(producer)">
                  <mat-icon>delete</mat-icon>
                  <span>Delete</span>
                </button>
              </mat-menu>
            </div>
            
            <div class="producer-info">
              <h3>{{ producer.name }}</h3>
              <p class="company">{{ producer.company }}</p>
              <p class="email">{{ producer.email }}</p>
              <span class="status-badge" [class]="producer.status.toLowerCase()">{{ producer.status }}</span>
            </div>
            
            <div class="producer-stats">
              <div class="stat">
                <span class="value">{{ producer.videoCount }}</span>
                <span class="label">Videos</span>
              </div>
              <div class="stat">
                <span class="value">{{ formatNumber(producer.totalViews) }}</span>
                <span class="label">Views</span>
              </div>
              <div class="stat">
                <span class="value">\${{ formatNumber(producer.revenue) }}</span>
                <span class="label">Revenue</span>
              </div>
            </div>
            
            <div class="producer-footer">
              <span class="joined">Joined {{ formatDate(producer.joinedAt) }}</span>
            </div>
          </div>
        }
      </div>
      
      <mat-paginator 
        [length]="totalProducers()"
        [pageSize]="pageSize"
        [pageSizeOptions]="[12, 24, 48]"
        (page)="onPageChange($event)">
      </mat-paginator>
    </div>
  `,
  styles: [`
    .producers-page {
      display: flex;
      flex-direction: column;
      gap: 24px;
    }
    
    .page-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      h1 { font-size: 1.5rem; margin: 0; }
      .count { color: var(--text-muted); font-size: 0.875rem; margin-left: 12px; }
      .header-left { display: flex; align-items: baseline; }
    }
    
    .btn-netflix {
      display: flex;
      align-items: center;
      gap: 8px;
      
      mat-icon { font-size: 20px; width: 20px; height: 20px; }
    }
    
    .stats-row {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
      gap: 16px;
    }
    
    .stat-card {
      background: var(--bg-secondary);
      border-radius: 12px;
      padding: 20px;
      border: 1px solid var(--border-color);
      display: flex;
      align-items: center;
      gap: 16px;
      
      > mat-icon {
        font-size: 32px;
        width: 32px;
        height: 32px;
        color: var(--netflix-red);
      }
      
      .stat-info {
        display: flex;
        flex-direction: column;
        
        .value { font-size: 1.5rem; font-weight: 700; }
        .label { font-size: 0.75rem; color: var(--text-muted); }
      }
    }
    
    .filters-bar {
      display: flex;
      gap: 16px;
    }
    
    .search-box {
      flex: 1;
      max-width: 400px;
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px 16px;
      background: var(--bg-secondary);
      border: 1px solid var(--border-color);
      border-radius: 8px;
      
      mat-icon { color: var(--text-muted); }
      
      input {
        flex: 1;
        background: transparent;
        border: none;
        color: var(--text-primary);
        font-size: 0.9rem;
        
        &::placeholder { color: var(--text-muted); }
        &:focus { outline: none; }
      }
    }
    
    .producers-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
      gap: 20px;
    }
    
    .producer-card {
      background: var(--bg-secondary);
      border-radius: 12px;
      padding: 24px;
      border: 1px solid var(--border-color);
      transition: all 0.2s ease;
      
      &:hover {
        border-color: var(--text-muted);
        transform: translateY(-2px);
      }
    }
    
    .producer-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 16px;
      
      .avatar {
        width: 64px;
        height: 64px;
        border-radius: 50%;
        object-fit: cover;
      }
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
    
    .producer-info {
      margin-bottom: 20px;
      
      h3 { font-size: 1.25rem; margin: 0 0 4px; }
      .company { color: var(--text-secondary); font-size: 0.9rem; margin-bottom: 4px; }
      .email { color: var(--text-muted); font-size: 0.8rem; margin-bottom: 12px; }
    }
    
    .status-badge {
      display: inline-block;
      padding: 4px 10px;
      border-radius: 4px;
      font-size: 0.75rem;
      font-weight: 600;
      text-transform: uppercase;
      
      &.active { background: rgba(46, 204, 113, 0.2); color: #2ecc71; }
      &.pending { background: rgba(241, 196, 15, 0.2); color: #f1c40f; }
      &.suspended { background: rgba(231, 76, 60, 0.2); color: #e74c3c; }
    }
    
    .producer-stats {
      display: flex;
      gap: 24px;
      padding: 16px 0;
      border-top: 1px solid var(--border-color);
      border-bottom: 1px solid var(--border-color);
      
      .stat {
        display: flex;
        flex-direction: column;
        
        .value { font-size: 1.125rem; font-weight: 600; }
        .label { font-size: 0.7rem; color: var(--text-muted); text-transform: uppercase; }
      }
    }
    
    .producer-footer {
      padding-top: 12px;
      
      .joined { font-size: 0.8rem; color: var(--text-muted); }
    }
    
    .danger { color: var(--netflix-red); }
    mat-paginator { background: transparent; }
  `]
})
export class AdminProducersComponent implements OnInit {
  producers = signal<Producer[]>([]);
  totalProducers = signal(0);
  searchQuery = '';
  pageSize = 12;
  currentPage = 0;
  
  ngOnInit(): void {
    this.loadProducers();
  }
  
  private loadProducers(): void {
    const mockProducers: Producer[] = Array.from({ length: 24 }, (_, i) => ({
      id: `producer-${i}`,
      name: `Producer ${i + 1}`,
      email: `producer${i + 1}@studio.com`,
      company: ['Studio A', 'Studio B', 'Production Co', 'Media House'][i % 4],
      status: ['Active', 'Active', 'Active', 'Pending', 'Suspended'][i % 5],
      videoCount: Math.floor(Math.random() * 50) + 5,
      totalViews: Math.floor(Math.random() * 1000000),
      revenue: Math.floor(Math.random() * 50000),
      joinedAt: new Date(Date.now() - Math.random() * 365 * 24 * 60 * 60 * 1000).toISOString(),
      avatar: `https://i.pravatar.cc/150?img=${(i % 70) + 1}`
    }));
    
    this.producers.set(mockProducers.slice(0, this.pageSize));
    this.totalProducers.set(mockProducers.length);
  }
  
  onSearch(): void { this.loadProducers(); }
  
  onPageChange(event: PageEvent): void {
    this.currentPage = event.pageIndex;
    this.pageSize = event.pageSize;
    this.loadProducers();
  }
  
  openAddModal(): void { console.log('Open add producer modal'); }
  viewProducer(producer: Producer): void { console.log('View producer:', producer); }
  viewVideos(producer: Producer): void { console.log('View videos:', producer); }
  editProducer(producer: Producer): void { console.log('Edit producer:', producer); }
  suspendProducer(producer: Producer): void { console.log('Suspend producer:', producer); }
  activateProducer(producer: Producer): void { console.log('Activate producer:', producer); }
  
  deleteProducer(producer: Producer): void {
    if (confirm(`Are you sure you want to delete "${producer.name}"?`)) {
      this.producers.update(list => list.filter(p => p.id !== producer.id));
    }
  }
  
  formatNumber(num: number): string {
    if (num >= 1000000) return (num / 1000000).toFixed(1) + 'M';
    if (num >= 1000) return (num / 1000).toFixed(1) + 'K';
    return num.toString();
  }
  
  formatDate(dateStr: string): string {
    return new Date(dateStr).toLocaleDateString('en-US', {
      month: 'short', year: 'numeric'
    });
  }
}
