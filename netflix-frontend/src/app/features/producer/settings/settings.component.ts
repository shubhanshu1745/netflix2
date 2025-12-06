/**
 * Producer Settings Component
 * Producer account settings and preferences
 */
import { Component, signal, inject, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatTabsModule } from '@angular/material/tabs';
import { AuthService } from '@core/services/auth.service';

@Component({
  selector: 'app-producer-settings',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, MatIconModule, MatSlideToggleModule, MatTabsModule],
  template: `
    <div class="settings-page">
      <h1>Settings</h1>
      
      <mat-tab-group animationDuration="200ms">
        <mat-tab label="Profile">
          <div class="tab-content">
            <div class="profile-section">
              <div class="avatar-section">
                <div class="avatar">
                  <img [src]="avatarUrl()" alt="Profile">
                  <button class="edit-avatar" (click)="avatarInput.click()">
                    <mat-icon>edit</mat-icon>
                  </button>
                  <input #avatarInput type="file" accept="image/*" (change)="onAvatarChange($event)" style="display: none">
                </div>
              </div>
              
              <form [formGroup]="profileForm" (ngSubmit)="saveProfile()">
                <div class="form-row">
                  <div class="form-group">
                    <label>Display Name</label>
                    <input type="text" formControlName="displayName">
                  </div>
                  <div class="form-group">
                    <label>Company Name</label>
                    <input type="text" formControlName="companyName">
                  </div>
                </div>
                
                <div class="form-group">
                  <label>Email</label>
                  <input type="email" formControlName="email" readonly>
                </div>
                
                <div class="form-group">
                  <label>Bio</label>
                  <textarea formControlName="bio" rows="4" placeholder="Tell viewers about yourself"></textarea>
                </div>
                
                <div class="form-row">
                  <div class="form-group">
                    <label>Website</label>
                    <input type="url" formControlName="website" placeholder="https://">
                  </div>
                  <div class="form-group">
                    <label>Social Media</label>
                    <input type="text" formControlName="social" placeholder="@username">
                  </div>
                </div>
                
                <button type="submit" class="btn-netflix btn-primary" [disabled]="!profileForm.dirty">
                  Save Changes
                </button>
              </form>
            </div>
          </div>
        </mat-tab>
        
        <mat-tab label="Notifications">
          <div class="tab-content">
            <div class="settings-section">
              <h3>Email Notifications</h3>
              
              <div class="toggle-item">
                <div class="toggle-info">
                  <span class="toggle-title">New Video Approved</span>
                  <span class="toggle-desc">Get notified when your video is approved</span>
                </div>
                <mat-slide-toggle [(ngModel)]="notifications.videoApproved"></mat-slide-toggle>
              </div>
              
              <div class="toggle-item">
                <div class="toggle-info">
                  <span class="toggle-title">Video Rejected</span>
                  <span class="toggle-desc">Get notified when your video is rejected</span>
                </div>
                <mat-slide-toggle [(ngModel)]="notifications.videoRejected"></mat-slide-toggle>
              </div>
              
              <div class="toggle-item">
                <div class="toggle-info">
                  <span class="toggle-title">Weekly Analytics</span>
                  <span class="toggle-desc">Receive weekly performance reports</span>
                </div>
                <mat-slide-toggle [(ngModel)]="notifications.weeklyAnalytics"></mat-slide-toggle>
              </div>
              
              <div class="toggle-item">
                <div class="toggle-info">
                  <span class="toggle-title">Monthly Payouts</span>
                  <span class="toggle-desc">Get notified about monthly earnings</span>
                </div>
                <mat-slide-toggle [(ngModel)]="notifications.monthlyPayouts"></mat-slide-toggle>
              </div>
              
              <div class="toggle-item">
                <div class="toggle-info">
                  <span class="toggle-title">Platform Updates</span>
                  <span class="toggle-desc">News and feature announcements</span>
                </div>
                <mat-slide-toggle [(ngModel)]="notifications.platformUpdates"></mat-slide-toggle>
              </div>
            </div>
          </div>
        </mat-tab>
        
        <mat-tab label="Payout">
          <div class="tab-content">
            <div class="settings-section">
              <h3>Payout Information</h3>
              
              <div class="payout-summary">
                <div class="summary-card">
                  <span class="label">Current Balance</span>
                  <span class="value">$4,250.00</span>
                </div>
                <div class="summary-card">
                  <span class="label">Next Payout</span>
                  <span class="value">Dec 15, 2024</span>
                </div>
                <div class="summary-card">
                  <span class="label">This Month</span>
                  <span class="value">$1,890.00</span>
                </div>
              </div>
              
              <form [formGroup]="payoutForm" (ngSubmit)="savePayoutInfo()">
                <div class="form-group">
                  <label>Payout Method</label>
                  <select formControlName="method">
                    <option value="bank">Bank Transfer</option>
                    <option value="paypal">PayPal</option>
                    <option value="stripe">Stripe</option>
                  </select>
                </div>
                
                <div class="form-group">
                  <label>Account Holder Name</label>
                  <input type="text" formControlName="accountName">
                </div>
                
                <div class="form-row">
                  <div class="form-group">
                    <label>Account Number</label>
                    <input type="text" formControlName="accountNumber" placeholder="****1234">
                  </div>
                  <div class="form-group">
                    <label>Routing Number</label>
                    <input type="text" formControlName="routingNumber" placeholder="****5678">
                  </div>
                </div>
                
                <button type="submit" class="btn-netflix btn-primary" [disabled]="!payoutForm.dirty">
                  Update Payout Info
                </button>
              </form>
            </div>
          </div>
        </mat-tab>
        
        <mat-tab label="Security">
          <div class="tab-content">
            <div class="settings-section">
              <h3>Security Settings</h3>
              
              <div class="security-item">
                <div class="security-info">
                  <mat-icon>lock</mat-icon>
                  <div>
                    <span class="security-title">Change Password</span>
                    <span class="security-desc">Update your account password</span>
                  </div>
                </div>
                <button class="btn-netflix btn-secondary">Change</button>
              </div>
              
              <div class="security-item">
                <div class="security-info">
                  <mat-icon>security</mat-icon>
                  <div>
                    <span class="security-title">Two-Factor Authentication</span>
                    <span class="security-desc">Add an extra layer of security</span>
                  </div>
                </div>
                <button class="btn-netflix btn-secondary">Enable</button>
              </div>
              
              <div class="security-item">
                <div class="security-info">
                  <mat-icon>devices</mat-icon>
                  <div>
                    <span class="security-title">Active Sessions</span>
                    <span class="security-desc">Manage your active sessions</span>
                  </div>
                </div>
                <button class="btn-netflix btn-secondary">View</button>
              </div>
              
              <div class="danger-zone">
                <h4>Danger Zone</h4>
                <div class="security-item danger">
                  <div class="security-info">
                    <mat-icon>delete_forever</mat-icon>
                    <div>
                      <span class="security-title">Delete Account</span>
                      <span class="security-desc">Permanently delete your producer account</span>
                    </div>
                  </div>
                  <button class="btn-netflix btn-danger">Delete</button>
                </div>
              </div>
            </div>
          </div>
        </mat-tab>
      </mat-tab-group>
    </div>
  `,
  styles: [`
    .settings-page {
      max-width: 900px;
      
      h1 { font-size: 1.5rem; margin-bottom: 24px; }
    }
    
    .tab-content {
      padding: 32px 0;
    }
    
    .profile-section {
      display: flex;
      flex-direction: column;
      gap: 32px;
    }
    
    .avatar-section {
      display: flex;
      justify-content: center;
    }
    
    .avatar {
      position: relative;
      width: 120px;
      height: 120px;
      
      img {
        width: 100%;
        height: 100%;
        border-radius: 50%;
        object-fit: cover;
        border: 3px solid var(--netflix-red);
      }
      
      .edit-avatar {
        position: absolute;
        bottom: 0;
        right: 0;
        width: 36px;
        height: 36px;
        border-radius: 50%;
        background: var(--netflix-red);
        border: none;
        color: white;
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        
        mat-icon { font-size: 18px; width: 18px; height: 18px; }
      }
    }
    
    .settings-section {
      h3 { font-size: 1.125rem; margin-bottom: 24px; }
    }
    
    .form-group {
      margin-bottom: 20px;
      
      label {
        display: block;
        font-size: 0.875rem;
        color: var(--text-secondary);
        margin-bottom: 8px;
      }
      
      input, textarea, select {
        width: 100%;
        padding: 12px 16px;
        background: var(--bg-secondary);
        border: 1px solid var(--border-color);
        border-radius: 8px;
        color: var(--text-primary);
        font-size: 0.95rem;
        
        &:focus { outline: none; border-color: var(--netflix-red); }
        &::placeholder { color: var(--text-muted); }
        &:read-only { opacity: 0.6; cursor: not-allowed; }
      }
      
      textarea { resize: vertical; min-height: 100px; }
    }
    
    .form-row {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 16px;
      
      @media (max-width: 600px) { grid-template-columns: 1fr; }
    }
    
    .toggle-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 16px 0;
      border-bottom: 1px solid var(--border-color);
      
      &:last-child { border-bottom: none; }
    }
    
    .toggle-info {
      .toggle-title { display: block; font-weight: 500; margin-bottom: 4px; }
      .toggle-desc { display: block; font-size: 0.8rem; color: var(--text-muted); }
    }
    
    .payout-summary {
      display: grid;
      grid-template-columns: repeat(3, 1fr);
      gap: 16px;
      margin-bottom: 32px;
      
      @media (max-width: 600px) { grid-template-columns: 1fr; }
    }
    
    .summary-card {
      background: var(--bg-secondary);
      padding: 20px;
      border-radius: 12px;
      border: 1px solid var(--border-color);
      text-align: center;
      
      .label { display: block; font-size: 0.8rem; color: var(--text-muted); margin-bottom: 8px; }
      .value { display: block; font-size: 1.5rem; font-weight: 700; }
    }
    
    .security-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 20px;
      background: var(--bg-secondary);
      border-radius: 12px;
      margin-bottom: 12px;
      border: 1px solid var(--border-color);
    }
    
    .security-info {
      display: flex;
      gap: 16px;
      align-items: center;
      
      mat-icon { font-size: 24px; width: 24px; height: 24px; color: var(--text-muted); }
      
      .security-title { display: block; font-weight: 500; margin-bottom: 4px; }
      .security-desc { display: block; font-size: 0.8rem; color: var(--text-muted); }
    }
    
    .btn-secondary {
      background: var(--bg-tertiary);
      border: 1px solid var(--border-color);
      color: var(--text-primary);
      padding: 10px 20px;
      border-radius: 4px;
      cursor: pointer;
      
      &:hover { background: var(--bg-card); }
    }
    
    .danger-zone {
      margin-top: 40px;
      padding-top: 24px;
      border-top: 1px solid var(--border-color);
      
      h4 { color: var(--netflix-red); margin-bottom: 16px; }
      
      .security-item.danger {
        border-color: rgba(229, 9, 20, 0.3);
        background: rgba(229, 9, 20, 0.05);
        
        mat-icon { color: var(--netflix-red); }
      }
    }
    
    .btn-danger {
      background: transparent;
      border: 1px solid var(--netflix-red);
      color: var(--netflix-red);
      padding: 10px 20px;
      border-radius: 4px;
      cursor: pointer;
      
      &:hover { background: var(--netflix-red); color: white; }
    }
    
    .btn-primary[disabled] {
      opacity: 0.5;
      cursor: not-allowed;
    }
  `]
})
export class ProducerSettingsComponent {
  private fb = new FormBuilder();
  private authService = inject(AuthService);
  
  avatarUrl = signal('https://i.pravatar.cc/150?img=12');
  
  profileForm = this.fb.group({
    displayName: ['Producer Name', Validators.required],
    companyName: ['Studio Productions'],
    email: [{ value: this.authService.getCurrentUser()?.email || 'producer@example.com', disabled: true }],
    bio: [''],
    website: [''],
    social: ['']
  });
  
  payoutForm = this.fb.group({
    method: ['bank'],
    accountName: [''],
    accountNumber: [''],
    routingNumber: ['']
  });
  
  notifications = {
    videoApproved: true,
    videoRejected: true,
    weeklyAnalytics: true,
    monthlyPayouts: true,
    platformUpdates: false
  };
  
  onAvatarChange(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      const reader = new FileReader();
      reader.onload = (e) => {
        this.avatarUrl.set(e.target?.result as string);
      };
      reader.readAsDataURL(input.files[0]);
    }
  }
  
  saveProfile(): void {
    console.log('Saving profile...', this.profileForm.value);
    this.profileForm.markAsPristine();
  }
  
  savePayoutInfo(): void {
    console.log('Saving payout info...', this.payoutForm.value);
    this.payoutForm.markAsPristine();
  }
}
