/**
 * My List Component
 * User's watchlist/saved videos with backend integration
 * Requirements: 3.1, 3.2, 3.3, 3.5
 */
import { Component, OnInit, inject, signal, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { NavbarComponent } from '@shared/components/navbar/navbar.component';
import { FooterComponent } from '@shared/components/footer/footer.component';
import { VideoCardComponent } from '@shared/components/video-card/video-card.component';
import { Video } from '@core/models/video.model';
import { UserService } from '@core/services/user.service';
import { AuthService } from '@core/services/auth.service';
import { NotificationService } from '@core/services/notification.service';

@Component({
  selector: 'app-my-list',
  standalone: true,
  imports: [CommonModule, MatIconModule, NavbarComponent, FooterComponent, VideoCardComponent],
  template: `
    <div class="my-list-page">
      <app-navbar></app-navbar>
      
      <div class="my-list-content">
        <h1>My List</h1>
        
        @if (loading()) {
          <div class="loading">
            <div class="spinner"></div>
          </div>
        } @else if (error()) {
          <div class="error-state">
            <mat-icon>error_outline</mat-icon>
            <h2>Something went wrong</h2>
            <p>{{ error() }}</p>
            <button class="btn-netflix btn-primary" (click)="retry()">Try Again</button>
          </div>
        } @else if (videos().length > 0) {
          <div class="video-grid">
            @for (video of videos(); track video.id) {
              <app-video-card [video]="video" (addToList)="removeFromList($event)"></app-video-card>
            }
          </div>
          @if (loadingMore()) {
            <div class="loading-more">
              <div class="spinner"></div>
            </div>
          }
        } @else {
          <div class="empty-state">
            <mat-icon>bookmark_border</mat-icon>
            <h2>Your list is empty</h2>
            <p>Add movies and TV shows to your list to watch them later.</p>
          </div>
        }
      </div>
      
      <app-footer></app-footer>
    </div>
  `,
  styles: [`
    .my-list-page { background: var(--bg-primary); min-height: 100vh; }
    .my-list-content { padding: calc(var(--navbar-height) + 20px) 4% 50px; }
    h1 { font-size: 2.5rem; margin-bottom: 30px; }
    
    .loading {
      display: flex;
      justify-content: center;
      padding: 60px;
      
      .spinner {
        width: 40px;
        height: 40px;
        border: 3px solid var(--border-color);
        border-top-color: var(--netflix-red);
        border-radius: 50%;
        animation: spin 1s linear infinite;
      }
    }
    
    @keyframes spin { to { transform: rotate(360deg); } }
    
    .video-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
      gap: 20px;
    }
    
    .empty-state, .error-state {
      text-align: center;
      padding: 80px 20px;
      
      mat-icon {
        font-size: 80px;
        width: 80px;
        height: 80px;
        color: var(--text-muted);
        margin-bottom: 20px;
      }
      
      h2 { margin-bottom: 10px; }
      p { color: var(--text-secondary); margin-bottom: 20px; }
      
      button { margin-top: 10px; }
    }
    
    .loading-more {
      display: flex;
      justify-content: center;
      padding: 30px;
      
      .spinner {
        width: 30px;
        height: 30px;
        border: 3px solid var(--border-color);
        border-top-color: var(--netflix-red);
        border-radius: 50%;
        animation: spin 1s linear infinite;
      }
    }
  `]
})
export class MyListComponent implements OnInit {
  private userService = inject(UserService);
  private authService = inject(AuthService);
  private notification = inject(NotificationService);
  
  videos = signal<Video[]>([]);
  loading = signal(true);
  loadingMore = signal(false);
  hasMore = signal(true);
  error = signal<string | null>(null);
  
  private currentPage = 0;
  private pageSize = 20;
  
  ngOnInit(): void {
    this.loadWatchlist();
  }
  
  /**
   * Infinite scroll - load more when near bottom
   */
  @HostListener('window:scroll')
  onScroll(): void {
    if (this.loadingMore() || !this.hasMore()) return;
    
    const scrollPosition = window.innerHeight + window.scrollY;
    const threshold = document.body.offsetHeight - 500;
    
    if (scrollPosition >= threshold) {
      this.loadMore();
    }
  }
  
  /**
   * Load initial watchlist from backend (Requirements: 3.3)
   */
  private loadWatchlist(): void {
    const user = this.authService.getCurrentUser();
    if (!user) {
      this.loading.set(false);
      return;
    }
    
    this.error.set(null);
    this.userService.getWatchlist(user.id, 0, this.pageSize).subscribe({
      next: (response) => {
        this.videos.set(response.content);
        this.hasMore.set(!response.last);
        this.currentPage = 0;
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set('Failed to load your list. Please try again.');
        this.loading.set(false);
        this.notification.error('Failed to load watchlist');
      }
    });
  }
  
  /**
   * Load more videos for pagination (Requirements: 3.3)
   */
  private loadMore(): void {
    const user = this.authService.getCurrentUser();
    if (!user) return;
    
    this.loadingMore.set(true);
    const nextPage = this.currentPage + 1;
    
    this.userService.getWatchlist(user.id, nextPage, this.pageSize).subscribe({
      next: (response) => {
        this.videos.update(current => [...current, ...response.content]);
        this.hasMore.set(!response.last);
        this.currentPage = nextPage;
        this.loadingMore.set(false);
      },
      error: () => {
        this.loadingMore.set(false);
        this.notification.error('Failed to load more videos');
      }
    });
  }
  
  /**
   * Remove video from watchlist with optimistic update (Requirements: 3.2, 3.5)
   */
  removeFromList(video: Video): void {
    const user = this.authService.getCurrentUser();
    if (!user) return;
    
    // Optimistic update - remove immediately from UI
    const previousVideos = this.videos();
    this.videos.update(list => list.filter(v => v.id !== video.id));
    
    this.userService.removeFromWatchlist(user.id, video.id).subscribe({
      next: () => {
        this.notification.success('Removed from My List');
      },
      error: () => {
        // Rollback on error (Requirements: 3.5)
        this.videos.set(previousVideos);
        this.notification.error('Failed to remove from list. Please try again.');
      }
    });
  }
  
  /**
   * Retry loading on error
   */
  retry(): void {
    this.loading.set(true);
    this.loadWatchlist();
  }
}
