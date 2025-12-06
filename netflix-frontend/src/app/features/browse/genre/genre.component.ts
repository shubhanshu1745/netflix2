/**
 * Genre Component
 * Browse videos by genre
 */
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { NavbarComponent } from '@shared/components/navbar/navbar.component';
import { FooterComponent } from '@shared/components/footer/footer.component';
import { VideoCardComponent } from '@shared/components/video-card/video-card.component';
import { Video, Genre } from '@core/models/video.model';
import { VideoService } from '@core/services/video.service';

@Component({
  selector: 'app-genre',
  standalone: true,
  imports: [CommonModule, NavbarComponent, FooterComponent, VideoCardComponent],
  template: `
    <div class="genre-page">
      <app-navbar></app-navbar>
      
      <div class="genre-content">
        <h1 class="genre-title">{{ genreName() }}</h1>
        
        <div class="video-grid">
          @for (video of videos(); track video.id) {
            <app-video-card [video]="video"></app-video-card>
          }
        </div>
        
        @if (loading()) {
          <div class="loading-spinner">
            <div class="spinner"></div>
          </div>
        }
      </div>
      
      <app-footer></app-footer>
    </div>
  `,
  styles: [`
    .genre-page {
      background: var(--bg-primary);
      min-height: 100vh;
    }
    
    .genre-content {
      padding: calc(var(--navbar-height) + 20px) 4% 50px;
    }
    
    .genre-title {
      font-size: 2.5rem;
      margin-bottom: 30px;
    }
    
    .video-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
      gap: 20px;
    }
    
    .loading-spinner {
      display: flex;
      justify-content: center;
      padding: 40px;
      
      .spinner {
        width: 40px;
        height: 40px;
        border: 3px solid var(--border-color);
        border-top-color: var(--netflix-red);
        border-radius: 50%;
        animation: spin 1s linear infinite;
      }
    }
    
    @keyframes spin {
      to { transform: rotate(360deg); }
    }
  `]
})
export class GenreComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private videoService = inject(VideoService);
  
  genreName = signal('');
  videos = signal<Video[]>([]);
  loading = signal(false);
  
  ngOnInit(): void {
    this.route.params.subscribe(params => {
      const genreId = params['id'];
      this.loadGenreVideos(genreId);
    });
  }
  
  private loadGenreVideos(genreId: string): void {
    this.loading.set(true);
    this.videoService.getVideosByGenre(genreId).subscribe({
      next: (response) => {
        this.videos.set(response.content);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }
}
