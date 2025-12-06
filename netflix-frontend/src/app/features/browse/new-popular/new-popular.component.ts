/**
 * New & Popular Component
 * Browse new releases, coming soon, and trending content
 */
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatTabsModule } from '@angular/material/tabs';
import { NavbarComponent } from '@shared/components/navbar/navbar.component';
import { FooterComponent } from '@shared/components/footer/footer.component';
import { VideoCardComponent } from '@shared/components/video-card/video-card.component';
import { Video } from '@core/models/video.model';
import { VideoService } from '@core/services/video.service';

@Component({
  selector: 'app-new-popular',
  standalone: true,
  imports: [CommonModule, MatIconModule, MatTabsModule, NavbarComponent, FooterComponent, VideoCardComponent],
  template: `
    <div class="new-popular-page">
      <app-navbar></app-navbar>
      
      <div class="content">
        <h1>New & Popular</h1>
        
        <!-- Tabs -->
        <mat-tab-group animationDuration="200ms" (selectedTabChange)="onTabChange($event)">
          <!-- Coming Soon -->
          <mat-tab label="Coming Soon">
            <div class="tab-content">
              <div class="coming-soon-list">
                @for (video of comingSoon(); track video.id; let i = $index) {
                  <div class="coming-soon-item">
                    <div class="date-badge">
                      <span class="month">DEC</span>
                      <span class="day">{{ 15 + i }}</span>
                    </div>
                    <img [src]="video.thumbnailUrl" [alt]="video.title" class="thumbnail">
                    <div class="info">
                      <div class="release-info">
                        <mat-icon>notifications_none</mat-icon>
                        <span>Remind Me</span>
                      </div>
                      <h3>{{ video.title }}</h3>
                      <p class="description">{{ video.description }}</p>
                      <div class="genres">
                        @for (genre of video.genres; track genre) {
                          <span class="genre-tag">{{ genre }}</span>
                        }
                      </div>
                    </div>
                  </div>
                }
              </div>
            </div>
          </mat-tab>
          
          <!-- Everyone's Watching -->
          <mat-tab label="Everyone's Watching">
            <div class="tab-content">
              <div class="video-grid">
                @for (video of trending(); track video.id) {
                  <app-video-card [video]="video"></app-video-card>
                }
              </div>
            </div>
          </mat-tab>
          
          <!-- Top 10 -->
          <mat-tab label="Top 10 TV Shows">
            <div class="tab-content">
              <div class="top-10-list">
                @for (video of top10(); track video.id; let i = $index) {
                  <div class="top-10-item">
                    <span class="rank">{{ i + 1 }}</span>
                    <img [src]="video.thumbnailUrl" [alt]="video.title">
                    <div class="info">
                      <h3>{{ video.title }}</h3>
                      <p>{{ video.releaseYear }} • {{ video.maturityRating }}</p>
                    </div>
                  </div>
                }
              </div>
            </div>
          </mat-tab>
          
          <!-- Top 10 Movies -->
          <mat-tab label="Top 10 Movies">
            <div class="tab-content">
              <div class="top-10-list">
                @for (video of top10Movies(); track video.id; let i = $index) {
                  <div class="top-10-item">
                    <span class="rank">{{ i + 1 }}</span>
                    <img [src]="video.thumbnailUrl" [alt]="video.title">
                    <div class="info">
                      <h3>{{ video.title }}</h3>
                      <p>{{ video.releaseYear }} • {{ video.maturityRating }}</p>
                    </div>
                  </div>
                }
              </div>
            </div>
          </mat-tab>
        </mat-tab-group>
      </div>
      
      <app-footer></app-footer>
    </div>
  `,
  styles: [`
    .new-popular-page { background: var(--bg-primary); min-height: 100vh; }
    
    .content {
      padding: calc(var(--navbar-height) + 20px) 4% 50px;
      
      h1 { font-size: 2.5rem; margin-bottom: 30px; }
    }
    
    .tab-content { padding: 30px 0; }
    
    .video-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
      gap: 20px;
    }
    
    .coming-soon-list {
      display: flex;
      flex-direction: column;
      gap: 30px;
    }
    
    .coming-soon-item {
      display: flex;
      gap: 20px;
      align-items: flex-start;
      
      .date-badge {
        text-align: center;
        min-width: 50px;
        
        .month { display: block; font-size: 0.75rem; color: var(--text-muted); }
        .day { display: block; font-size: 2rem; font-weight: 700; }
      }
      
      .thumbnail {
        width: 200px;
        height: 113px;
        object-fit: cover;
        border-radius: 4px;
      }
      
      .info {
        flex: 1;
        
        .release-info {
          display: flex;
          align-items: center;
          gap: 8px;
          color: var(--text-muted);
          font-size: 0.875rem;
          margin-bottom: 8px;
          cursor: pointer;
          
          &:hover { color: var(--text-primary); }
        }
        
        h3 { font-size: 1.5rem; margin-bottom: 8px; }
        .description { color: var(--text-secondary); margin-bottom: 12px; }
        
        .genres {
          display: flex;
          gap: 8px;
          
          .genre-tag {
            background: var(--bg-tertiary);
            padding: 4px 12px;
            border-radius: 4px;
            font-size: 0.75rem;
          }
        }
      }
    }
    
    .top-10-list {
      display: flex;
      flex-direction: column;
      gap: 16px;
    }
    
    .top-10-item {
      display: flex;
      align-items: center;
      gap: 20px;
      padding: 16px;
      background: var(--bg-secondary);
      border-radius: 4px;
      
      .rank {
        font-family: 'Bebas Neue', sans-serif;
        font-size: 4rem;
        font-weight: 700;
        color: var(--text-muted);
        min-width: 60px;
        text-align: center;
      }
      
      img {
        width: 120px;
        height: 68px;
        object-fit: cover;
        border-radius: 4px;
      }
      
      .info {
        h3 { font-size: 1.25rem; margin-bottom: 4px; }
        p { color: var(--text-muted); font-size: 0.875rem; }
      }
    }
  `]
})
export class NewPopularComponent implements OnInit {
  private videoService = inject(VideoService);
  
