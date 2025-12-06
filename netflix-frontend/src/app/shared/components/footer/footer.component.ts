/**
 * Footer Component
 * Netflix-style footer with links and social media
 */
import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-footer',
  standalone: true,
  imports: [CommonModule, RouterModule, MatIconModule],
  template: `
    <footer class="footer">
      <div class="footer-content">
        <!-- Social Links -->
        <div class="social-links">
          <a href="#" class="social-link" aria-label="Facebook">
            <mat-icon>facebook</mat-icon>
          </a>
          <a href="#" class="social-link" aria-label="Instagram">
            <mat-icon>photo_camera</mat-icon>
          </a>
          <a href="#" class="social-link" aria-label="Twitter">
            <mat-icon>alternate_email</mat-icon>
          </a>
          <a href="#" class="social-link" aria-label="YouTube">
            <mat-icon>smart_display</mat-icon>
          </a>
        </div>
        
        <!-- Footer Links -->
        <div class="footer-links">
          <div class="link-column">
            <a href="#">Audio Description</a>
            <a href="#">Investor Relations</a>
            <a href="#">Legal Notices</a>
          </div>
          <div class="link-column">
            <a href="#">Help Center</a>
            <a href="#">Jobs</a>
            <a href="#">Cookie Preferences</a>
          </div>
          <div class="link-column">
            <a href="#">Gift Cards</a>
            <a href="#">Terms of Use</a>
            <a href="#">Corporate Information</a>
          </div>
          <div class="link-column">
            <a href="#">Media Center</a>
            <a href="#">Privacy</a>
            <a href="#">Contact Us</a>
          </div>
        </div>
        
        <!-- Service Code -->
        <button class="service-code">Service Code</button>
        
        <!-- Copyright -->
        <p class="copyright">© 2024 Netflix Clone. Educational Project.</p>
      </div>
    </footer>
  `,
  styles: [`
    .footer {
      background: linear-gradient(180deg, var(--bg-primary) 0%, #0a0a0a 100%);
      padding: 80px 4% 50px;
      margin-top: 60px;
      border-top: 1px solid rgba(255, 255, 255, 0.05);
    }
    
    .footer-content {
      max-width: 1000px;
      margin: 0 auto;
    }
    
    .social-links {
      display: flex;
      gap: 28px;
      margin-bottom: 32px;
    }
    
    .social-link {
      color: var(--text-secondary);
      transition: all 250ms ease;
      display: flex;
      align-items: center;
      justify-content: center;
      
      &:hover {
        color: var(--text-primary);
        transform: translateY(-3px);
      }
      
      mat-icon {
        font-size: 26px;
        width: 26px;
        height: 26px;
      }
    }
    
    .footer-links {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 20px;
      margin-bottom: 32px;
      
      @media (max-width: 768px) {
        grid-template-columns: repeat(2, 1fr);
        gap: 16px;
      }
      
      @media (max-width: 480px) {
        grid-template-columns: 1fr;
      }
    }
    
    .link-column {
      display: flex;
      flex-direction: column;
      gap: 14px;
      
      a {
        color: var(--text-muted);
        font-size: 0.85rem;
        transition: all 200ms ease;
        position: relative;
        width: fit-content;
        
        &::after {
          content: '';
          position: absolute;
          bottom: -2px;
          left: 0;
          width: 0;
          height: 1px;
          background: var(--text-secondary);
          transition: width 200ms ease;
        }
        
        &:hover {
          color: var(--text-secondary);
          
          &::after {
            width: 100%;
          }
        }
      }
    }
    
    .service-code {
      background: transparent;
      border: 1px solid var(--text-muted);
      color: var(--text-muted);
      padding: 10px 16px;
      font-size: 0.85rem;
      cursor: pointer;
      margin-bottom: 28px;
      border-radius: 4px;
      transition: all 200ms ease;
      
      &:hover {
        color: var(--text-primary);
        border-color: var(--text-primary);
        background: rgba(255, 255, 255, 0.05);
      }
    }
    
    .copyright {
      color: var(--text-muted);
      font-size: 0.75rem;
      letter-spacing: 0.3px;
    }
  `]
})
export class FooterComponent {}
