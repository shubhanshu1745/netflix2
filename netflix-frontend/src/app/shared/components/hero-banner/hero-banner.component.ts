/**
 * Hero Banner Component
 * Netflix-style featured content banner with video preview
 */
import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { Video } from '@core/models/video.model';

@Component({
  selector: 'app-hero-banner',
  standalone: true,
  imports: [CommonModule, RouterModule, MatIconModule, MatButtonModule],
  template: `
    <div class="hero-banner" [style.backgroundImage]="'url(' + (video?.backdropUrl || video?.thumbnailUrl) + ')'">
      <!-- Gradient Overlays -->
      <div class="gradient-overlay"></div>
      <div class="bottom-gradient"></div>
      
      <!-- Content -->
      <div class="hero-content">
        <!-- Logo/Title -->
        <h1 class="hero-title">{{ video?.title }}</h1>
        
        <!-- Description -->
        <p class="hero-description">{{ truncateDescription(video?.description || '') }}</p>
        
        <!-- Action Buttons -->
        <div class="hero-actions">
          <button class="btn-netflix btn-primary btn-play" [routerLink]="['/watch', video?.id]">
            <mat-icon>play_arrow</mat-icon>
            Play
          </button>
          <button class="btn-netflix btn-secondary" (click)="onMoreInfo()">
            <mat-icon>info_outline</mat-icon>
            More Info
          </button>
        </div>
      </div>
      
      <!-- Maturity Rating Badge -->
      <div class="maturity-badge">
        <span class="rating">{{ video?.maturityRating || 'TV-MA' }}</span>
      </div>
    </div>
  `,
  styles: [`
    .hero-banner {
      position: relative;
      height: 85vh;
      min-height: 550px;
      max-height: 900px;
      background-size: cover;
      background-position: center 20%;
      background-repeat: no-repeat;
      display: flex;
      align-items: center;
      animation: fadeInBanner 1s ease-out;
    }
    
    @keyframes fadeInBanner {
      from {
        opacity: 0;
        transform: scale(1.02);
      }
      to {
        opacity: 1;
        transform: scale(1);
      }
    }
    
    .gradient-overlay {
      position: absolute;
      inset: 0;
      background: linear-gradient(
        77deg,
        rgba(0, 0, 0, 0.9) 0%,
        rgba(0, 0, 0, 0.6) 40%,
        rgba(0, 0, 0, 0.2) 70%,
        transparent 100%
      );
    }
    
    .bottom-gradient {
      position: absolute;
      bottom: 0;
      left: 0;
      right: 0;
      height: 250px;
      background: linear-gradient(
        to top,
        var(--bg-primary) 0%,
        rgba(20, 20, 20, 0.9) 30%,
        rgba(20, 20, 20, 0.5) 60%,
        transparent 100%
      );
    }
    
    .hero-content {
      position: relative;
      z-index: 1;
      padding: 0 4%;
      max-width: 650px;
      margin-top: 80px;
      animation: slideInContent 0.8s ease-out 0.3s both;
    }
    
    @keyframes slideInContent {
      from {
        opacity: 0;
        transform: translateY(30px);
      }
      to {
        opacity: 1;
        transform: translateY(0);
      }
    }
    
    .hero-title {
      font-size: clamp(2rem, 4vw, 4rem);
      font-weight: 800;
      margin-bottom: 1.2rem;
      text-shadow: 2px 4px 8px rgba(0, 0, 0, 0.7);
      letter-spacing: -0.5px;
      line-height: 1.1;
    }
    
    .hero-description {
      font-size: clamp(0.9rem, 1.3vw, 1.3rem);
      line-height: 1.6;
      color: var(--text-primary);
      margin-bottom: 1.8rem;
      text-shadow: 1px 2px 4px rgba(0, 0, 0, 0.6);
      max-width: 90%;
      
      @media (max-width: 768px) {
        display: -webkit-box;
        -webkit-line-clamp: 3;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }
    }
    
    .hero-actions {
      display: flex;
      gap: 1rem;
      flex-wrap: wrap;
      
      .btn-play {
        font-size: clamp(0.9rem, 1.3vw, 1.2rem);
        padding: 0.9rem 2.5rem;
        font-weight: 600;
        border-radius: 6px;
        transition: all 250ms ease;
        
        mat-icon {
          font-size: clamp(1.5rem, 2.2vw, 2.2rem);
          width: clamp(1.5rem, 2.2vw, 2.2rem);
          height: clamp(1.5rem, 2.2vw, 2.2rem);
        }
        
        &:hover {
          transform: scale(1.05);
          box-shadow: 0 8px 25px rgba(0, 0, 0, 0.4);
        }
      }
      
      .btn-secondary {
        font-size: clamp(0.9rem, 1.3vw, 1.2rem);
        padding: 0.9rem 2rem;
        font-weight: 600;
        border-radius: 6px;
        background: rgba(109, 109, 110, 0.8);
        backdrop-filter: blur(4px);
        transition: all 250ms ease;
        
        mat-icon {
          font-size: clamp(1.3rem, 1.8vw, 1.8rem);
          width: clamp(1.3rem, 1.8vw, 1.8rem);
          height: clamp(1.3rem, 1.8vw, 1.8rem);
        }
        
        &:hover {
          background: rgba(109, 109, 110, 0.5);
          transform: scale(1.05);
        }
      }
    }
    
    .maturity-badge {
      position: absolute;
      right: 4%;
      bottom: 38%;
      display: flex;
      align-items: center;
      animation: fadeIn 0.5s ease-out 0.8s both;
      
      .rating {
        background: rgba(51, 51, 51, 0.7);
        backdrop-filter: blur(4px);
        padding: 0.6rem 1.2rem;
        border-left: 3px solid rgba(255, 255, 255, 0.6);
        font-size: clamp(0.75rem, 1.1vw, 1.1rem);
        font-weight: 500;
        letter-spacing: 0.5px;
      }
    }
    
    @keyframes fadeIn {
      from { opacity: 0; }
      to { opacity: 1; }
    }
    
    @media (max-width: 768px) {
      .hero-banner {
        height: 70vh;
        min-height: 450px;
      }
      
      .hero-content {
        margin-top: 60px;
        max-width: 100%;
      }
      
      .maturity-badge {
        bottom: 30%;
      }
    }
  `]
})
export class HeroBannerComponent {
  @Input() video?: Video;
  @Output() moreInfo = new EventEmitter<Video>();
  
  truncateDescription(text: string, maxLength: number = 200): string {
    if (text.length <= maxLength) return text;
    return text.substring(0, maxLength).trim() + '...';
  }
  
  onMoreInfo(): void {
    if (this.video) {
      this.moreInfo.emit(this.video);
    }
  }
}
