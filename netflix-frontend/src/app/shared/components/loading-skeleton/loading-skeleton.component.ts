/**
 * Loading Skeleton Component
 * Displays skeleton loading placeholders
 */
import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-loading-skeleton',
  standalone: true,
  imports: [CommonModule],
  template: `
    @switch (type) {
      @case ('card') {
        <div class="skeleton-card">
          <div class="skeleton skeleton-image"></div>
          <div class="skeleton skeleton-title"></div>
          <div class="skeleton skeleton-text"></div>
        </div>
      }
      @case ('row') {
        <div class="skeleton-row">
          <div class="skeleton skeleton-heading"></div>
          <div class="skeleton-cards">
            @for (i of [1,2,3,4,5,6]; track i) {
              <div class="skeleton skeleton-card-item"></div>
            }
          </div>
        </div>
      }
      @case ('banner') {
        <div class="skeleton skeleton-banner"></div>
      }
      @default {
        <div class="skeleton" [style.width]="width" [style.height]="height"></div>
      }
    }
  `,
  styles: [`
    .skeleton {
      background: linear-gradient(
        90deg, 
        var(--bg-tertiary) 0%, 
        var(--bg-card) 20%, 
        rgba(60, 60, 60, 0.8) 40%, 
        var(--bg-card) 60%, 
        var(--bg-tertiary) 100%
      );
      background-size: 400% 100%;
      animation: shimmer 2s ease-in-out infinite;
      border-radius: 6px;
    }
    
    @keyframes shimmer {
      0% { background-position: 100% 0; }
      100% { background-position: -100% 0; }
    }
    
    .skeleton-card {
      animation: fadeInSkeleton 0.3s ease-out;
      
      .skeleton-image { 
        aspect-ratio: 16/9; 
        margin-bottom: 12px;
        border-radius: 6px;
      }
      .skeleton-title { 
        height: 20px; 
        width: 80%; 
        margin-bottom: 10px;
        border-radius: 4px;
      }
      .skeleton-text { 
        height: 14px; 
        width: 60%;
        border-radius: 4px;
      }
    }
    
    @keyframes fadeInSkeleton {
      from { opacity: 0; }
      to { opacity: 1; }
    }
    
    .skeleton-row {
      padding: 0 4%;
      margin-bottom: 50px;
      animation: fadeInSkeleton 0.4s ease-out;
      
      .skeleton-heading { 
        height: 28px; 
        width: 220px; 
        margin-bottom: 20px;
        border-radius: 4px;
      }
      
      .skeleton-cards {
        display: flex;
        gap: 10px;
        overflow: hidden;
      }
      
      .skeleton-card-item {
        flex: 0 0 calc((100% - 50px) / 6);
        aspect-ratio: 16/9;
        min-width: 200px;
        border-radius: 6px;
        animation-delay: calc(var(--i, 0) * 0.1s);
        
        &:nth-child(1) { --i: 0; }
        &:nth-child(2) { --i: 1; }
        &:nth-child(3) { --i: 2; }
        &:nth-child(4) { --i: 3; }
        &:nth-child(5) { --i: 4; }
        &:nth-child(6) { --i: 5; }
      }
    }
    
    .skeleton-banner {
      height: 85vh;
      min-height: 550px;
      border-radius: 0;
      position: relative;
      overflow: hidden;
      
      &::after {
        content: '';
        position: absolute;
        bottom: 0;
        left: 0;
        right: 0;
        height: 200px;
        background: linear-gradient(to top, var(--bg-primary) 0%, transparent 100%);
      }
    }
    
    @media (max-width: 768px) {
      .skeleton-row {
        margin-bottom: 35px;
        
        .skeleton-card-item {
          flex: 0 0 calc((100% - 16px) / 3);
          min-width: 140px;
        }
      }
      
      .skeleton-banner {
        height: 70vh;
        min-height: 400px;
      }
    }
  `]
})
export class LoadingSkeletonComponent {
  @Input() type: 'card' | 'row' | 'banner' | 'custom' = 'custom';
  @Input() width = '100%';
  @Input() height = '20px';
}
