/**
 * Movies Component
 * Browse movies with filtering and sorting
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
  selector: 'app-movies',
  standalone: true,
  imports: [CommonModule, FormsModule, MatSelectModule, MatIconModule, NavbarComponent, FooterComponent, VideoCarouselComponent],
  template: `
    <div class="movies-page">
      <app-navbar></app-navbar>
      
      <!-- Hero Banner -->
      <div class="hero-banner" [style.backgroundImage]="'url(' + featuredMovie()?.backdropUrl + ')'">
        <div class="hero-overlay"></div>
        <div class="hero-content">
          <h1>{{ featuredMovie()?.title || 'Movies' }}</h1>
          <p>{{ featuredMovie()?.description || 'Discover blockbusters and hidden gems' }}</p>
        </div>
      </div>
      
      <!-- Filters -->
      <div class="filters-bar">
        <h2>Movies</h2>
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
      </div>
      
      <app-footer></app-footer>
    </div>
  `,
  styles: [`
    .movies-page { background: var(--bg-primary); min-height: 100vh; }
    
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
  `]
})
export class MoviesComponent implements OnInit {
  private videoService = inject(VideoService);
  
  featuredMovie = signal<Video | null>(null);
  videoRows = signal<VideoRow[]>([]);
  genres = signal<Genre[]>([]);
  selectedGenre: string | null = null;
  sortBy = 'popularity';
  
  ngOnInit(): void {
    this.loadData();
  }
  
  private loadData(): void {
    this.videoService.getGenres().subscribe({
      next: (genres) => this.genres.set(genres)
    });
    
    this.videoRows.set(this.getMockRows());
    this.featuredMovie.set(this.videoRows()[0]?.videos[0] || null);
  }
  
  applyFilters(): void {
    // Apply filters logic
  }
  
  private getMockRows(): VideoRow[] {
    const mockVideo = (id: number, title: string): Video => ({
      id: `movie-${id}`,
      title,
      description: 'An epic cinematic experience.',
      thumbnailUrl: `https://picsum.photos/seed/movie${id}/400/225`,
      backdropUrl: `https://picsum.photos/seed/movie${id}/1920/1080`,
      releaseYear: 2024,
      duration: 7200,
      rating: 8.2,
      maturityRating: 'PG-13',
      genres: ['Action', 'Adventure'],
      cast: ['Star 1', 'Star 2'],
      type: 'MOVIE',
      status: 'READY',
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    });
    
    return [
      { id: '1', title: 'Blockbusters', type: 'TRENDING', videos: Array.from({length: 8}, (_, i) => mockVideo(i + 1, `Blockbuster ${i + 1}`)) },
      { id: '2', title: 'Action & Adventure', type: 'GENRE', videos: Array.from({length: 8}, (_, i) => mockVideo(i + 10, `Action Movie ${i + 1}`)) },
      { id: '3', title: 'Award Winners', type: 'GENRE', videos: Array.from({length: 8}, (_, i) => mockVideo(i + 20, `Award Winner ${i + 1}`)) },
      { id: '4', title: 'Comedies', type: 'GENRE', videos: Array.from({length: 8}, (_, i) => mockVideo(i + 30, `Comedy ${i + 1}`)) }
    ];
  }
}
