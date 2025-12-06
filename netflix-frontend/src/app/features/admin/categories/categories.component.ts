/**
 * Admin Categories Component
 * Manage video categories/genres
 */
import { Component, OnInit, signal, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';

interface Category {
  id: string;
  name: string;
  slug: string;
  description: string;
  videoCount: number;
  featured: boolean;
  createdAt: string;
}

@Component({
  selector: 'app-admin-categories',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, MatIconModule, MatMenuModule],
  template: `
    <div class="categories-page">
      <div class="page-header">
        <div class="header-left">
          <h1>Categories</h1>
          <span class="count">{{ categories().length }} categories</span>
        </div>
        <button class="btn-netflix btn-primary" (click)="openAddModal()">
          <mat-icon>add</mat-icon>
          Add Category
        </button>
      </div>
      
      <div class="search-box">
        <mat-icon>search</mat-icon>
        <input type="text" placeholder="Search categories..." [(ngModel)]="searchQuery">
      </div>
      
      <div class="categories-grid">
        @for (category of filteredCategories(); track category.id) {
          <div class="category-card" [class.featured]="category.featured">
            @if (category.featured) {
              <span class="featured-badge">Featured</span>
            }
            <div class="category-header">
              <h3>{{ category.name }}</h3>
              <button class="action-btn" [matMenuTriggerFor]="menu">
                <mat-icon>more_vert</mat-icon>
              </button>
              <mat-menu #menu="matMenu">
                <button mat-menu-item (click)="editCategory(category)">
                  <mat-icon>edit</mat-icon>
                  <span>Edit</span>
                </button>
                <button mat-menu-item (click)="toggleFeatured(category)">
                  <mat-icon>{{ category.featured ? 'star_border' : 'star' }}</mat-icon>
                  <span>{{ category.featured ? 'Unfeature' : 'Feature' }}</span>
                </button>
                <button mat-menu-item class="danger" (click)="deleteCategory(category)">
                  <mat-icon>delete</mat-icon>
                  <span>Delete</span>
                </button>
              </mat-menu>
            </div>
            <p class="description">{{ category.description }}</p>
            <div class="category-footer">
              <span class="video-count">
                <mat-icon>movie</mat-icon>
                {{ category.videoCount }} videos
              </span>
              <span class="slug">/{{ category.slug }}</span>
            </div>
          </div>
        }
      </div>
    </div>
  `,
  styles: [`
    .categories-page {
      display: flex;
      flex-direction: column;
      gap: 24px;
    }
    
    .page-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      h1 { font-size: 1.5rem; margin: 0; }
      .count { color: var(--text-muted); font-size: 0.875rem; margin-left: 12px; }
      .header-left { display: flex; align-items: baseline; }
    }
    
    .btn-netflix {
      display: flex;
      align-items: center;
      gap: 8px;
      
      mat-icon { font-size: 20px; width: 20px; height: 20px; }
    }
    
    .search-box {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px 16px;
      background: var(--bg-secondary);
      border: 1px solid var(--border-color);
      border-radius: 8px;
      max-width: 400px;
      
      mat-icon { color: var(--text-muted); }
      
      input {
        flex: 1;
        background: transparent;
        border: none;
        color: var(--text-primary);
        font-size: 0.9rem;
        
        &::placeholder { color: var(--text-muted); }
        &:focus { outline: none; }
      }
    }
    
    .categories-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
      gap: 20px;
    }
    
    .category-card {
      background: var(--bg-secondary);
      border-radius: 12px;
      padding: 24px;
      border: 1px solid var(--border-color);
      position: relative;
      transition: all 0.2s ease;
      
      &:hover {
        border-color: var(--text-muted);
        transform: translateY(-2px);
      }
      
      &.featured {
        border-color: var(--netflix-red);
      }
    }
    
    .featured-badge {
      position: absolute;
      top: 12px;
      right: 50px;
      background: var(--netflix-red);
      padding: 4px 10px;
      border-radius: 4px;
      font-size: 0.7rem;
      font-weight: 600;
      text-transform: uppercase;
    }
    
    .category-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 12px;
      
      h3 {
        font-size: 1.25rem;
        margin: 0;
      }
    }
    
    .action-btn {
      background: transparent;
      border: none;
      color: var(--text-muted);
      cursor: pointer;
      padding: 4px;
      border-radius: 4px;
      
      &:hover { background: var(--bg-tertiary); color: var(--text-primary); }
    }
    
    .description {
      color: var(--text-secondary);
      font-size: 0.9rem;
      margin-bottom: 16px;
      line-height: 1.5;
    }
    
    .category-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding-top: 16px;
      border-top: 1px solid var(--border-color);
    }
    
    .video-count {
      display: flex;
      align-items: center;
      gap: 6px;
      color: var(--text-muted);
      font-size: 0.875rem;
      
      mat-icon { font-size: 18px; width: 18px; height: 18px; }
    }
    
    .slug {
      color: var(--text-muted);
      font-size: 0.8rem;
      font-family: monospace;
    }
    
    .danger { color: var(--netflix-red); }
  `]
})
export class AdminCategoriesComponent implements OnInit {
  categories = signal<Category[]>([]);
  searchQuery = '';
  
  ngOnInit(): void {
    this.loadCategories();
  }
  
  private loadCategories(): void {
    const mockCategories: Category[] = [
      { id: '1', name: 'Action', slug: 'action', description: 'High-energy movies with intense sequences', videoCount: 234, featured: true, createdAt: new Date().toISOString() },
      { id: '2', name: 'Comedy', slug: 'comedy', description: 'Light-hearted entertainment and humor', videoCount: 189, featured: true, createdAt: new Date().toISOString() },
      { id: '3', name: 'Drama', slug: 'drama', description: 'Emotional and character-driven stories', videoCount: 312, featured: true, createdAt: new Date().toISOString() },
      { id: '4', name: 'Sci-Fi', slug: 'sci-fi', description: 'Futuristic and science fiction content', videoCount: 156, featured: false, createdAt: new Date().toISOString() },
      { id: '5', name: 'Horror', slug: 'horror', description: 'Scary and suspenseful content', videoCount: 98, featured: false, createdAt: new Date().toISOString() },
      { id: '6', name: 'Romance', slug: 'romance', description: 'Love stories and romantic content', videoCount: 167, featured: false, createdAt: new Date().toISOString() },
      { id: '7', name: 'Thriller', slug: 'thriller', description: 'Suspenseful and gripping narratives', videoCount: 201, featured: true, createdAt: new Date().toISOString() },
      { id: '8', name: 'Documentary', slug: 'documentary', description: 'Non-fiction and educational content', videoCount: 145, featured: false, createdAt: new Date().toISOString() }
    ];
    this.categories.set(mockCategories);
  }
  
  filteredCategories(): Category[] {
    const query = this.searchQuery.toLowerCase();
    return this.categories().filter(c => 
      c.name.toLowerCase().includes(query) || 
      c.description.toLowerCase().includes(query)
    );
  }
  
  openAddModal(): void { console.log('Open add category modal'); }
  editCategory(category: Category): void { console.log('Edit category:', category); }
  
  toggleFeatured(category: Category): void {
    this.categories.update(list => 
      list.map(c => c.id === category.id ? { ...c, featured: !c.featured } : c)
    );
  }
  
  deleteCategory(category: Category): void {
    if (confirm(`Are you sure you want to delete "${category.name}"?`)) {
      this.categories.update(list => list.filter(c => c.id !== category.id));
    }
  }
}
