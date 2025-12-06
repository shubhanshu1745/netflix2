/**
 * TV Shows Component
 * Browse TV shows with filtering and genres
 */
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatSelectModule } from '@angular/material/select';
import { MatIconModule } from '@angular/material/icon';
import { NavbarComponent } from '@shared/components/navbar/navbar.component';
import { FooterComponent } from '@shared/components/footer/footer.component';
import { VideoCarouselComponent } from '@shared/components/video-carousel/video-carousel.component';
import { Video, Genre, VideoRow } from '@core/models/video.model';
import { VideoService } from '@core/services/video.service';

@Component({
  selector: 'app-tv-shows',
  standalone: true,
  imports: [CommonModule, FormsModule, MatSelectModule, MatIconModule, NavbarComponent, FooterComponent, VideoCarouselComponent],
  template: `
    <div class="tv-shows-page">
      <app-navbar></app-navbar>
      
      <!-- Hero Banner -->
      <div class="hero-banner" [style.backgroundImage]="'url(' + featuredShow()?.backdropUrl + ')'">
        <div class="hero-overlay"></div>
        <div class="hero-content">
          <h1>{{ featuredShow()?.title || 'TV Shows' }}</h1>
          <p>{{ featuredShow()?.description || 'Explore our collection of TV shows' }}</p>
        </div>
      </div>
      
      <!-- Filters -->
      <div class="filters-bar">
        <h2>TV Shows</h2>
        <div class="filter-controls">
          <mat-select [(ngModel)]="selectedGenre" (selectionChange)="applyFilters()" placeholder="Genres">
            <mat-option [value]="null">All Genres</mat-option>
            @for (genre of genres(); track genre.id) {
              <mat-option [value]="genre.id">{{ genre.name }}</mat-option>
            }
          </mat-select>
          <mat-select [(ngModel)]="sortBy" (selectionChange)="applyFilters()" placeholder="Sort By">
            <mat-option value="popularity">Popularity</mat-option>
            <mat-option value="releaseYear">Year</mat-option>
            <mat-option value="rating">Rating</mat-option>
            <mat-option value="title">A-Z</mat-option>
          </mat-select>
        </div>
      </div>
      
      <!-- Video Rows -->
      <div class="content">
        @for (row of videoRows(); track row.id) {
          <app-video-carousel [title]="row.title" [videos]="row.videos"></app-video-carousel>
        }
        
        @if (loading()) {
          <div class="loading"><div class="spinner"></div></div>
        }
      </div>
      
      <app-footer></app-footer>
    </div>
  `,
  styles: [`
    .tv-shows-page { background: var(--bg-primary); min-height: 100vh; }
    
    .hero-banner {
      height: 60vh;
      background-size: cover;
      background-position: center;
      position: relative;
      display: flex;
      align-items: flex-end;
    }
    
    .hero-overlay {
      position: absolute;
      inset: 0;
      background: linear-gradient(to top, var(--bg-primary) 0%, transparent 50%);
    }
    
    .hero-content {
      position: relative;
      padding: 0 4% 60px;
      max-width: 600px;
      
      h1 { font-size: 3rem; margin-bottom: 10px; }
      p { color: var(--text-secondary); font-size: 1.1rem; }
    }
    
    .filters-bar {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 20px 4%;
      
      h2 { font-size: 1.5rem; }
      
      .filter-controls {
        display: flex;
        gap: 16px;
        
        mat-select { width: 150px; }
      }
    }
    
    .content { padding: 0 0 50px; }
    
    .loading {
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
    
    @keyframes spin { to { transform: rotate(360deg); } }
  `]
})
export class TvShowsComponent implements OnInit {
  private videoService = inject(VideoService);
  
  featuredShow = signal<Video | null>(null);
  videoRows = signal<VideoRow[]>([]);
  genres = signal<Genre[]>([]);
  loading = signal(false);
  selectedGenre: string | null = null;
  sortBy = 'popularity';
  
  ngOnInit(): void {
    this.loadData();
  }
  
  private loadData(): void {
    this.loading.set(true);
    
    // Load genres
    this.videoService.getGenres().subscribe({
      next: (genres) => this.genres.set(genres)
    });
    
    // Load TV show rows (mock data for now)
    this.videoRows.set(this.getMockRows());
    this.featuredShow.set(this.videoRows()[0]?.videos[0] || null);
    this.loading.set(false);
  }
  
  applyFilters(): void {
    this.loading.set(true);
    // Apply filters logic
    setTimeout(() => this.loading.set(false), 500);
  }
  
  private getMockRows(): VideoRow[] {
    const mockVideo = (id: number, title: string): Video => ({
      id: `tv-${id}`,
      title,
      description: 'An exciting TV series with compelling characters.',
      thumbnailUrl: `https://picsum.photos/seed/tv${id}/400/225`,
      backdropUrl: `https://picsum.photos/seed/tv${id}/1920/1080`,
      releaseYear: 2024,
      duration: 3600,
      rating: 8.5,
      maturityRating: 'TV-MA',
      genres: ['Drama', 'Thriller'],
      cast: ['Actor 1', 'Actor 2'],
      type: 'TV_SHOW',
      status: 'READY',
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    });
    
    return [
      { id: '1', title: 'Popular TV Shows', type: 'TRENDING', videos: Array.from({length: 8}, (_, i) => mockVideo(i + 1, `Popular Show ${i + 1}`)) },
      { id: '2', title: 'Critically Acclaimed', type: 'GENRE', videos: Array.from({length: 8}, (_, i) => mockVideo(i + 10, `Acclaimed Show ${i + 1}`)) },
      { id: '3', title: 'Binge-Worthy', type: 'GENRE', videos: Array.from({length: 8}, (_, i) => mockVideo(i + 20, `Binge Show ${i + 1}`)) },
      { id: '4', title: 'New Releases', type: 'NEW_RELEASES', videos: Array.from({length: 8}, (_, i) => mockVideo(i + 30, `New Show ${i + 1}`)) }
    ];
  }
}