  comingSoon = signal<Video[]>([]);
  trending = signal<Video[]>([]);
  top10 = signal<Video[]>([]);
  top10Movies = signal<Video[]>([]);
  
  ngOnInit(): void {
    this.loadData();
  }
  
  private loadData(): void {
    // Load mock data
    this.comingSoon.set(this.getMockVideos('coming', 5));
    this.trending.set(this.getMockVideos('trending', 12));
    this.top10.set(this.getMockVideos('top10tv', 10));
    this.top10Movies.set(this.getMockVideos('top10movie', 10));
  }
  
  onTabChange(event: any): void {
    // Handle tab change if needed
  }
  
  private getMockVideos(prefix: string, count: number): Video[] {
    return Array.from({length: count}, (_, i) => ({
      id: `${prefix}-${i}`,
      title: `${prefix === 'coming' ? 'Upcoming' : prefix === 'trending' ? 'Trending' : 'Top'} Title ${i + 1}`,
      description: 'An exciting new release that everyone is talking about.',
      thumbnailUrl: `https://picsum.photos/seed/${prefix}${i}/400/225`,
      backdropUrl: `https://picsum.photos/seed/${prefix}${i}/1920/1080`,
      releaseYear: 2024,
      duration: 7200,
      rating: 8.5 - (i * 0.1),
      maturityRating: 'TV-MA',
      genres: ['Drama', 'Thriller', 'Action'],
      cast: ['Actor 1', 'Actor 2'],
      type: prefix.includes('movie') ? 'MOVIE' : 'TV_SHOW',
      status: 'READY',
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    }));
  }
}
