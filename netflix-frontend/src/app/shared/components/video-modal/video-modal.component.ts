/**
 * Video Modal Component
 * Netflix-style video detail modal/popup
 */
import { Component, Input, Output, EventEmitter, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { Video } from '@core/models/video.model';

@Component({
  selector: 'app-video-modal',
  standalone: true,
  imports: [CommonModule, RouterModule, MatIconModule, MatButtonModule],
  template: `
    <div class="modal-overlay" (click)="onOverlayClick($event)">
      <div class="modal-content">
        <!-- Close Button -->
        <button class="close-btn" (click)="close.emit()">
          <mat-icon>close</mat-icon>
        </button>
        
        <!-- Hero Section -->
        <div class="modal-hero" [style.backgroundImage]="'url(' + (video.backdropUrl || video.thumbnailUrl) + ')'">
          <div class="hero-gradient"></div>
          <div class="hero-content">
            <h1 class="title">{{ video.title }}</h1>
            <div class="action-buttons">
              <button class="btn-netflix btn-primary btn-play" [routerLink]="['/watch', video.id]">
                <mat-icon>play_arrow</mat-icon> Play
              </button>
              <button class="action-btn" (click)="addToList.emit(video)">
                <mat-icon>{{ video.isInWatchlist ? 'check' : 'add' }}</mat-icon>
              </button>
              <button class="action-btn">
                <mat-icon>thumb_up</mat-icon>
              </button>
            </div>
          </div>
        </div>
        
        <!-- Info Section -->
        <div class="modal-info">
          <div class="info-left">
            <div class="meta-row">
              <span class="match">{{ getMatchPercentage() }}% Match</span>
              <span class="year">{{ video.releaseYear }}</span>
              <span class="maturity">{{ video.maturityRating }}</span>
              <span class="duration">{{ formatDuration(video.duration) }}</span>
              <span class="quality">HD</span>
            </div>
            <p class="description">{{ video.description }}</p>
          </div>
          <div class="info-right">
            <p><span class="label">Cast:</span> {{ video.cast.join(', ') || 'N/A' }}</p>
            <p><span class="label">Genres:</span> {{ video.genres.join(', ') || 'N/A' }}</p>
            @if (video.director) {
              <p><span class="label">Director:</span> {{ video.director }}</p>
            }
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .modal-overlay {
      position: fixed;
      inset: 0;
      background: rgba(0, 0, 0, 0.85);
      backdrop-filter: blur(4px);
      z-index: var(--z-modal);
      display: flex;
      justify-content: center;
      align-items: flex-start;
      padding: 2rem;
      overflow-y: auto;
      animation: fadeInOverlay 0.25s ease-out;
    }
    
    @keyframes fadeInOverlay {
      from { opacity: 0; }
      to { opacity: 1; }
    }
    
    .modal-content {
      position: relative;
      width: 100%;
      max-width: 900px;
      background: linear-gradient(180deg, var(--bg-secondary) 0%, #1a1a1a 100%);
      border-radius: 12px;
      overflow: hidden;
      margin-top: 2rem;
      animation: slideUpModal 0.4s cubic-bezier(0.16, 1, 0.3, 1);
      box-shadow: 0 25px 80px rgba(0, 0, 0, 0.8);
    }
    
    @keyframes slideUpModal {
      from { 
        opacity: 0; 
        transform: translateY(60px) scale(0.95); 
      }
      to { 
        opacity: 1; 
        transform: translateY(0) scale(1); 
      }
    }
    
    .close-btn {
      position: absolute;
      top: 16px;
      right: 16px;
      z-index: 10;
      width: 40px;
      height: 40px;
      border-radius: 50%;
      background: rgba(20, 20, 20, 0.9);
      backdrop-filter: blur(4px);
      border: none;
      color: var(--text-primary);
      cursor: pointer;
      display: flex;
      align-items: center;
      justify-content: center;
      transition: all 200ms ease;
      
      &:hover { 
        background: rgba(60, 60, 60, 0.9);
        transform: scale(1.1);
      }
    }
    
    .modal-hero {
      position: relative;
      height: 450px;
      background-size: cover;
      background-position: center 20%;
      
      @media (max-width: 768px) {
        height: 300px;
      }
    }
    
    .hero-gradient {
      position: absolute;
      inset: 0;
      background: linear-gradient(
        to top, 
        var(--bg-secondary) 0%, 
        rgba(24, 24, 24, 0.8) 30%,
        rgba(24, 24, 24, 0.4) 60%,
        transparent 100%
      );
    }
    
    .hero-content {
      position: absolute;
      bottom: 35px;
      left: 48px;
      right: 48px;
      animation: fadeInContent 0.5s ease-out 0.2s both;
      
      @media (max-width: 768px) {
        left: 24px;
        right: 24px;
        bottom: 24px;
      }
    }
    
    @keyframes fadeInContent {
      from { 
        opacity: 0; 
        transform: translateY(20px); 
      }
      to { 
        opacity: 1; 
        transform: translateY(0); 
      }
    }
    
    .title {
      font-size: clamp(1.8rem, 3vw, 2.8rem);
      font-weight: 800;
      margin-bottom: 24px;
      text-shadow: 2px 4px 8px rgba(0, 0, 0, 0.6);
      letter-spacing: -0.5px;
    }
    
    .action-buttons {
      display: flex;
      gap: 12px;
      flex-wrap: wrap;
      
      .btn-play {
        padding: 10px 28px;
        font-size: 1.15rem;
        font-weight: 600;
        border-radius: 6px;
        transition: all 250ms ease;
        
        mat-icon {
          font-size: 30px;
          width: 30px;
          height: 30px;
        }
        
        &:hover {
          transform: scale(1.05);
          box-shadow: 0 8px 25px rgba(0, 0, 0, 0.4);
        }
      }
      
      .action-btn {
        width: 44px;
        height: 44px;
        border-radius: 50%;
        border: 2px solid rgba(255, 255, 255, 0.5);
        background: rgba(42, 42, 42, 0.7);
        backdrop-filter: blur(4px);
        color: var(--text-primary);
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        transition: all 200ms ease;
        
        &:hover {
          border-color: var(--text-primary);
          background: rgba(255, 255, 255, 0.15);
          transform: scale(1.1);
        }
      }
    }
    
    .modal-info {
      display: grid;
      grid-template-columns: 2fr 1fr;
      gap: 40px;
      padding: 28px 48px 52px;
      
      @media (max-width: 768px) {
        grid-template-columns: 1fr;
        gap: 24px;
        padding: 24px;
      }
    }
    
    .meta-row {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 18px;
      flex-wrap: wrap;
    }
    
    .match { 
      color: var(--success); 
      font-weight: 700;
      text-shadow: 0 0 10px rgba(70, 211, 105, 0.3);
    }
    .year { 
      color: var(--text-secondary);
      font-weight: 500;
    }
    .maturity {
      padding: 3px 8px;
      border: 1px solid rgba(255, 255, 255, 0.4);
      font-size: 0.75rem;
      font-weight: 500;
      border-radius: 4px;
    }
    .duration { 
      color: var(--text-secondary);
    }
    .quality {
      padding: 2px 6px;
      border: 1px solid rgba(255, 255, 255, 0.4);
      font-size: 0.7rem;
      font-weight: 600;
      border-radius: 4px;
      letter-spacing: 0.5px;
    }
    
    .description {
      color: var(--text-primary);
      line-height: 1.7;
      font-size: 1rem;
    }
    
    .info-right {
      p {
        margin-bottom: 12px;
        font-size: 0.9rem;
        color: var(--text-secondary);
        line-height: 1.5;
      }
      
      .label {
        color: var(--text-muted);
        margin-right: 4px;
      }
    }
  `]
})
export class VideoModalComponent {
  @Input({ required: true }) video!: Video;
  @Output() close = new EventEmitter<void>();
  @Output() play = new EventEmitter<Video>();
  @Output() addToList = new EventEmitter<Video>();
  
  @HostListener('document:keydown.escape')
  onEscapeKey(): void {
    this.close.emit();
  }
  
  onOverlayClick(event: MouseEvent): void {
    if ((event.target as HTMLElement).classList.contains('modal-overlay')) {
      this.close.emit();
    }
  }
  
  getMatchPercentage(): number {
    return Math.min(99, Math.round((this.video.rating / 10) * 100 + Math.random() * 10));
  }
  
  formatDuration(seconds: number): string {
    const hours = Math.floor(seconds / 3600);
    const minutes = Math.floor((seconds % 3600) / 60);
    return hours > 0 ? `${hours}h ${minutes}m` : `${minutes}m`;
  }
}
