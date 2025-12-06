/**
 * Video Card Component
 * Netflix-style video thumbnail card with hover effects
 */
import { Component, Input, Output, EventEmitter, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatTooltipModule } from '@angular/material/tooltip';
import { Video } from '@core/models/video.model';

@Component({
  selector: 'app-video-card',
  standalone: true,
  imports: [CommonModule, RouterModule, MatIconModule, MatButtonModule, MatTooltipModule],
  template: `
    <div 
      class="video-card" 
      [class.expanded]="isHovered()"
      (mouseenter)="onMouseEnter()"
      (mouseleave)="onMouseLeave()">
      
      <!-- Thumbnail Image -->
      <div class="thumbnail-container">
        <img 
          [src]="video.thumbnailUrl || defaultThumbnail" 
          [alt]="video.title"
          class="thumbnail"
          loading="lazy">
        
        <!-- Progress Bar (if watching) -->
        @if (video.userProgress && !video.userProgress.completed) {
          <div class="progress-bar">
            <div class="progress" [style.width.%]="video.userProgress.percentComplete"></div>
          </div>
        }
        
        <!-- Top 10 Badge -->
        @if (rank) {
          <div class="rank-badge">
            <span class="rank-number">{{ rank }}</span>
          </div>
        }
      </div>
      
      <!-- Expanded Info (on hover) -->
      @if (isHovered()) {
        <div class="card-info animate-slideUp">
          <!-- Action Buttons -->
          <div class="action-buttons">
            <button class="action-btn play" (click)="onPlay()" [matTooltip]="video.userProgress ? 'Resume' : 'Play'">
              <mat-icon>play_arrow</mat-icon>
            </button>
            <button class="action-btn" (click)="onAddToList()" [matTooltip]="video.isInWatchlist ? 'Remove from My List' : 'Add to My List'">
              <mat-icon>{{ video.isInWatchlist ? 'check' : 'add' }}</mat-icon>
            </button>
            <button class="action-btn" (click)="onLike()" matTooltip="I like this">
              <mat-icon>thumb_up</mat-icon>
            </button>
            <button class="action-btn expand" (click)="onShowDetails()" matTooltip="More info">
              <mat-icon>expand_more</mat-icon>
            </button>
          </div>
          
          <!-- Video Info -->
          <div class="video-meta">
            <span class="match">{{ getMatchPercentage() }}% Match</span>
            <span class="maturity">{{ video.maturityRating }}</span>
            <span class="duration">{{ formatDuration(video.duration) }}</span>
            <span class="quality">HD</span>
          </div>
          
          <!-- Genres -->
          <div class="genres">
            @for (genre of video.genres.slice(0, 3); track genre; let last = $last) {
              <span>{{ genre }}</span>
              @if (!last) {
                <span class="dot">•</span>
              }
            }
          </div>
        </div>
      }
    </div>
  `,
  styles: [`
    .video-card {
      position: relative;
      border-radius: 6px;
      overflow: visible;
      cursor: pointer;
      transition: transform 350ms cubic-bezier(0.25, 0.46, 0.45, 0.94), 
                  z-index 0ms 350ms,
                  box-shadow 350ms ease;
      
      &.expanded {
        transform: scale(1.5);
        z-index: 20;
        transition: transform 350ms cubic-bezier(0.25, 0.46, 0.45, 0.94), 
                    z-index 0ms 0ms,
                    box-shadow 350ms ease;
        box-shadow: 0 10px 40px rgba(0, 0, 0, 0.8);
        
        .thumbnail-container {
          border-radius: 6px 6px 0 0;
        }
        
        .thumbnail {
          filter: brightness(1.05);
        }
      }
    }
    
    .thumbnail-container {
      position: relative;
      aspect-ratio: 16 / 9;
      overflow: hidden;
      border-radius: 6px;
      background: linear-gradient(135deg, var(--bg-tertiary) 0%, var(--bg-card) 100%);
      
      &::after {
        content: '';
        position: absolute;
        inset: 0;
        background: linear-gradient(to top, rgba(0,0,0,0.3) 0%, transparent 50%);
        opacity: 0;
        transition: opacity 300ms ease;
      }
    }
    
    .video-card:hover .thumbnail-container::after {
      opacity: 1;
    }
    
    .thumbnail {
      width: 100%;
      height: 100%;
      object-fit: cover;
      transition: filter 300ms ease, transform 300ms ease;
    }
    
    .progress-bar {
      position: absolute;
      bottom: 0;
      left: 0;
      right: 0;
      height: 4px;
      background: rgba(255, 255, 255, 0.2);
      z-index: 2;
    }
    
    .progress {
      height: 100%;
      background: var(--netflix-red);
      box-shadow: 0 0 8px rgba(229, 9, 20, 0.6);
      transition: width 300ms ease;
    }
    
    .rank-badge {
      position: absolute;
      left: -15px;
      bottom: -5px;
      font-family: 'Bebas Neue', Impact, sans-serif;
      font-size: 6rem;
      font-weight: 800;
      color: transparent;
      -webkit-text-stroke: 3px var(--text-muted);
      text-shadow: 4px 4px 0 var(--bg-primary);
      line-height: 0.8;
      z-index: 1;
    }
    
    .card-info {
      position: absolute;
      top: 100%;
      left: 0;
      right: 0;
      background: linear-gradient(180deg, var(--bg-secondary) 0%, #1a1a1a 100%);
      padding: 14px;
      border-radius: 0 0 6px 6px;
      box-shadow: 0 8px 25px rgba(0, 0, 0, 0.7);
      animation: slideDown 200ms ease-out;
    }
    
    @keyframes slideDown {
      from {
        opacity: 0;
        transform: translateY(-10px);
      }
      to {
        opacity: 1;
        transform: translateY(0);
      }
    }
    
    .action-buttons {
      display: flex;
      gap: 8px;
      margin-bottom: 12px;
    }
    
    .action-btn {
      width: 34px;
      height: 34px;
      border-radius: 50%;
      border: 2px solid rgba(255, 255, 255, 0.5);
      background: rgba(42, 42, 42, 0.6);
      backdrop-filter: blur(4px);
      color: var(--text-primary);
      cursor: pointer;
      display: flex;
      align-items: center;
      justify-content: center;
      transition: all 200ms ease;
      
      mat-icon {
        font-size: 18px;
        width: 18px;
        height: 18px;
      }
      
      &:hover {
        border-color: var(--text-primary);
        background: rgba(255, 255, 255, 0.1);
        transform: scale(1.1);
      }
      
      &.play {
        background: var(--text-primary);
        border-color: var(--text-primary);
        color: var(--bg-primary);
        
        &:hover {
          background: #e6e6e6;
          transform: scale(1.15);
        }
      }
      
      &.expand {
        margin-left: auto;
      }
    }
    
    .video-meta {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 0.75rem;
      margin-bottom: 8px;
      flex-wrap: wrap;
    }
    
    .match {
      color: var(--success);
      font-weight: 700;
      text-shadow: 0 0 10px rgba(70, 211, 105, 0.3);
    }
    
    .maturity {
      padding: 2px 6px;
      border: 1px solid rgba(255, 255, 255, 0.4);
      font-size: 0.65rem;
      font-weight: 500;
      border-radius: 3px;
    }
    
    .duration {
      color: var(--text-secondary);
    }
    
    .quality {
      padding: 1px 5px;
      border: 1px solid rgba(255, 255, 255, 0.4);
      font-size: 0.6rem;
      font-weight: 600;
      border-radius: 3px;
      letter-spacing: 0.5px;
    }
    
    .genres {
      font-size: 0.72rem;
      color: var(--text-secondary);
      line-height: 1.4;
      
      .dot {
        margin: 0 5px;
        color: var(--text-muted);
        font-size: 0.5rem;
        vertical-align: middle;
      }
    }
    
    @media (max-width: 768px) {
      .video-card.expanded {
        transform: scale(1.1);
      }
      
      .rank-badge {
        font-size: 4rem;
        left: -10px;
      }
    }
  `]
})
export class VideoCardComponent {
  private router = inject(Router);
  
