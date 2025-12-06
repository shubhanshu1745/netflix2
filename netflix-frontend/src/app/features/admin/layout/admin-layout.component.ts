/**
 * Admin Layout Component
 * Main layout with sidebar navigation for admin portal
 */
import { Component, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';
import { AuthService } from '@core/services/auth.service';

interface NavItem {
  icon: string;
  label: string;
  route: string;
}

@Component({
  selector: 'app-admin-layout',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, RouterModule, MatIconModule, MatTooltipModule],
  template: `
    <div class="admin-layout" [class.sidebar-collapsed]="sidebarCollapsed()">
      <aside class="sidebar">
        <div class="sidebar-header">
          <div class="logo" routerLink="/admin">
            <span class="logo-icon">N</span>
            @if (!sidebarCollapsed()) {
              <span class="logo-text">Admin</span>
            }
          </div>
          <button class="toggle-btn" (click)="toggleSidebar()">
            <mat-icon>{{ sidebarCollapsed() ? 'chevron_right' : 'chevron_left' }}</mat-icon>
          </button>
        </div>
        
        <nav class="sidebar-nav">
          @for (item of navItems; track item.route) {
            <a 
              [routerLink]="item.route" 
              routerLinkActive="active"
              class="nav-item"
              [matTooltip]="sidebarCollapsed() ? item.label : ''"
              matTooltipPosition="right">
              <mat-icon>{{ item.icon }}</mat-icon>
              @if (!sidebarCollapsed()) {
                <span>{{ item.label }}</span>
              }
            </a>
          }
        </nav>
        
        <div class="sidebar-footer">
          <a routerLink="/browse" class="nav-item" matTooltip="Back to Browse" matTooltipPosition="right">
            <mat-icon>movie</mat-icon>
            @if (!sidebarCollapsed()) {
              <span>Browse</span>
            }
          </a>
          <button class="nav-item logout-btn" (click)="logout()">
            <mat-icon>logout</mat-icon>
            @if (!sidebarCollapsed()) {
              <span>Logout</span>
            }
          </button>
        </div>
      </aside>
      
      <main class="main-content">
        <header class="top-bar">
          <div class="page-info">
            <h1 class="page-title">{{ getPageTitle() }}</h1>
          </div>
          <div class="user-info">
            <span class="user-name">{{ userName }}</span>
            <div class="avatar">
              <mat-icon>admin_panel_settings</mat-icon>
            </div>
          </div>
        </header>
        
        <div class="content-area">
          <router-outlet></router-outlet>
        </div>
      </main>
    </div>
  `,
  styles: [`
    .admin-layout {
      display: flex;
      min-height: 100vh;
      background: var(--bg-primary);
      
      &.sidebar-collapsed .sidebar {
        width: 70px;
      }
      
      &.sidebar-collapsed .main-content {
        margin-left: 70px;
      }
    }
    
    .sidebar {
      position: fixed;
      left: 0;
      top: 0;
      bottom: 0;
      width: 250px;
      background: var(--bg-secondary);
      border-right: 1px solid var(--border-color);
      display: flex;
      flex-direction: column;
      transition: width 0.3s ease;
      z-index: 100;
    }
    
    .sidebar-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 20px 16px;
      border-bottom: 1px solid var(--border-color);
    }
    
    .logo {
      display: flex;
      align-items: center;
      gap: 12px;
      cursor: pointer;
      
      .logo-icon {
        width: 36px;
        height: 36px;
        background: var(--netflix-red);
        border-radius: 4px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-weight: 700;
        font-size: 1.5rem;
      }
      
      .logo-text {
        font-size: 1.25rem;
        font-weight: 600;
        color: var(--text-primary);
      }
    }
    
    .toggle-btn {
      background: transparent;
      border: none;
      color: var(--text-muted);
      cursor: pointer;
      padding: 8px;
      border-radius: 4px;
      
      &:hover {
        background: var(--bg-tertiary);
        color: var(--text-primary);
      }
    }
    
    .sidebar-nav {
      flex: 1;
      padding: 16px 12px;
      display: flex;
      flex-direction: column;
      gap: 4px;
    }
    
    .nav-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px 16px;
      border-radius: 8px;
      color: var(--text-secondary);
      text-decoration: none;
      transition: all 0.2s ease;
      cursor: pointer;
      background: transparent;
      border: none;
      width: 100%;
      text-align: left;
      font-size: 0.9rem;
      
      mat-icon {
        font-size: 22px;
        width: 22px;
        height: 22px;
      }
      
      &:hover {
        background: var(--bg-tertiary);
        color: var(--text-primary);
      }
      
      &.active {
        background: rgba(229, 9, 20, 0.15);
        color: var(--netflix-red);
        
        mat-icon {
          color: var(--netflix-red);
        }
      }
    }
    
    .sidebar-footer {
      padding: 16px 12px;
      border-top: 1px solid var(--border-color);
      display: flex;
      flex-direction: column;
      gap: 4px;
    }
    
    .logout-btn {
      color: var(--text-muted);
      
      &:hover {
        color: var(--netflix-red);
      }
    }
    
    .main-content {
      flex: 1;
      margin-left: 250px;
      transition: margin-left 0.3s ease;
    }
    
    .top-bar {
      position: sticky;
      top: 0;
      z-index: 50;
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 16px 32px;
      background: var(--bg-primary);
      border-bottom: 1px solid var(--border-color);
    }
    
    .page-title {
      font-size: 1.5rem;
      font-weight: 600;
    }
    
    .user-info {
      display: flex;
      align-items: center;
      gap: 12px;
    }
    
    .user-name {
      color: var(--text-secondary);
      font-size: 0.9rem;
    }
    
    .avatar {
      width: 40px;
      height: 40px;
      background: var(--bg-tertiary);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      
      mat-icon {
        color: var(--netflix-red);
      }
    }
    
    .content-area {
      padding: 32px;
      min-height: calc(100vh - 80px);
    }
    
    @media (max-width: 768px) {
      .sidebar {
        width: 70px;
        
        .logo-text, .nav-item span {
          display: none;
        }
      }
      
      .main-content {
        margin-left: 70px;
      }
      
      .top-bar {
        padding: 16px;
      }
      
      .content-area {
        padding: 16px;
      }
    }
  `]
})
export class AdminLayoutComponent {
  private router = inject(Router);
  private authService = inject(AuthService);
  
  sidebarCollapsed = signal(false);
  
  navItems: NavItem[] = [
    { icon: 'dashboard', label: 'Dashboard', route: '/admin/dashboard' },
    { icon: 'movie', label: 'Videos', route: '/admin/videos' },
    { icon: 'people', label: 'Users', route: '/admin/users' },
    { icon: 'category', label: 'Categories', route: '/admin/categories' },
    { icon: 'card_membership', label: 'Subscriptions', route: '/admin/subscriptions' },
    { icon: 'videocam', label: 'Producers', route: '/admin/producers' },
    { icon: 'history', label: 'Audit Logs', route: '/admin/audit-logs' }
  ];
  
  get userName(): string {
    const user = this.authService.getCurrentUser();
    return user?.email?.split('@')[0] || 'Admin';
  }
  
  toggleSidebar(): void {
    this.sidebarCollapsed.update(v => !v);
  }
  
  getPageTitle(): string {
    const url = this.router.url;
    const segment = url.split('/').pop() || 'dashboard';
    return segment.charAt(0).toUpperCase() + segment.slice(1).replace(/-/g, ' ');
  }
  
  logout(): void {
    this.authService.logout().subscribe();
  }
}
