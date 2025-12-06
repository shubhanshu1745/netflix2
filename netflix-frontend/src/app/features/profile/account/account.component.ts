/**
 * Account Component
 * User account settings page with profile management
 * 
 * Requirements: 4.1, 4.2, 4.3, 4.4, 4.5, 5.1
 */
import { Component, inject, signal, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatDialogModule, MatDialog } from '@angular/material/dialog';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatSelectModule } from '@angular/material/select';
import { NavbarComponent } from '@shared/components/navbar/navbar.component';
import { FooterComponent } from '@shared/components/footer/footer.component';
import { AuthService } from '@core/services/auth.service';
import { UserService } from '@core/services/user.service';
import { NotificationService } from '@core/services/notification.service';
import { SubscriptionStatusComponent } from '../subscription-status/subscription-status.component';

@Component({
  selector: 'app-account',
  standalone: true,
  imports: [
    CommonModule, RouterModule, FormsModule, ReactiveFormsModule,
    MatIconModule, MatDialogModule, MatSlideToggleModule, MatSelectModule,
    NavbarComponent, FooterComponent, SubscriptionStatusComponent
  ],
  template: `
    <div class="account-page">
      <app-navbar></app-navbar>
      
      <div class="account-content">
        <h1>Account</h1>
        
        <!-- Membership Section -->
        <section class="account-section">
          <h2>Membership & Billing</h2>
          <div class="section-content">
            <div class="info-row">
              <span class="label">Email</span>
              <span class="value">{{ userEmail }}</span>
            </div>
            <div class="info-row">
              <span class="label">Password</span>
              <span class="value">********</span>
              <a href="#" class="action-link">Change password</a>
            </div>
            <div class="info-row">
              <span class="label">Phone</span>
              <span class="value">Not set</span>
              <a href="#" class="action-link">Add phone number</a>
            </div>
          </div>
        </section>
        
        <!-- Subscription Status Section -->
        <section class="account-section">
          <h2>Plan Details</h2>
          <div class="section-content">
            <app-subscription-status></app-subscription-status>
          </div>
        </section>
        
        <!-- Profile Section (Requirements: 4.1, 4.2, 4.3) -->
        <section class="account-section">
          <h2>Profile & Parental Controls</h2>
          <div class="section-content">
            <div class="profile-edit-section">
              <!-- Avatar Selection -->
              <div class="avatar-section">
                <img [src]="selectedAvatar()" alt="Profile" class="current-avatar">
                <button class="change-avatar-btn" (click)="showAvatarPicker.set(!showAvatarPicker())">
                  <mat-icon>edit</mat-icon>
                  Change Avatar
                </button>
              </div>
              
              @if (showAvatarPicker()) {
                <div class="avatar-picker">
                  @for (avatar of avatarOptions; track avatar) {
                    <img 
                      [src]="avatar" 
                      [class.selected]="selectedAvatar() === avatar"
                      (click)="selectAvatar(avatar)"
                      alt="Avatar option">
                  }
                </div>
              }
              
              <!-- Profile Form -->
              <form [formGroup]="profileForm" (ngSubmit)="saveProfile()" class="profile-form">
                <div class="form-group">
                  <label>Display Name</label>
                  <input type="text" formControlName="displayName" placeholder="Enter display name">
                  @if (profileForm.get('displayName')?.invalid && profileForm.get('displayName')?.touched) {
                    <span class="error">Display name must be 2-30 characters</span>
                  }
                </div>
                
                <div class="form-group">
                  <label>Email</label>
                  <input type="email" [value]="userEmail" disabled>
                  <span class="hint">Email cannot be changed</span>
                </div>
                
                <button type="submit" class="btn-netflix btn-primary" [disabled]="profileForm.invalid || savingProfile()">
                  @if (savingProfile()) {
                    Saving...
                  } @else {
                    Save Profile
                  }
                </button>
              </form>
            </div>
          </div>
        </section>
        
        <!-- Viewing Preferences Section (Requirements: 4.4) -->
        <section class="account-section">
          <h2>Viewing Preferences</h2>
          <div class="section-content">
            <form [formGroup]="preferencesForm" class="preferences-form">
              <div class="preference-row">
                <div class="preference-info">
                  <span class="preference-label">Autoplay next episode</span>
                  <span class="preference-desc">Automatically play the next episode in a series</span>
                </div>
                <mat-slide-toggle formControlName="autoplayNext" (change)="savePreferences()"></mat-slide-toggle>
              </div>
              
              <div class="preference-row">
                <div class="preference-info">
                  <span class="preference-label">Autoplay previews</span>
                  <span class="preference-desc">Play previews while browsing</span>
                </div>
                <mat-slide-toggle formControlName="autoplayPreviews" (change)="savePreferences()"></mat-slide-toggle>
              </div>
              
              <div class="preference-row">
                <div class="preference-info">
                  <span class="preference-label">Default video quality</span>
                  <span class="preference-desc">Choose your preferred streaming quality</span>
                </div>
                <mat-select formControlName="defaultQuality" (selectionChange)="savePreferences()">
                  <mat-option value="auto">Auto</mat-option>
                  <mat-option value="1080p">1080p HD</mat-option>
                  <mat-option value="720p">720p</mat-option>
                  <mat-option value="480p">480p</mat-option>
                </mat-select>
              </div>
              
              <div class="preference-row">
                <div class="preference-info">
                  <span class="preference-label">Subtitle language</span>
                  <span class="preference-desc">Default subtitle language</span>
                </div>
                <mat-select formControlName="subtitleLanguage" (selectionChange)="savePreferences()">
                  <mat-option value="off">Off</mat-option>
                  <mat-option value="en">English</mat-option>
                  <mat-option value="es">Spanish</mat-option>
                  <mat-option value="fr">French</mat-option>
                </mat-select>
              </div>
            </form>
          </div>
        </section>
        
        <!-- Settings Section -->
        <section class="account-section">
          <h2>Settings</h2>
          <div class="section-content">
            <a href="#" class="settings-link">Playback settings</a>
            <a href="#" class="settings-link">Communication settings</a>
            <a href="#" class="settings-link">Privacy and data settings</a>
            <a routerLink="/profile/history" class="settings-link">Viewing activity</a>
          </div>
        </section>
      </div>
      
      <app-footer></app-footer>
    </div>
  `,
  styles: [`
    .account-page { background: var(--bg-primary); min-height: 100vh; }
    .account-content { padding: calc(var(--navbar-height) + 20px) 4% 50px; max-width: 1000px; margin: 0 auto; }
    h1 { font-size: 2.5rem; margin-bottom: 30px; border-bottom: 1px solid var(--border-color); padding-bottom: 20px; }
    
    .account-section {
      border-bottom: 1px solid var(--border-color);
      padding: 20px 0;
      display: grid;
      grid-template-columns: 200px 1fr;
      gap: 20px;
      
      @media (max-width: 768px) {
        grid-template-columns: 1fr;
      }
      
      h2 {
        font-size: 1rem;
        font-weight: 400;
        color: var(--text-muted);
      }
    }
    
    .info-row {
      display: flex;
      align-items: center;
      gap: 20px;
      padding: 10px 0;
      border-bottom: 1px solid var(--border-color);
      
      .label { color: var(--text-muted); min-width: 100px; }
      .value { flex: 1; }
      .action-link { color: var(--netflix-red); &:hover { text-decoration: underline; } }
    }
    
    
    .profile-row {
      display: flex;
      align-items: center;
      gap: 16px;
      cursor: pointer;
      
      img { width: 48px; height: 48px; border-radius: 4px; }
    }
    
    .settings-link {
      display: block;
      padding: 10px 0;
      color: var(--text-primary);
      border-bottom: 1px solid var(--border-color);
      
      &:hover { text-decoration: underline; }
    }
    
    .profile-edit-section {
      padding: 20px 0;
    }
    
    .avatar-section {
      display: flex;
      align-items: center;
      gap: 20px;
      margin-bottom: 20px;
      
      .current-avatar {
        width: 100px;
        height: 100px;
        border-radius: 8px;
        border: 3px solid var(--netflix-red);
      }
      
      .change-avatar-btn {
        display: flex;
        align-items: center;
        gap: 8px;
        background: transparent;
        border: 1px solid var(--border-color);
        color: var(--text-primary);
        padding: 10px 16px;
        border-radius: 4px;
        cursor: pointer;
        
        &:hover { border-color: var(--text-primary); }
      }
    }
    
    .avatar-picker {
      display: flex;
      gap: 12px;
      flex-wrap: wrap;
      margin-bottom: 20px;
      padding: 16px;
      background: var(--bg-tertiary);
      border-radius: 8px;
      
      img {
        width: 60px;
        height: 60px;
        border-radius: 4px;
        cursor: pointer;
        border: 2px solid transparent;
        transition: all 200ms ease;
        
        &:hover { transform: scale(1.1); }
        &.selected { border-color: var(--netflix-red); }
      }
    }
    
    .profile-form {
      max-width: 400px;
      
      .form-group {
        margin-bottom: 20px;
        
        label {
          display: block;
          margin-bottom: 8px;
          color: var(--text-secondary);
        }
        
        input {
          width: 100%;
          padding: 12px;
          background: var(--bg-tertiary);
          border: 1px solid var(--border-color);
          border-radius: 4px;
          color: var(--text-primary);
          
          &:focus { border-color: var(--text-primary); outline: none; }
          &:disabled { opacity: 0.6; }
        }
        
        .error { color: var(--netflix-red); font-size: 0.8rem; margin-top: 4px; display: block; }
        .hint { color: var(--text-muted); font-size: 0.8rem; margin-top: 4px; display: block; }
      }
    }
    
    .preferences-form {
      .preference-row {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 16px 0;
        border-bottom: 1px solid var(--border-color);
        
        .preference-info {
          .preference-label { display: block; font-weight: 500; }
          .preference-desc { display: block; color: var(--text-muted); font-size: 0.85rem; margin-top: 4px; }
        }
        
        mat-select {
          width: 150px;
          background: var(--bg-tertiary);
          padding: 8px 12px;
          border-radius: 4px;
        }
      }
    }
  `]
})
export class AccountComponent implements OnInit {
  private authService = inject(AuthService);
  private userService = inject(UserService);
  private notification = inject(NotificationService);
  private fb = inject(FormBuilder);
  
