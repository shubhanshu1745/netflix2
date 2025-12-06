/**
 * History Component
 * User's viewing history
 */
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { NavbarComponent } from '@shared/components/navbar/navbar.component';
import { FooterComponent } from '@shared/components/footer/footer.component';
import { WatchHistoryItem } from '@core/models/user.model';
import { UserService } from '@core/services/user.service';
import { AuthService } from '@core/services/auth.service';

@Component({
  selector: 'app-history',
  standalone: true,
  imports: [CommonModule, MatIconModule, NavbarComponent, FooterComponent],
  template: `
    <div class="history-page">
      <app-navbar></app-navbar>
      
      <div class="history-content">
        <div class="header">
          <h1>Viewing Activity</h1>
          @if (history().length > 0) {
            <button class="clear-btn" (click)="clearHistory()">
              <mat-icon>delete_outline</mat-icon>
              Clear All
            </button>
          }
        </div>
        
        @if (loading()) {
          <div class="loading"><div class="spinner"></div></div>
        } @else if (history().length > 0) {
          <div class="history-list">
            @for (item of history(); track item.id) {
              <div class="history-item">
                <img [src]="item.video?.thumbnailUrl || 'assets/placeholder.jpg'" [alt]="item.video?.title">
                <div class="item-info">
                  <h3>{{ item.video?.title }}</h3>
                  <p>{{ formatDate(item.watchedAt) }}</p>
                </div>
                <button class="remove-btn" (click)="removeItem(item)">
                  <mat-icon>close</mat-icon>
                </button>
              </div>
            }
          </div>
        } @else {
          <div class="empty-state">
            <mat-icon>history</mat-icon>
            <h2>No viewing history</h2>
            <p>Videos you watch will appear here.</p>
          </div>
        }
      </div>
      
      <app-footer></app-footer>
    </div>
  `,
  styles: [`
    .history-page { background: var(--bg-primary); min-height: 100vh; }
    .history-content { padding: calc(var(--navbar-height) + 20px) 4% 50px; max-width: 800px; margin: 0 auto; }
    
    .header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 30px;
      
      h1 { font-size: 2rem; }
      
      .clear-btn {
        display: flex;
        align-items: center;
        gap: 8px;
        background: transparent;
        border: 1px solid var(--border-color);
        color: var(--text-secondary);
        padding: 8px 16px;
        border-radius: 4px;
        cursor: pointer;
        
        &:hover { color: var(--text-primary); border-color: var(--text-primary); }
      }
    }
    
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
    
    .history-item {
      display: flex;
      align-items: center;
      gap: 16px;
      padding: 16px 0;
      border-bottom: 1px solid var(--border-color);
      
      img { width: 120px; height: 68px; object-fit: cover; border-radius: 4px; }
      
      .item-info {
        flex: 1;
        
        h3 { font-size: 1rem; margin-bottom: 4px; }
        p { color: var(--text-muted); font-size: 0.875rem; }
      }
      
      .remove-btn {
        background: transparent;
        border: none;
        color: var(--text-muted);
        cursor: pointer;
        padding: 8px;
        
        &:hover { color: var(--text-primary); }
      }
    }
    
    .empty-state {
      text-align: center;
      padding: 80px 20px;
      
      mat-icon { font-size: 64px; width: 64px; height: 64px; color: var(--text-muted); margin-bottom: 16px; }
      h2 { margin-bottom: 8px; }
      p { color: var(--text-secondary); }
    }
  `]
})
export class HistoryComponent implements OnInit {
  private userService = inject(UserService);
  private authService = inject(AuthService);
  
  history = signal<WatchHistoryItem[]>([]);
  loading = signal(true);
  
  ngOnInit(): void {
    this.loadHistory();
  }
  
  private loadHistory(): void {
    const user = this.authService.getCurrentUser();
    if (!user) return;
    
    this.userService.getWatchHistory(user.id).subscribe({
      next: (response) => {
        this.history.set(response.content);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }
  
  removeItem(item: WatchHistoryItem): void {
    this.history.update(list => list.filter(h => h.id !== item.id));
  }
  
  clearHistory(): void {
    const user = this.authService.getCurrentUser();
    if (!user) return;
    
    this.userService.clearWatchHistory(user.id).subscribe({
      next: () => this.history.set([])
    });
  }
  
  formatDate(dateStr: string): string {
    return new Date(dateStr).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  }
}
