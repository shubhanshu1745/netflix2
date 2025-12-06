/**
 * Producer Videos Component
 * Manage uploaded videos with CRUD operations
 */
import { Component, OnInit, signal, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatSelectModule } from '@angular/material/select';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';

interface Video {
  id: string;
  title: string;
  description: string;
  type: string;
  status: string;
  views: number;
  likes: number;
  revenue: number;
  uploadedAt: string;
  thumbnailUrl: string;
  duration: number;
}

@Component({
  selector: 'app-producer-videos',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, RouterModule, FormsModule, MatIconModule, MatMenuModule, MatSelectModule, MatPaginatorModule],
  template: `
    <div class="videos-page">
      <div class="page-header">
        <div class="header-left">
          <h1>My Videos</h1>
          <span class="count">{{ totalVideos() }} videos</span>
        </div>
        <a routerLink="/producer/upload" class="btn-netflix btn-primary">
          <mat-icon>cloud_upload</mat-icon>
          Upload New
        </a>
      </div>
      
      <div class="filters-bar">
        <div class="search-box">
          <mat-icon>search</mat-icon>
          <input type="text" placeholder="Search videos..." [(ngModel)]="searchQuery" (ngModelChange)="onSearch()">
        </div>
        
        <mat-select placeholder="Status" [(ngModel)]="filterStatus" (selectionChange)="applyFilters()">
          <mat-option [value]="null">All Statuses</mat-option>
          <mat-option value="READY">Ready</mat-option>
          <mat-option value="PROCESSING">Processing</mat-option>
          <mat-option value="PENDING">Pending Review</mat-option>
          <mat-option value="REJECTED">Rejected</mat-option>
        </mat-select>
        
        <mat-select placeholder="Sort By" [(ngModel)]="sortBy" (selectionChange)="applyFilters()">
          <mat-option value="newest">Newest First</mat-option>
          <mat-option value="views">Most Views</mat-option>
          <mat-option value="revenue">Highest Revenue</mat-option>
        </mat-select>
      </div>
      
      <div class="videos-grid">
        @for (video of videos(); track video.id) {
          <div class="video-card">
            <div class="video-thumbnail">
              <img [src]="video.thumbnailUrl" [alt]="video.title">
              <span class="duration">{{ formatDuration(video.duration) }}</span>
              <span class="status-badge" [class]="video.status.toLowerCase()">{{ video.status }}</span>
            </div>
            
            <div class="video-content">
              <div class="video-header">
                <h3>{{ video.title }}</h3>
                <button class="action-btn" [matMenuTriggerFor]="menu">
                  <mat-icon>more_vert</mat-icon>
                </button>
                <mat-menu #menu="matMenu">
                  <button mat-menu-item (click)="viewAnalytics(video)">
                    <mat-icon>analytics</mat-icon>
                    <span>Analytics</span>
                  </button>
                  <button mat-menu-item (click)="editVideo(video)">
                    <mat-icon>edit</mat-icon>
                    <span>Edit</span>
                  </button>
                  <button mat-menu-item (click)="duplicateVideo(video)">
                    <mat-icon>content_copy</mat-icon>
                    <span>Duplicate</span>
                  </button>
                  <button mat-menu-item class="danger" (click)="deleteVideo(video)">
                    <mat-icon>delete</mat-icon>
                    <span>Delete</span>
                  </button>
                </mat-menu>
              </div>
              
              <p class="description">{{ video.description }}</p>
              
              <div class="video-stats">
                <span class="stat">
                  <mat-icon>visibility</mat-icon>
                  {{ formatNumber(video.views) }}
                </span>
                <span class="stat">
                  <mat-icon>thumb_up</mat-icon>
                  {{ formatNumber(video.likes) }}
                </span>
                <span class="stat revenue">
                  <mat-icon>attach_money</mat-icon>
                  {{ video.revenue.toFixed(2) }}
                </span>
              </div>
              
              <div class="video-footer">
                <span class="date">{{ formatDate(video.uploadedAt) }}</span>
                <span class="type">{{ video.type }}</span>
              </div>
            </div>
          </div>
        }
      </div>
      
      @if (videos().length === 0) {
        <div class="empty-state">
          <mat-icon>movie</mat-icon>
          <h3>No videos yet</h3>
          <p>Upload your first video to get started</p>
          <a routerLink="/producer/upload" class="btn-netflix btn-primary">
            <mat-icon>cloud_upload</mat-icon>
            Upload Video
          </a>
        </div>
      }
      
      <mat-paginator 
        [length]="totalVideos()"
        [pageSize]="pageSize"
        [pageSizeOptions]="[12, 24, 48]"
        (page)="onPageChange($event)">
      </mat-paginator>
    </div>
  `,
  styles: [`
    .videos-page {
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
      text-decoration: none;
      
      mat-icon { font-size: 20px; width: 20px; height: 20px; }
    }
    
    .filters-bar {
      display: flex;
      gap: 16px;
      flex-wrap: wrap;
    }
    
    .search-box {
      flex: 1;
      min-width: 250px;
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
    
    mat-select { width: 150px; }
    
    .videos-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
      gap: 24px;
    }
    
    .video-card {
      background: var(--bg-secondary);
      border-radius: 12px;
      overflow: hidden;
      border: 1px solid var(--border-color);
      transition: all 0.2s ease;
      
      &:hover {
        border-color: var(--text-muted);
        transform: translateY(-2px);
      }
    }
    
    .video-thumbnail {
      position: relative;
      aspect-ratio: 16/9;
      
      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
      
      .duration {
        position: absolute;
        bottom: 8px;
        right: 8px;
        background: rgba(0,0,0,0.8);
        padding: 2px 6px;
        border-radius: 4px;
        font-size: 0.75rem;
      }
      
      .status-badge {
        position: absolute;
        top: 8px;
        left: 8px;
        padding: 4px 10px;
        border-radius: 4px;
        font-size: 0.7rem;
        font-weight: 600;
        text-transform: uppercase;
        
        &.ready { background: rgba(46, 204, 113, 0.9); color: white; }
        &.processing { background: rgba(52, 152, 219, 0.9); color: white; }
        &.pending { background: rgba(241, 196, 15, 0.9); color: #333; }
        &.rejected { background: rgba(231, 76, 60, 0.9); color: white; }
      }
    }
    
    .video-content {
      padding: 16px;
    }
    
    .video-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 8px;
      
      h3 {
        font-size: 1rem;
        margin: 0;
        flex: 1;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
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
    
    .description {
      color: var(--text-secondary);
      font-size: 0.85rem;
      margin-bottom: 12px;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
    }
    
    .video-stats {
      display: flex;
      gap: 16px;
      margin-bottom: 12px;
      
      .stat {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: 0.8rem;
        color: var(--text-muted);
        
        mat-icon { font-size: 16px; width: 16px; height: 16px; }
        
        &.revenue { color: #2ecc71; }
      }
    }
    
    .video-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding-top: 12px;
      border-top: 1px solid var(--border-color);
      
      .date, .type {
        font-size: 0.75rem;
        color: var(--text-muted);
      }
      
      .type {
        background: var(--bg-tertiary);
        padding: 2px 8px;
        border-radius: 4px;
      }
    }
    
    .empty-state {
      text-align: center;
      padding: 80px 20px;
      background: var(--bg-secondary);
      border-radius: 12px;
      border: 1px solid var(--border-color);
      
      mat-icon {
        font-size: 64px;
        width: 64px;
        height: 64px;
        color: var(--text-muted);
        margin-bottom: 16px;
      }
      
      h3 { margin-bottom: 8px; }
      p { color: var(--text-muted); margin-bottom: 24px; }
    }
    
    .danger { color: var(--netflix-red); }
    mat-paginator { background: transparent; }
  `]
})
export class ProducerVideosComponent implements OnInit {
  videos = signal<Video[]>([]);
  totalVideos = signal(0);
  
