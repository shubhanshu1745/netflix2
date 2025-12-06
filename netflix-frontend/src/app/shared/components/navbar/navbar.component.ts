/**
 * Navbar Component
 * Netflix-style navigation bar with scroll effects and search
 */
import { Component, OnInit, OnDestroy, inject, HostListener, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatButtonModule } from '@angular/material/button';
import { MatDividerModule } from '@angular/material/divider';
import { Store } from '@ngrx/store';
import { Subject, takeUntil, debounceTime, distinctUntilChanged } from 'rxjs';
import { selectCurrentUser } from '@core/store/auth/auth.selectors';
import * as AuthActions from '@core/store/auth/auth.actions';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule, MatIconModule, MatMenuModule, MatButtonModule, MatDividerModule],
  template: `
    <nav class="navbar" [class.scrolled]="isScrolled()">
      <div class="navbar-left">
        <!-- Netflix Logo -->
        <a routerLink="/browse" class="logo">
          <span class="logo-text">NETFLIX</span>
        </a>
        
        <!-- Navigation Links (Desktop) -->
        <ul class="nav-links hide-mobile">
          <li><a routerLink="/browse" routerLinkActive="active" [routerLinkActiveOptions]="{exact: true}">Home</a></li>
          <li><a routerLink="/browse/tv-shows" routerLinkActive="active">TV Shows</a></li>
          <li><a routerLink="/browse/movies" routerLinkActive="active">Movies</a></li>
          <li><a routerLink="/browse/new" routerLinkActive="active">New & Popular</a></li>
          <li><a routerLink="/my-list" routerLinkActive="active">My List</a></li>
        </ul>
      </div>
      
      <div class="navbar-right">
        <!-- Search -->
        <div class="search-container" [class.expanded]="searchExpanded()">
          @if (searchExpanded()) {
            <input 
              type="text" 
              class="search-input"
              placeholder="Titles, people, genres"
              [(ngModel)]="searchQuery"
              (input)="onSearchInput()"
              (blur)="onSearchBlur()"
              #searchInput>
          }
          <button class="icon-btn" (click)="toggleSearch()">
            <mat-icon>search</mat-icon>
          </button>
        </div>
        
        <!-- Notifications -->
        <button class="icon-btn hide-mobile" [matMenuTriggerFor]="notificationMenu">
          <mat-icon>notifications</mat-icon>
        </button>
        <mat-menu #notificationMenu="matMenu" class="notification-menu">
          <div class="menu-header">Notifications</div>
          <div class="empty-state">No new notifications</div>
        </mat-menu>
        
        <!-- User Profile -->
        <div class="profile-menu" [matMenuTriggerFor]="profileMenu">
          <img [src]="userAvatar" alt="Profile" class="profile-avatar">
          <mat-icon class="caret">arrow_drop_down</mat-icon>
        </div>
        <mat-menu #profileMenu="matMenu" class="profile-dropdown">
          @if (currentUser$ | async; as user) {
            <div class="menu-header">{{ user.email }}</div>
          }
          <button mat-menu-item routerLink="/profile">
            <mat-icon>person</mat-icon>
            <span>Manage Profiles</span>
          </button>
          <button mat-menu-item routerLink="/profile/account">
            <mat-icon>account_circle</mat-icon>
            <span>Account</span>
          </button>
          <button mat-menu-item routerLink="/subscription">
            <mat-icon>card_membership</mat-icon>
            <span>Subscription</span>
          </button>
          <mat-divider></mat-divider>
          <button mat-menu-item (click)="logout()">
            <mat-icon>logout</mat-icon>
            <span>Sign out</span>
          </button>
        </mat-menu>
      </div>
    </nav>
  `,
  styles: [`
    .navbar {
      position: fixed;
      top: 0;
      left: 0;
      right: 0;
      height: var(--navbar-height);
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 0 4%;
      z-index: var(--z-fixed);
      background: linear-gradient(180deg, rgba(0,0,0,0.7) 10%, transparent);
      transition: background-color var(--transition-normal);
      
      &.scrolled {
        background: var(--bg-primary);
      }
    }
    
    .navbar-left, .navbar-right {
      display: flex;
      align-items: center;
      gap: 20px;
    }
    
    .logo {
      margin-right: 25px;
    }
    
    .logo-text {
      font-family: 'Bebas Neue', sans-serif;
      font-size: 1.8rem;
      font-weight: 700;
      color: var(--netflix-red);
      letter-spacing: 2px;
    }
    
    .nav-links {
      display: flex;
      list-style: none;
      gap: 20px;
      
      a {
        color: var(--text-secondary);
        font-size: 0.875rem;
        transition: color var(--transition-fast);
        
        &:hover, &.active {
          color: var(--text-primary);
        }
      }
    }
    
    .search-container {
      display: flex;
      align-items: center;
      background: transparent;
      border: 1px solid transparent;
      transition: all var(--transition-normal);
      
      &.expanded {
        background: rgba(0, 0, 0, 0.75);
        border-color: var(--text-primary);
        padding-left: 10px;
      }
    }
    
    .search-input {
      width: 200px;
      background: transparent;
      border: none;
      color: var(--text-primary);
      font-size: 0.875rem;
      outline: none;
      
      &::placeholder {
        color: var(--text-muted);
      }
    }
    
    .icon-btn {
      background: transparent;
      border: none;
      color: var(--text-primary);
      cursor: pointer;
      padding: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      
      &:hover {
        color: var(--text-secondary);
      }
    }
    
    .profile-menu {
      display: flex;
      align-items: center;
      cursor: pointer;
      gap: 5px;
    }
    
    .profile-avatar {
      width: 32px;
      height: 32px;
      border-radius: 4px;
      object-fit: cover;
    }
    
    .caret {
      transition: transform var(--transition-fast);
    }
    
    .profile-menu:hover .caret {
      transform: rotate(180deg);
    }
    
    .menu-header {
      padding: 12px 16px;
      font-size: 0.875rem;
      color: var(--text-secondary);
      border-bottom: 1px solid var(--border-color);
    }
    
    .empty-state {
      padding: 20px;
      text-align: center;
      color: var(--text-muted);
      font-size: 0.875rem;
    }
    
    @media (max-width: 768px) {
      .hide-mobile { display: none !important; }
      .navbar { padding: 0 3%; }
      .logo-text { font-size: 1.4rem; }
    }
  `]
})
export class NavbarComponent implements OnInit, OnDestroy {
  private store = inject(Store);
  private router = inject(Router);
  private destroy$ = new Subject<void>();
  private searchSubject = new Subject<string>();
  
  // Signals for reactive state
  isScrolled = signal(false);
  searchExpanded = signal(false);
  searchQuery = '';
  userAvatar = 'https://i.pravatar.cc/150?img=3';
  
  currentUser$ = this.store.select(selectCurrentUser);
  
  @HostListener('window:scroll')
  onScroll(): void {
    this.isScrolled.set(window.scrollY > 50);
  }
  
  ngOnInit(): void {
    // Debounced search
    this.searchSubject.pipe(
      debounceTime(400),
      distinctUntilChanged(),
      takeUntil(this.destroy$)
    ).subscribe(query => {
      if (query.trim()) {
        this.router.navigate(['/search'], { queryParams: { q: query } });
      }
    });
  }
  
  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }
  
  toggleSearch(): void {
    this.searchExpanded.update(v => !v);
  }
  
  onSearchInput(): void {
    this.searchSubject.next(this.searchQuery);
  }
  
  onSearchBlur(): void {
    if (!this.searchQuery) {
      this.searchExpanded.set(false);
    }
  }
  
  logout(): void {
    this.store.dispatch(AuthActions.logout());
  }
}