  // Signals for UI state
  showAvatarPicker = signal(false);
  selectedAvatar = signal('https://i.pravatar.cc/150?img=3');
  savingProfile = signal(false);
  savingPreferences = signal(false);
  
  // Avatar options
  avatarOptions = [
    'https://i.pravatar.cc/150?img=1',
    'https://i.pravatar.cc/150?img=2',
    'https://i.pravatar.cc/150?img=3',
    'https://i.pravatar.cc/150?img=4',
    'https://i.pravatar.cc/150?img=5',
    'https://i.pravatar.cc/150?img=6',
    'https://i.pravatar.cc/150?img=7',
    'https://i.pravatar.cc/150?img=8',
    'https://i.pravatar.cc/150?img=9',
    'https://i.pravatar.cc/150?img=10'
  ];
  
  // Profile form (Requirements: 4.2)
  profileForm: FormGroup = this.fb.group({
    displayName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(30)]]
  });
  
  // Preferences form (Requirements: 4.4)
  preferencesForm: FormGroup = this.fb.group({
    autoplayNext: [true],
    autoplayPreviews: [true],
    defaultQuality: ['auto'],
    subtitleLanguage: ['off']
  });
  
  get userEmail(): string {
    return this.authService.getCurrentUser()?.email || '';
  }
  
  get userName(): string {
    return this.userEmail.split('@')[0] || 'User';
  }
  
  ngOnInit(): void {
    this.loadUserProfile();
  }
  
  /**
   * Load user profile data (Requirements: 4.1)
   */
  private loadUserProfile(): void {
    const user = this.authService.getCurrentUser();
    if (!user) return;
    
    this.userService.getUserProfile(user.id).subscribe({
      next: (profile) => {
        // Use username or firstName from User model
        const displayName = profile.username || profile.firstName || this.userName;
        this.profileForm.patchValue({ displayName });
        if (profile.avatarUrl) {
          this.selectedAvatar.set(profile.avatarUrl);
        }
      },
      error: () => {
        // Use defaults if profile not found
        this.profileForm.patchValue({ displayName: this.userName });
      }
    });
  }
  
  /**
   * Select avatar (Requirements: 4.3)
   */
  selectAvatar(avatar: string): void {
    this.selectedAvatar.set(avatar);
    this.showAvatarPicker.set(false);
    this.saveProfile();
  }
  
  /**
   * Save profile changes (Requirements: 4.2, 4.5)
   */
  saveProfile(): void {
    if (this.profileForm.invalid) return;
    
    const user = this.authService.getCurrentUser();
    if (!user) return;
    
    this.savingProfile.set(true);
    
    const updates = {
      username: this.profileForm.value.displayName,
      avatarUrl: this.selectedAvatar()
    };
    
    this.userService.updateProfile(user.id, updates).subscribe({
      next: () => {
        this.savingProfile.set(false);
        this.notification.success('Profile updated successfully');
      },
      error: () => {
        this.savingProfile.set(false);
        this.notification.error('Failed to update profile. Please try again.');
      }
    });
  }
  
  /**
   * Save preferences (Requirements: 4.4)
   */
  savePreferences(): void {
    const user = this.authService.getCurrentUser();
    if (!user) return;
    
    this.savingPreferences.set(true);
    
    const preferences = this.preferencesForm.value;
    
    this.userService.updatePreferences(user.id, preferences).subscribe({
      next: () => {
        this.savingPreferences.set(false);
        this.notification.success('Preferences saved');
      },
      error: () => {
        this.savingPreferences.set(false);
        this.notification.error('Failed to save preferences');
      }
    });
  }
}