  @Input({ required: true }) video!: Video;
  @Input() rank?: number;
  @Output() addToList = new EventEmitter<Video>();
  @Output() like = new EventEmitter<Video>();
  @Output() showDetails = new EventEmitter<Video>();
  
  isHovered = signal(false);
  defaultThumbnail = 'assets/images/placeholder.jpg';
  
  private hoverTimeout: any;
  
  onMouseEnter(): void {
    this.hoverTimeout = setTimeout(() => this.isHovered.set(true), 300);
  }
  
  onMouseLeave(): void {
    clearTimeout(this.hoverTimeout);
    this.isHovered.set(false);
  }
  
  onAddToList(): void {
    this.addToList.emit(this.video);
  }
  
  onLike(): void {
    this.like.emit(this.video);
  }
  
  onShowDetails(): void {
    this.showDetails.emit(this.video);
  }
  
  /**
   * Play video with resume support (Requirements: 2.3)
   */
  onPlay(): void {
    if (this.video.userProgress && this.video.userProgress.progressSeconds > 0) {
      // Resume from saved position
      this.router.navigate(['/watch', this.video.id], {
        queryParams: { t: Math.floor(this.video.userProgress.progressSeconds) }
      });
    } else {
      this.router.navigate(['/watch', this.video.id]);
    }
  }
  
  getMatchPercentage(): number {
    // Simulate match percentage based on rating
    return Math.min(99, Math.round((this.video.rating / 10) * 100 + Math.random() * 10));
  }
  
  formatDuration(seconds: number): string {
    const hours = Math.floor(seconds / 3600);
    const minutes = Math.floor((seconds % 3600) / 60);
    
    if (hours > 0) {
      return `${hours}h ${minutes}m`;
    }
    return `${minutes}m`;
  }
}
