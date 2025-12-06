/**
 * Home Component
 * Netflix-style browse/home page with video rows
 */
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Store } from '@ngrx/store';
import { NavbarComponent } from '@shared/components/navbar/navbar.component';
import { FooterComponent } from '@shared/components/footer/footer.component';
import { HeroBannerComponent } from '@shared/components/hero-banner/hero-banner.component';
import { VideoCarouselComponent } from '@shared/components/video-carousel/video-carousel.component';
import { VideoModalComponent } from '@shared/components/video-modal/video-modal.component';
import { Video, VideoRow, VideoProgress } from '@core/models/video.model';
import { VideoService } from '@core/services/video.service';
import { UserService } from '@core/services/user.service';
import { AuthService } from '@core/services/auth.service';
import { NotificationService } from '@core/services/notification.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [
    CommonModule, 
    NavbarComponent, 
    FooterComponent, 
    HeroBannerComponent, 
    VideoCarouselComponent,
    VideoModalComponent
  ],
  template: `
    <div class="home-page">
      <!-- Navigation Bar -->
      <app-navbar></app-navbar>
      
      <!-- Hero Banner -->
      @if (featuredVideo()) {
        <app-hero-banner 
          [video]="featuredVideo()!"
          (moreInfo)="openVideoModal($event)">
        </app-hero-banner>
      }
      
      <!-- Video Rows -->
      <div class="video-rows">
        @for (row of videoRows(); track row.id) {
          <app-video-carousel
            [title]="row.title"
            [videos]="row.videos"
            [isTop10]="row.type === 'TOP_10'"
            [showExploreAll]="true"
            (addToList)="onAddToList($event)"
            (like)="onLike($event)"
            (showDetails)="openVideoModal($event)">
          </app-video-carousel>
        }
      </div>
      
      <!-- Footer -->
      <app-footer></app-footer>
      
      <!-- Video Detail Modal -->
      @if (selectedVideo()) {
        <app-video-modal
          [video]="selectedVideo()!"
          (close)="closeVideoModal()"
          (play)="onPlay($event)"
          (addToList)="onAddToList($event)">
        </app-video-modal>
      }
    </div>
  `,
  styles: [`
    .home-page {
      background: var(--bg-primary);
      min-height: 100vh;
    }
    
    .video-rows {
      position: relative;
      margin-top: -150px;
      z-index: 1;
      padding-bottom: 50px;
      
      @media (max-width: 768px) {
        margin-top: -50px;
      }
    }
  `]
})
export class HomeComponent implements OnInit {
  private videoService = inject(VideoService);
  private userService = inject(UserService);
  private authService = inject(AuthService);
  private notification = inject(NotificationService);
  private router = inject(Router);
  
  featuredVideo = signal<Video | null>(null);
  videoRows = signal<VideoRow[]>([]);
  selectedVideo = signal<Video | null>(null);
  continueWatchingVideos = signal<Video[]>([]);
  
  ngOnInit(): void {
    this.loadBrowseData();
    this.loadContinueWatching();
  }
  
  /**
   * Load continue watching videos for the current user (Requirements: 2.1)
   * Shows videos with progress between 5% and 95%
   */
  private loadContinueWatching(): void {
    const user = this.authService.getCurrentUser();
    if (!user) return;
    
    this.videoService.getContinueWatching(user.id, 20).subscribe({
      next: (videos) => {
        // Filter videos with progress between 5% and 95% (Requirements: 2.1, 2.4)
        const filteredVideos = videos.filter(video => {
          if (!video.userProgress) return false;
          const percent = video.userProgress.percentComplete;
          return percent >= 5 && percent < 95;
        });
        
        this.continueWatchingVideos.set(filteredVideos);
        
        // Add continue watching row to the beginning if not empty (Requirements: 2.5)
        if (filteredVideos.length > 0) {
          this.addContinueWatchingRow(filteredVideos);
        }
      },
      error: () => {
        // Silently fail - continue watching is optional
      }
    });
  }
  
