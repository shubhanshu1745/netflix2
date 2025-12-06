/**
 * Not Found Component
 * 404 error page with Netflix styling
 */
import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';

@Component({
  selector: 'app-not-found',
  standalone: true,
  imports: [CommonModule, RouterModule, MatButtonModule],
  template: `
    <div class="not-found-container">
      <div class="content">
        <h1 class="error-code">Lost your way?</h1>
        <p class="error-message">
          Sorry, we can't find that page. You'll find lots to explore on the home page.
        </p>
        <a routerLink="/browse" class="btn-netflix btn-primary">
          Netflix Home
        </a>
        <p class="error-code-small">Error Code: <strong>NSES-404</strong></p>
      </div>
    </div>
  `,
  styles: [`
    .not-found-container {
      min-height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
      background: linear-gradient(rgba(0,0,0,0.8), rgba(20,20,20,1));
      background-size: cover;
      background-position: center;
      text-align: center;
      padding: 20px;
    }
    
    .content {
      max-width: 600px;
    }
    
    .error-code {
      font-size: 3rem;
      font-weight: 500;
      margin-bottom: 1.5rem;
      
      @media (max-width: 768px) {
        font-size: 2rem;
      }
    }
    
    .error-message {
      font-size: 1.5rem;
      color: var(--text-primary);
      margin-bottom: 2rem;
      line-height: 1.4;
      
      @media (max-width: 768px) {
        font-size: 1.1rem;
      }
    }
    
    .btn-netflix {
      font-size: 1.2rem;
      padding: 12px 32px;
      margin-bottom: 2rem;
    }
    
    .error-code-small {
      color: var(--text-muted);
      font-size: 1.5rem;
      
      strong {
        color: var(--text-secondary);
      }
    }
  `]
})
export class NotFoundComponent {}
