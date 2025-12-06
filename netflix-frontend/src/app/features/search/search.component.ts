/**
 * Search Component
 * Netflix-style search page with filters
 */
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatSelectModule } from '@angular/material/select';
import { NavbarComponent } from '@shared/components/navbar/navbar.component';
import { FooterComponent } from '@shared/components/footer/footer.component';
import { VideoCardComponent } from '@shared/components/video-card/video-card.component';
import { Video, VideoSearchFilters, Genre } from '@core/models/video.model';
import { VideoService } from '@core/services/video.service';
import { debounceTime, distinctUntilChanged, Subject } from 'rxjs';

@Component({
  selector: 'app-search',
  standalone: true,
  imports: [CommonModule, FormsModule, MatIconModule, MatSelectModule, NavbarComponent, FooterComponent, VideoCardComponent],
  template: `
    <div class="search-page">
      <app-navbar></app-navbar>
      
      <div class="search-content">
        <!-- Search Header -->
        <div class="search-header">
          <div class="search-input-container">
            <mat-icon>search</mat-icon>
            <input 
              type="text" 
              class="search-input"
              placeholder="Search for movies, TV shows, genres..."
              [(ngModel)]="searchQuery"
              (ngModelChange)="onSearchChange($event)">
            @if (searchQuery) {
              <button class="clear-btn" (click)="clearSearch()">
                <mat-icon>close</mat-icon>
              </button>
            }
          </div>
          
          <!-- Filters -->
          <div class="filters">
            <mat-select placeholder="Genre" [(ngModel)]="selectedGenre" (selectionChange)="applyFilters()">
              <mat-option [value]="null">All Genres</mat-option>
              @for (genre of genres(); track genre.id) {
                <mat-option [value]="genre.id">{{ genre.name }}</mat-option>
              }
            </mat-select>
            
            <mat-select placeholder="Type" [(ngModel)]="selectedType" (selectionChange)="applyFilters()">
              <mat-option [value]="null">All Types</mat-option>
              <mat-option value="MOVIE">Movies</mat-option>
              <mat-option value="TV_SHOW">TV Shows</mat-option>
              <mat-option value="DOCUMENTARY">Documentaries</mat-option>
            </mat-select>
            
            <mat-select placeholder="Sort By" [(ngModel)]="sortBy" (selectionChange)="applyFilters()">
              <mat-option value="relevance">Relevance</mat-option>
              <mat-option value="title">Title</mat-option>
              <mat-option value="releaseYear">Year</mat-option>
              <mat-option value="rating">Rating</mat-option>
            </mat-select>
          </div>
        </div>
        
        <!-- Results -->
        @if (loading()) {
          <div class="loading">
            <div class="spinner"></div>
            <p>Searching...</p>
          </div>
        } @else if (results().length > 0) {
          <div class="results-header">
            <p>{{ results().length }} results for "{{ searchQuery }}"</p>
          </div>
          <div class="results-grid">
            @for (video of results(); track video.id) {
              <app-video-card [video]="video"></app-video-card>
            }
          </div>
        } @else if (searchQuery && !loading()) {
          <div class="no-results">
            <mat-icon>search_off</mat-icon>
            <h2>No results found</h2>
            <p>Try different keywords or remove search filters</p>
          </div>
        } @else {
          <div class="search-suggestions">
            <h2>Popular Searches</h2>
            <div class="suggestion-tags">
              @for (tag of popularSearches; track tag) {
                <button class="tag" (click)="searchFor(tag)">{{ tag }}</button>
              }
            </div>
          </div>
        }
      </div>
      
      <app-footer></app-footer>
    </div>
  `,
  styles: [`
    .search-page {
      background: var(--bg-primary);
      min-height: 100vh;
    }
    
    .search-content {
      padding: calc(var(--navbar-height) + 20px) 4% 50px;
    }
    
    .search-header {
      margin-bottom: 30px;
    }
    
    .search-input-container {
      display: flex;
      align-items: center;
      background: var(--bg-tertiary);
      border-radius: 4px;
      padding: 12px 16px;
      margin-bottom: 20px;
      
      mat-icon { color: var(--text-muted); margin-right: 12px; }
      
      .search-input {
        flex: 1;
        background: transparent;
        border: none;
        color: var(--text-primary);
        font-size: 1.25rem;
        outline: none;
        
        &::placeholder { color: var(--text-muted); }
      }
      
      .clear-btn {
        background: transparent;
        border: none;
        color: var(--text-muted);
        cursor: pointer;
        padding: 4px;
        
        &:hover { color: var(--text-primary); }
      }
    }
    
    .filters {
      display: flex;
      gap: 16px;
      flex-wrap: wrap;
      
      mat-select {
        width: 150px;
        background: var(--bg-tertiary);
        border-radius: 4px;
      }
    }
    
    .loading {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 60px;
      
      .spinner {
        width: 40px;
        height: 40px;
        border: 3px solid var(--border-color);
        border-top-color: var(--netflix-red);
        border-radius: 50%;
        animation: spin 1s linear infinite;
        margin-bottom: 16px;
      }
    }
    
    @keyframes spin { to { transform: rotate(360deg); } }
    
    .results-header {
      margin-bottom: 20px;
      color: var(--text-secondary);
    }
    
    .results-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
      gap: 20px;
    }
    
    .no-results {
      text-align: center;
      padding: 60px;
      
      mat-icon {
        font-size: 64px;
        width: 64px;
        height: 64px;
        color: var(--text-muted);
        margin-bottom: 16px;
      }
      
      h2 { margin-bottom: 8px; }
      p { color: var(--text-secondary); }
    }
    
    .search-suggestions {
      h2 { margin-bottom: 20px; }
      
      .suggestion-tags {
        display: flex;
        flex-wrap: wrap;
        gap: 12px;
      }
      
      .tag {
        background: var(--bg-tertiary);
        border: 1px solid var(--border-color);
        border-radius: 20px;
        padding: 8px 20px;
        color: var(--text-primary);
        cursor: pointer;
        transition: all var(--transition-fast);
        
        &:hover {
          background: var(--bg-card);
          border-color: var(--text-primary);
        }
      }
    }
  `]
})
export class SearchComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private videoService = inject(VideoService);
  private searchSubject = new Subject<string>();
  
  searchQuery = '';
  selectedGenre: string | null = null;
  selectedType: string | null = null;
  sortBy = 'relevance';
  
  results = signal<Video[]>([]);
  genres = signal<Genre[]>([]);
  loading = signal(false);
  
  popularSearches = ['Action', 'Comedy', 'Drama', 'Thriller', 'Sci-Fi', 'Romance', 'Horror', 'Documentary'];
  
  ngOnInit(): void {
    // Get query from URL
    this.route.queryParams.subscribe(params => {
      if (params['q']) {
        this.searchQuery = params['q'];
        this.performSearch();
      }
    });
    
    // Load genres
    this.videoService.getGenres().subscribe({
      next: (genres) => this.genres.set(genres)
    });
    
    // Debounced search
    this.searchSubject.pipe(
      debounceTime(400),
      distinctUntilChanged()
    ).subscribe(query => {
      if (query.trim()) this.performSearch();
      else this.results.set([]);
    });
  }
  
  onSearchChange(query: string): void {
    this.searchSubject.next(query);
  }
  
  searchFor(query: string): void {
    this.searchQuery = query;
    this.performSearch();
  }
  
  clearSearch(): void {
    this.searchQuery = '';
    this.results.set([]);
  }
  
  applyFilters(): void {
    if (this.searchQuery) this.performSearch();
  }
  
  private performSearch(): void {
    this.loading.set(true);
    
    const filters: VideoSearchFilters = {
      query: this.searchQuery,
      genres: this.selectedGenre ? [this.selectedGenre] : undefined,
      type: this.selectedType as any,
      sortBy: this.sortBy as any
    };
    
    this.videoService.searchVideos(filters).subscribe({
      next: (response) => {
        this.results.set(response.content);
        this.loading.set(false);
      },
      error: () => {
        this.results.set([]);
        this.loading.set(false);
      }
    });
  }
}