  /**
   * Add continue watching row to video rows
   */
  private addContinueWatchingRow(videos: Video[]): void {
    const continueWatchingRow: VideoRow = {
      id: 'continue-watching',
      title: 'Continue Watching',
      type: 'CONTINUE_WATCHING',
      videos: videos
    };
    
    // Insert at the beginning, after any existing continue watching row is removed
    const currentRows = this.videoRows().filter(row => row.type !== 'CONTINUE_WATCHING');
    this.videoRows.set([continueWatchingRow, ...currentRows]);
  }
  
  private loadBrowseData(): void {
    // Load featured video (first trending)
    this.videoService.getTrending(1).subscribe({
      next: (videos) => {
        if (videos.length > 0) {
          this.featuredVideo.set(videos[0]);
        }
      }
    });
    
    // Load video rows
    this.videoService.getBrowseRows().subscribe({
      next: (rows) => {
        // Filter out continue watching from API response (we handle it separately)
        const filteredRows = rows.filter(row => row.type !== 'CONTINUE_WATCHING');
        this.videoRows.set(filteredRows);
      },
      error: () => {
        // Use mock data if API fails
        this.videoRows.set(this.getMockRows());
      }
    });
  }
  
  openVideoModal(video: Video): void {
    this.selectedVideo.set(video);
  }
  
  closeVideoModal(): void {
    this.selectedVideo.set(null);
  }
  
  /**
   * Play video with resume support (Requirements: 2.3)
   * Passes resume position via query params for continue watching
   */
  onPlay(video: Video): void {
    if (video.userProgress && video.userProgress.progressSeconds > 0) {
      // Resume from saved position
      this.router.navigate(['/watch', video.id], {
        queryParams: { t: Math.floor(video.userProgress.progressSeconds) }
      });
    } else {
      this.router.navigate(['/watch', video.id]);
    }
  }
  
  onAddToList(video: Video): void {
    const user = this.authService.getCurrentUser();
    if (!user) return;
    
    if (video.isInWatchlist) {
      this.userService.removeFromWatchlist(user.id, video.id).subscribe({
        next: () => {
          video.isInWatchlist = false;
          this.notification.success('Removed from My List');
        }
      });
    } else {
      this.userService.addToWatchlist(user.id, video.id).subscribe({
        next: () => {
          video.isInWatchlist = true;
          this.notification.success('Added to My List');
        }
      });
    }
  }
  
  onLike(video: Video): void {
    this.notification.success('Thanks for your feedback!');
  }
  
  // Mock data for development
  private getMockRows(): VideoRow[] {
    const mockVideo = (id: number): Video => ({
      id: `video-${id}`,
      title: `Movie Title ${id}`,
      description: 'A thrilling adventure that will keep you on the edge of your seat.',
      thumbnailUrl: `https://picsum.photos/seed/${id}/400/225`,
      backdropUrl: `https://picsum.photos/seed/${id}/1920/1080`,
      releaseYear: 2024,
      duration: 7200,
      rating: 8.5,
      maturityRating: 'TV-MA',
      genres: ['Action', 'Drama', 'Thriller'],
      cast: ['Actor 1', 'Actor 2'],
      type: 'MOVIE',
      status: 'READY',
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    });
    
    return [
      { id: '1', title: 'Continue Watching', type: 'CONTINUE_WATCHING', videos: Array.from({length: 8}, (_, i) => mockVideo(i + 1)) },
      { id: '2', title: 'Trending Now', type: 'TRENDING', videos: Array.from({length: 10}, (_, i) => mockVideo(i + 10)) },
      { id: '3', title: 'Top 10 in Your Country Today', type: 'TOP_10', videos: Array.from({length: 10}, (_, i) => mockVideo(i + 20)) },
      { id: '4', title: 'New Releases', type: 'NEW_RELEASES', videos: Array.from({length: 8}, (_, i) => mockVideo(i + 30)) },
      { id: '5', title: 'Action Movies', type: 'GENRE', videos: Array.from({length: 8}, (_, i) => mockVideo(i + 40)) },
      { id: '6', title: 'Comedies', type: 'GENRE', videos: Array.from({length: 8}, (_, i) => mockVideo(i + 50)) }
    ];
  }
}