  searchQuery = '';
  filterStatus: string | null = null;
  sortBy = 'newest';
  pageSize = 12;
  currentPage = 0;
  
  ngOnInit(): void {
    this.loadVideos();
  }
  
  private loadVideos(): void {
    const mockVideos: Video[] = Array.from({ length: 24 }, (_, i) => ({
      id: `video-${i}`,
      title: `Video Title ${i + 1}`,
      description: 'An exciting video with amazing content that viewers will love.',
      type: ['Movie', 'TV Show', 'Documentary'][i % 3],
      status: ['Ready', 'Processing', 'Pending', 'Rejected'][i % 4],
      views: Math.floor(Math.random() * 100000),
      likes: Math.floor(Math.random() * 5000),
      revenue: Math.random() * 500,
      uploadedAt: new Date(Date.now() - Math.random() * 90 * 24 * 60 * 60 * 1000).toISOString(),
      thumbnailUrl: `https://picsum.photos/seed/pvideo${i}/320/180`,
      duration: Math.floor(Math.random() * 7200) + 600
    }));
    
    this.videos.set(mockVideos.slice(0, this.pageSize));
    this.totalVideos.set(mockVideos.length);
  }
  
  onSearch(): void { this.loadVideos(); }
  applyFilters(): void { this.loadVideos(); }
  
  onPageChange(event: PageEvent): void {
    this.currentPage = event.pageIndex;
    this.pageSize = event.pageSize;
    this.loadVideos();
  }
  
  viewAnalytics(video: Video): void { console.log('View analytics:', video); }
  editVideo(video: Video): void { console.log('Edit video:', video); }
  duplicateVideo(video: Video): void { console.log('Duplicate video:', video); }
  
  deleteVideo(video: Video): void {
    if (confirm(`Are you sure you want to delete "${video.title}"?`)) {
      this.videos.update(list => list.filter(v => v.id !== video.id));
    }
  }
  
  formatNumber(num: number): string {
    if (num >= 1000000) return (num / 1000000).toFixed(1) + 'M';
    if (num >= 1000) return (num / 1000).toFixed(1) + 'K';
    return num.toString();
  }
  
  formatDuration(seconds: number): string {
    const h = Math.floor(seconds / 3600);
    const m = Math.floor((seconds % 3600) / 60);
    const s = seconds % 60;
    
    if (h > 0) return `${h}:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`;
    return `${m}:${s.toString().padStart(2, '0')}`;
  }
  
  formatDate(dateStr: string): string {
    return new Date(dateStr).toLocaleDateString('en-US', {
      month: 'short', day: 'numeric', year: 'numeric'
    });
  }
}
