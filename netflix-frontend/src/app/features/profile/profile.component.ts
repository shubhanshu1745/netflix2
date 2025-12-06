/**
 * Profile Component
 * User profile selection page
 */
import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { AuthService } from '@core/services/auth.service';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, RouterModule, MatIconModule],
  template: `
    <div class="profile-page">
      <div class="profile-container">
        <h1>Who's watching?</h1>
        
        <div class="profiles-grid">
          <!-- Main Profile -->
          <div class="profile-card" (click)="selectProfile('main')">
            <img src="https://i.pravatar.cc/150?img=3" alt="Profile">
            <span class="profile-name">{{ userName }}</span>
          </div>
          
          <!-- Kids Profile -->
          <div class="profile-card" (click)="selectProfile('kids')">
            <img src="https://i.pravatar.cc/150?img=10" alt="Kids">
            <span class="profile-name">Kids</span>
          </div>
          
          <!-- Add Profile -->
          <div class="profile-card add-profile" routerLink="/profile/account">
            <div class="add-icon">
              <mat-icon>add</mat-icon>
            </div>
            <span class="profile-name">Add Profile</span>
          </div>
        </div>
        
        <button class="manage-btn" routerLink="/profile/account">Manage Profiles</button>
      </div>
    </div>
  `,
  styles: [`
    .profile-page {
      min-height: 100vh;
      background: var(--bg-primary);
      display: flex;
      align-items: center;
      justify-content: center;
    }
    
    .profile-container {
      text-align: center;
      padding: 20px;
    }
    
    h1 {
      font-size: 3.5rem;
      font-weight: 400;
      margin-bottom: 40px;
      
      @media (max-width: 768px) {
        font-size: 2rem;
      }
    }
    
    .profiles-grid {
      display: flex;
      justify-content: center;
      gap: 30px;
      flex-wrap: wrap;
      margin-bottom: 40px;
    }
    
    .profile-card {
      cursor: pointer;
      text-align: center;
      
      img {
        width: 140px;
        height: 140px;
        border-radius: 4px;
        border: 2px solid transparent;
        transition: border-color 0.2s;
        
        @media (max-width: 768px) {
          width: 100px;
          height: 100px;
        }
      }
      
      &:hover img {
        border-color: var(--text-primary);
      }
      
      .profile-name {
        display: block;
        margin-top: 10px;
        color: var(--text-muted);
        font-size: 1rem;
      }
      
      &:hover .profile-name {
        color: var(--text-primary);
      }
      
      &.add-profile {
        .add-icon {
          width: 140px;
          height: 140px;
          border-radius: 4px;
          background: var(--bg-tertiary);
          display: flex;
          align-items: center;
          justify-content: center;
          
          mat-icon {
            font-size: 60px;
            width: 60px;
            height: 60px;
            color: var(--text-muted);
          }
          
          @media (max-width: 768px) {
            width: 100px;
            height: 100px;
            
            mat-icon {
              font-size: 40px;
              width: 40px;
              height: 40px;
            }
          }
        }
        
        &:hover .add-icon {
          background: var(--bg-card);
        }
      }
    }
    
    .manage-btn {
      background: transparent;
      border: 1px solid var(--text-muted);
      color: var(--text-muted);
      padding: 10px 24px;
      font-size: 1rem;
      cursor: pointer;
      letter-spacing: 2px;
      
      &:hover {
        color: var(--text-primary);
        border-color: var(--text-primary);
      }
    }
  `]
})
export class ProfileComponent {
  private router = inject(Router);
  private authService = inject(AuthService);
  
  get userName(): string {
    const user = this.authService.getCurrentUser();
    return user?.email?.split('@')[0] || 'User';
  }
  
  selectProfile(profile: string): void {
    // Store selected profile and navigate to browse
    localStorage.setItem('selectedProfile', profile);
    this.router.navigate(['/browse']);
  }
}
