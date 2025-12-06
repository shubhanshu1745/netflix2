/**
 * Admin Videos Component
 * Video management with CRUD operations
 */
import { Component, OnInit, signal, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatMenuModule } from '@angular/material/menu';
import { MatDialogModule } from '@angular/material/dialog';
import { MatSelectModule } from '@angular/material/select';
import { MatChipsModule } from '@angular/material/chips';

interface Video {
  id: string;
  title: string;
  type: string;
  status: string;
  producer: string;
  views: number;
  rating: number;
  uploadedAt: string;
  thumbnailUrl: string;
}

@Component({
  selector: 'app-admin-videos',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    CommonModule, FormsModule, MatIconModule, MatTableModule, 
    MatPaginatorModule, MatMenuModule, MatDialogModule, 
    MatSelectModule, MatChipsModule
  ],
  template: `
    <div class="videos-page">
      <div class="page-header">
        <div class="header-left">
          <h1>Video Management</h1>
          <span class="count">{{ totalVideos() }} videos</span>
        </div>
        <button class="btn-netflix btn-primary" (click)="openAddModal()">
          <mat-icon>add</mat-icon>
          Add Video
        </button>
      </div>
      
      <div class="filters-bar">
        <div class="search-box">
          <mat-icon>search</mat-icon>
          <input type="text" placeholder="Search videos..." [(ngModel)]="searchQuery" (ngModelChange)="onSearch()">
        </div>
        
        <mat-select placeholder="Type" [(ngModel)]="filterType" (selectionChange)="applyFilters()">
          <mat-option [value]="null">All Types</mat-option>
          <mat-option value="MOVIE">Movies</mat-option>
          <mat-option value="TV_SHOW">TV Shows</mat-option>
          <mat-option value="DOCUMENTARY">Documentaries</mat-option>
        </mat-select>
        
        <mat-select placeholder="Status" [(ngModel)]="filterStatus" (selectionChange)="applyFilters()">
          <mat-option [value]="null">All Statuses</mat-option>
          <mat-option value="READY">Ready</mat-option>
          <mat-option value="PROCESSING">Processing</mat-option>
          <mat-option value="PENDING">Pending</mat-option>
          <mat-option value="REJECTED">Rejected</mat-option>
        </mat-select>
      </div>
      
      <div class="table-container">
        <table class="data-table">
          <thead>
            <tr>
              <th>Video</th>
              <th>Type</th>
              <th>Status</th>
              <th>Producer</th>
              <th>Views</th>
              <th>Rating</th>
              <th>Uploaded</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            @for (video of videos(); track video.id) {
              <tr>
                <td>
                  <div class="video-cell">
                    <img [src]="video.thumbnailUrl" [alt]="video.title" class="thumbnail">
                    <span class="title">{{ video.title }}</span>
                  </div>
                </td>
                <td>
                  <span class="type-badge">{{ video.type }}</span>
                </td>
                <td>
                  <span class="status-badge" [class]="video.status.toLowerCase()">{{ video.status }}</span>
                </td>
                <td>{{ video.producer }}</td>
                <td>{{ formatNumber(video.views) }}</td>
                <td>
                  <div class="rating">
                    <mat-icon>star</mat-icon>
                    {{ video.rating.toFixed(1) }}
                  </div>
                </td>
                <td>{{ formatDate(video.uploadedAt) }}</td>
                <td>
                  <button class="action-btn" [matMenuTriggerFor]="menu">
                    <mat-icon>more_vert</mat-icon>
                  </button>
                  <mat-menu #menu="matMenu">
                    <button mat-menu-item (click)="viewVideo(video)">
                      <mat-icon>visibility</mat-icon>
                      <span>View</span>
                    </button>
                    <button mat-menu-item (click)="editVideo(video)">
                      <mat-icon>edit</mat-icon>
                      <span>Edit</span>
                    </button>
                    @if (video.status === 'PENDING') {
                      <button mat-menu-item (click)="approveVideo(video)">
                        <mat-icon>check_circle</mat-icon>
                        <span>Approve</span>
                      </button>
                      <button mat-menu-item (click)="rejectVideo(video)">
                        <mat-icon>cancel</mat-icon>
                        <span>Reject</span>
                      </button>
                    }
                    <button mat-menu-item class="danger" (click)="deleteVideo(video)">
                      <mat-icon>delete</mat-icon>
                      <span>Delete</span>
                    </button>
                  </mat-menu>
                </td>
              </tr>
            }
          </tbody>
        </table>
      </div>
      
      <mat-paginator 
        [length]="totalVideos()"
        [pageSize]="pageSize"
        [pageSizeOptions]="[10, 25, 50, 100]"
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
      
      h1 {
        font-size: 1.5rem;
        margin: 0;
      }
      
      .count {
        color: var(--text-muted);
        font-size: 0.875rem;
        margin-left: 12px;
      }
      
      .header-left {
        display: flex;
        align-items: baseline;
      }
    }
    
    .btn-netflix {
      display: flex;
      align-items: center;
      gap: 8px;
      
      mat-icon {
        font-size: 20px;
        width: 20px;
        height: 20px;
      }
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
      
      mat-icon {
        color: var(--text-muted);
      }
      
      input {
        flex: 1;
        background: transparent;
        border: none;
        color: var(--text-primary);
        font-size: 0.9rem;
        
        &::placeholder {
          color: var(--text-muted);
        }
        
        &:focus {
          outline: none;
        }
      }
    }
    
    mat-select {
      width: 150px;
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
      
      tbody tr {
        transition: background 0.2s ease;
        
        &:hover {
          background: var(--bg-tertiary);
        }
        
        &:last-child td {
          border-bottom: none;
        }
      }
    }
    
    .video-cell {
      display: flex;
      align-items: center;
      gap: 12px;
      
      .thumbnail {
        width: 80px;
        height: 45px;
        object-fit: cover;
        border-radius: 4px;
      }
      
      .title {
        font-weight: 500;
        max-width: 200px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
    }
    
    .type-badge {
      padding: 4px 10px;
      border-radius: 4px;
      font-size: 0.75rem;
      font-weight: 500;
      background: var(--bg-tertiary);
      color: var(--text-secondary);
    }
    
    .status-badge {
      padding: 4px 10px;
      border-radius: 4px;
      font-size: 0.75rem;
      font-weight: 600;
      text-transform: uppercase;
      
      &.ready {
        background: rgba(46, 204, 113, 0.2);
        color: #2ecc71;
      }
      
      &.processing {
        background: rgba(52, 152, 219, 0.2);
        color: #3498db;
      }
      
      &.pending {
        background: rgba(241, 196, 15, 0.2);
        color: #f1c40f;
      }
      
      &.rejected {
        background: rgba(231, 76, 60, 0.2);
        color: #e74c3c;
      }
    }
    
    .rating {
      display: flex;
      align-items: center;
      gap: 4px;
      
      mat-icon {
        font-size: 16px;
        width: 16px;
        height: 16px;
        color: #f1c40f;
      }
    }
    
    .action-btn {
      background: transparent;
      border: none;
      color: var(--text-muted);
      cursor: pointer;
      padding: 8px;
      border-radius: 4px;
      
      &:hover {
        background: var(--bg-tertiary);
        color: var(--text-primary);
      }
    }
    
    .danger {
      color: var(--netflix-red);
    }
    
    mat-paginator {
      background: transparent;
    }
  `]
})
export class AdminVideosComponent implements OnInit {
  videos = signal<Video[]>([]);
  totalVideos = signal(0);
  
