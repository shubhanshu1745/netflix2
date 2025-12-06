/**
 * Netflix Clone - Root Application Component
 * Main container component with global loading indicator
 */
import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet } from '@angular/router';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { LoadingService } from './core/services/loading.service';
import { LoggerService } from './core/services/logger.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, MatProgressBarModule],
  template: `
    <!-- Global Loading Bar - Netflix style red progress bar -->
    @if (loadingService.loading$ | async) {
      <mat-progress-bar 
        mode="indeterminate" 
        class="global-loading-bar"
        color="warn">
      </mat-progress-bar>
    }
    
    <!-- Main Application Content -->
    <main class="app-main">
      <router-outlet></router-outlet>
    </main>
  `,
  styles: [`
    /* Global loading bar positioned at top of viewport */
    .global-loading-bar {
      position: fixed;
      top: 0;
      left: 0;
      right: 0;
      z-index: 9999;
      height: 3px;
      
      /* Netflix red color override */
      ::ng-deep {
        .mdc-linear-progress__bar-inner {
          border-color: var(--netflix-red) !important;
        }
        .mdc-linear-progress__buffer-bar {
          background-color: rgba(229, 9, 20, 0.25) !important;
        }
      }
    }
    
    /* Main content area */
    .app-main {
      min-height: 100vh;
      background-color: var(--bg-primary);
    }
  `]
})
export class AppComponent implements OnInit {
  protected loadingService = inject(LoadingService);
  private logger = inject(LoggerService);
  
  ngOnInit(): void {
    this.logger.logAppStart();
  }
}
