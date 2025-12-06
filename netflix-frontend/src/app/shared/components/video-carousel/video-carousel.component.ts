/**
 * Video Carousel Component
 * Netflix-style horizontal scrolling video row
 */
import { Component, Input, Output, EventEmitter, ElementRef, ViewChild, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { VideoCardComponent } from '../video-card/video-card.component';
import { Video, VideoRow } from '@core/models/video.model';

@Component({
  selector: 'app-video-carousel',
  standalone: true,
  imports: [CommonModule, MatIconModule, MatButtonModule, VideoCardComponent],
  template: `
    <div class="carousel-container" (mouseenter)="showControls.set(true)" (mouseleave)="showControls.set(false)">
      <!-- Row Title -->
      <h2 class="row-title">
        {{ title }}
        @if (showExploreAll) {
          <span class="explore-all">
            Explore All <mat-icon>chevron_right</mat-icon>
          </span>
        }
      </h2>
      
      <!-- Carousel Wrapper -->
      <div class="carousel-wrapper">
        <!-- Left Arrow -->
        @if (showControls() && canScrollLeft()) {
          <button class="carousel-btn left" (click)="scrollLeft()">
            <mat-icon>chevron_left</mat-icon>
          </button>
        }
        
        <!-- Videos Container -->
        <div class="carousel-track" #carouselTrack>
          @for (video of videos; track video.id; let i = $index) {
            <div class="carousel-item">
              <app-video-card 
                [video]="video"
                [rank]="isTop10 ? i + 1 : undefined"
                (addToList)="onAddToList($event)"
                (like)="onLike($event)"
                (showDetails)="onShowDetails($event)">
              </app-video-card>
            </div>
          }
        </div>
        
        <!-- Right Arrow -->
        @if (showControls() && canScrollRight()) {
          <button class="carousel-btn right" (click)="scrollRight()">
            <mat-icon>chevron_right</mat-icon>
          </button>
        }
      </div>
    </div>
  `,
  styles: [`
    .carousel-container {
      position: relative;
      margin-bottom: 3.5vw;
      padding: 0 4%;
      
      &:hover .carousel-btn {
        opacity: 1;
      }
    }
    
    .row-title {
      font-size: clamp(1rem, 1.5vw, 1.5rem);
      font-weight: 600;
      margin-bottom: 0.8em;
      display: flex;
      align-items: center;
      gap: 12px;
      color: var(--text-primary);
      letter-spacing: 0.3px;
      
      .explore-all {
        display: flex;
        align-items: center;
        font-size: clamp(0.7rem, 0.9vw, 0.9rem);
        color: var(--netflix-red);
        opacity: 0;
        transform: translateX(-10px);
        transition: all 300ms ease;
        cursor: pointer;
        font-weight: 500;
        
        mat-icon {
          font-size: clamp(0.9rem, 1.2vw, 1.2rem);
          width: clamp(0.9rem, 1.2vw, 1.2rem);
          height: clamp(0.9rem, 1.2vw, 1.2rem);
          transition: transform 200ms ease;
        }
        
        &:hover mat-icon {
          transform: translateX(4px);
        }
      }
      
      &:hover .explore-all {
        opacity: 1;
        transform: translateX(0);
      }
    }
    
    .carousel-wrapper {
      position: relative;
      overflow: visible;
    }
    
    .carousel-track {
      display: flex;
      gap: 6px;
      overflow-x: auto;
      overflow-y: visible;
      scroll-behavior: smooth;
      scrollbar-width: none;
      -ms-overflow-style: none;
      padding: 30px 0 50px 0;
      margin: -30px 0 -50px 0;
      
      &::-webkit-scrollbar {
        display: none;
      }
    }
    
    .carousel-item {
      flex: 0 0 calc((100% - 30px) / 6);
      min-width: 200px;
      transition: transform 300ms ease;
      
      @media (max-width: 1400px) {
        flex: 0 0 calc((100% - 24px) / 5);
      }
      
      @media (max-width: 1100px) {
        flex: 0 0 calc((100% - 18px) / 4);
      }
      
      @media (max-width: 800px) {
        flex: 0 0 calc((100% - 12px) / 3);
        min-width: 160px;
      }
      
      @media (max-width: 500px) {
        flex: 0 0 calc((100% - 6px) / 2);
        min-width: 140px;
      }
    }
    
    .carousel-btn {
      position: absolute;
      top: 50%;
      transform: translateY(-50%);
      width: 4%;
      min-width: 50px;
      height: calc(100% - 60px);
      background: linear-gradient(90deg, rgba(20, 20, 20, 0.95) 0%, rgba(20, 20, 20, 0.7) 100%);
      border: none;
      color: var(--text-primary);
      cursor: pointer;
      z-index: 10;
      display: flex;
      align-items: center;
      justify-content: center;
      opacity: 0;
      transition: all 300ms ease;
      
      mat-icon {
        font-size: 48px;
        width: 48px;
        height: 48px;
        transition: transform 200ms ease;
      }
      
      &:hover {
        background: linear-gradient(90deg, rgba(20, 20, 20, 1) 0%, rgba(20, 20, 20, 0.85) 100%);
        
        mat-icon {
          transform: scale(1.2);
        }
      }
      
      &.left {
        left: 0;
        border-radius: 0 6px 6px 0;
        background: linear-gradient(270deg, rgba(20, 20, 20, 0.95) 0%, rgba(20, 20, 20, 0.7) 100%);
        
        &:hover {
          background: linear-gradient(270deg, rgba(20, 20, 20, 1) 0%, rgba(20, 20, 20, 0.85) 100%);
        }
      }
      
      &.right {
        right: 0;
        border-radius: 6px 0 0 6px;
      }
    }
    
    @media (max-width: 768px) {
      .carousel-container {
        margin-bottom: 30px;
      }
      
      .carousel-btn {
        display: none;
      }
      
      .carousel-track {
        padding: 15px 0 30px 0;
        margin: -15px 0 -30px 0;
        gap: 8px;
      }
    }
  `]
})
export class VideoCarouselComponent {
  @Input({ required: true }) title!: string;
  @Input({ required: true }) videos!: Video[];
  @Input() isTop10 = false;
  @Input() showExploreAll = false;
  
  @Output() addToList = new EventEmitter<Video>();
  @Output() like = new EventEmitter<Video>();
  @Output() showDetails = new EventEmitter<Video>();
  
  @ViewChild('carouselTrack') carouselTrack!: ElementRef<HTMLDivElement>;
  
  showControls = signal(false);
  
  private scrollAmount = 0;
  
  canScrollLeft(): boolean {
    if (!this.carouselTrack?.nativeElement) return false;
    return this.carouselTrack.nativeElement.scrollLeft > 0;
  }
  
  canScrollRight(): boolean {
    if (!this.carouselTrack?.nativeElement) return false;
    const el = this.carouselTrack.nativeElement;
    return el.scrollLeft < el.scrollWidth - el.clientWidth - 10;
  }
  
  scrollLeft(): void {
    if (!this.carouselTrack?.nativeElement) return;
    const el = this.carouselTrack.nativeElement;
    const scrollAmount = el.clientWidth * 0.9;
    el.scrollBy({ left: -scrollAmount, behavior: 'smooth' });
  }
  
  scrollRight(): void {
    if (!this.carouselTrack?.nativeElement) return;
    const el = this.carouselTrack.nativeElement;
    const scrollAmount = el.clientWidth * 0.9;
    el.scrollBy({ left: scrollAmount, behavior: 'smooth' });
  }
  
  onAddToList(video: Video): void {
    this.addToList.emit(video);
  }
  
  onLike(video: Video): void {
    this.like.emit(video);
  }
  
  onShowDetails(video: Video): void {
    this.showDetails.emit(video);
  }
}