  searchQuery = '';
  filterType: string | null = null;
  filterStatus: string | null = null;
  pageSize = 10;
  currentPage = 0;
  
  ngOnInit(): void {
    this.loadVideos();
  }
  
  private loadVideos(): void {
    const mockVideos: Video[] = Array.from({ length: 25 }, (_, i) => ({
      id: `video-${i}`,
      title: `Video Title ${i + 1}`,
      type: ['MOVIE', 'TV_SHOW', 'DOCUMENTARY'][i % 3],
      status: ['READY', 'PROCESSING', 'PENDING', 'REJECTED'][i % 4],
      producer: ['Studio A', 'Studio B', 'Studio C'][i % 3],
      views: Math.floor(Math.random() * 100000),
      rating: 6 + Math.random() * 4,
      uploadedAt: new Date(Date.now() - Math.random() * 30 * 24 * 60 * 60 * 1000).toISOString(),
      thumbnailUrl: `https://picsum.photos/seed/video${i}/160/90`
    }));
    
    this.videos.set(mockVideos.slice(0, this.pageSize));
    this.totalVideos.set(mockVideos.length);
  }
  
  onSearch(): void {
    this.loadVideos();
  }
  
  applyFilters(): void {
    this.loadVideos();
  }
  
  onPageChange(event: PageEvent): void {
    this.currentPage = event.pageIndex;
    this.pageSize = event.pageSize;
    this.loadVideos();
  }
  
  openAddModal(): void {
    console.log('Open add video modal');
  }
  
  viewVideo(video: Video): void {
    console.log('View video:', video);
  }
  
  editVideo(video: Video): void {
    console.log('Edit video:', video);
  }
  
  approveVideo(video: Video): void {
    console.log('Approve video:', video);
  }
  
  rejectVideo(video: Video): void {
    console.log('Reject video:', video);
  }
  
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
  
  formatDate(dateStr: string): string {
    return new Date(dateStr).toLocaleDateString('en-US', {
      month: 'short',
      day: 'numeric',
      year: 'numeric'
    });
  }
}
