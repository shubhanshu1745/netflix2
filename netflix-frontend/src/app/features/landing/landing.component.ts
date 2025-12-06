/**
 * Landing Component
 * Netflix-style landing page for non-authenticated users
 */
import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule, MatIconModule],
  template: `
    <div class="landing-page">
      <!-- Hero Section -->
      <section class="hero-section">
        <div class="hero-overlay"></div>
        
        <!-- Header -->
        <header class="landing-header">
          <span class="logo">NETFLIX</span>
          <a routerLink="/auth/login" class="btn-netflix btn-primary btn-signin">Sign In</a>
        </header>
        
        <!-- Hero Content -->
        <div class="hero-content">
          <h1>Unlimited movies, TV shows, and more</h1>
          <p class="subtitle">Watch anywhere. Cancel anytime.</p>
          <p class="cta-text">Ready to watch? Enter your email to create or restart your membership.</p>
          
          <form class="email-form" (ngSubmit)="onGetStarted()">
            <input 
              type="email" 
              class="email-input" 
              placeholder="Email address"
              [(ngModel)]="email"
              name="email"
              required>
            <button type="submit" class="btn-netflix btn-primary btn-get-started">
              Get Started <mat-icon>chevron_right</mat-icon>
            </button>
          </form>
        </div>
      </section>
      
      <!-- Divider -->
      <div class="section-divider"></div>
      
      <!-- Feature 1: TV -->
      <section class="feature-section">
        <div class="feature-content">
          <div class="feature-text">
            <h2>Enjoy on your TV</h2>
            <p>Watch on Smart TVs, Playstation, Xbox, Chromecast, Apple TV, Blu-ray players, and more.</p>
          </div>
          <div class="feature-image">
            <img src="https://assets.nflxext.com/ffe/siteui/acquisition/ourStory/fuji/desktop/tv.png" alt="TV">
            <div class="video-container">
              <video autoplay muted loop playsinline>
                <source src="https://assets.nflxext.com/ffe/siteui/acquisition/ourStory/fuji/desktop/video-tv-0819.m4v" type="video/mp4">
              </video>
            </div>
          </div>
        </div>
      </section>
      
      <div class="section-divider"></div>
      
      <!-- Feature 2: Download -->
      <section class="feature-section reverse">
        <div class="feature-content">
          <div class="feature-text">
            <h2>Download your shows to watch offline</h2>
            <p>Save your favorites easily and always have something to watch.</p>
          </div>
          <div class="feature-image">
            <img src="https://assets.nflxext.com/ffe/siteui/acquisition/ourStory/fuji/desktop/mobile-0819.jpg" alt="Mobile">
            <div class="download-card">
              <img src="https://assets.nflxext.com/ffe/siteui/acquisition/ourStory/fuji/desktop/boxshot.png" alt="Stranger Things">
              <div class="download-info">
                <span class="title">Stranger Things</span>
                <span class="status">Downloading...</span>
              </div>
              <div class="download-icon"></div>
            </div>
          </div>
        </div>
      </section>
      
      <div class="section-divider"></div>
      
      <!-- Feature 3: Watch Everywhere -->
      <section class="feature-section">
        <div class="feature-content">
          <div class="feature-text">
            <h2>Watch everywhere</h2>
            <p>Stream unlimited movies and TV shows on your phone, tablet, laptop, and TV.</p>
          </div>
          <div class="feature-image">
            <img src="https://assets.nflxext.com/ffe/siteui/acquisition/ourStory/fuji/desktop/device-pile.png" alt="Devices">
            <div class="video-container devices">
              <video autoplay muted loop playsinline>
                <source src="https://assets.nflxext.com/ffe/siteui/acquisition/ourStory/fuji/desktop/video-devices.m4v" type="video/mp4">
              </video>
            </div>
          </div>
        </div>
      </section>
      
      <div class="section-divider"></div>
      
      <!-- Feature 4: Kids -->
      <section class="feature-section reverse">
        <div class="feature-content">
          <div class="feature-text">
            <h2>Create profiles for kids</h2>
            <p>Send kids on adventures with their favorite characters in a space made just for them—free with your membership.</p>
          </div>
          <div class="feature-image">
            <img src="https://picsum.photos/seed/kids-profiles/640/480" alt="Kids">
          </div>
        </div>
      </section>
      
      <div class="section-divider"></div>
      
      <!-- FAQ Section -->
      <section class="faq-section">
        <h2>Frequently Asked Questions</h2>
        
        @for (faq of faqs; track faq.question) {
          <div class="faq-item" (click)="toggleFaq(faq)">
            <div class="faq-question">
              <span>{{ faq.question }}</span>
              <mat-icon>{{ faq.open ? 'close' : 'add' }}</mat-icon>
            </div>
            @if (faq.open) {
              <div class="faq-answer">{{ faq.answer }}</div>
            }
          </div>
        }
        
        <p class="cta-text">Ready to watch? Enter your email to create or restart your membership.</p>
        <form class="email-form" (ngSubmit)="onGetStarted()">
          <input type="email" class="email-input" placeholder="Email address" [(ngModel)]="email" name="email2">
          <button type="submit" class="btn-netflix btn-primary btn-get-started">
            Get Started <mat-icon>chevron_right</mat-icon>
          </button>
        </form>
      </section>
      
      <!-- Footer -->
      <footer class="landing-footer">
        <p>Questions? Call 1-844-505-2993</p>
        <div class="footer-links">
          <a href="#">FAQ</a>
          <a href="#">Help Center</a>
          <a href="#">Account</a>
          <a href="#">Media Center</a>
          <a href="#">Investor Relations</a>
          <a href="#">Jobs</a>
          <a href="#">Ways to Watch</a>
          <a href="#">Terms of Use</a>
          <a href="#">Privacy</a>
          <a href="#">Cookie Preferences</a>
          <a href="#">Corporate Information</a>
          <a href="#">Contact Us</a>
          <a href="#">Speed Test</a>
          <a href="#">Legal Notices</a>
          <a href="#">Only on Netflix</a>
        </div>
        <p class="copyright">Netflix Clone - Educational Project</p>
      </footer>
    </div>
  `,
  styles: [`
    .landing-page {
      background: var(--bg-primary);
      overflow-x: hidden;
    }
    
    /* Hero Section */
    .hero-section {
      position: relative;
      min-height: 100vh;
      background: 
        linear-gradient(to bottom, rgba(0,0,0,0.7) 0%, rgba(0,0,0,0.4) 50%, rgba(20,20,20,1) 100%),
        url('https://assets.nflxext.com/ffe/siteui/vlv3/fc164b4b-f085-44ee-bb7f-ec7df8539eff/d23a1608-7d90-4da1-93d6-bae2fe60a69b/US-en-20230814-popsignuptwoweeks-perspective_alpha_website_large.jpg') center/cover no-repeat;
      display: flex;
      flex-direction: column;
    }
    
    .hero-overlay {
      position: absolute;
      inset: 0;
      background: rgba(0, 0, 0, 0.4);
      background-image: linear-gradient(to top, rgba(0, 0, 0, 0.9) 0, rgba(0, 0, 0, 0) 60%, rgba(0, 0, 0, 0.7) 100%);
    }
    
    .landing-header {
      position: relative;
      z-index: 1;
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 24px 4%;
      animation: fadeInDown 0.6s ease-out;
    }
    
    @keyframes fadeInDown {
      from {
        opacity: 0;
        transform: translateY(-20px);
      }
      to {
        opacity: 1;
        transform: translateY(0);
      }
    }
    
    .logo {
      font-family: 'Bebas Neue', Impact, sans-serif;
      font-size: clamp(2rem, 4vw, 3rem);
      color: var(--netflix-red);
      letter-spacing: 3px;
      text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.5);
    }
    
    .btn-signin {
      padding: 10px 24px;
      font-size: 0.95rem;
      font-weight: 600;
      border-radius: 6px;
      transition: all 250ms ease;
      
      &:hover {
        transform: scale(1.05);
        box-shadow: 0 4px 15px rgba(229, 9, 20, 0.4);
      }
    }
    
    .hero-content {
      position: relative;
      z-index: 1;
      flex: 1;
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;
      text-align: center;
      padding: 0 20px;
      max-width: 950px;
      margin: 0 auto;
      animation: fadeInUp 0.8s ease-out 0.2s both;
      
      h1 {
        font-size: clamp(2rem, 5vw, 3.5rem);
        font-weight: 800;
        margin-bottom: 1.2rem;
        text-shadow: 2px 4px 8px rgba(0, 0, 0, 0.6);
        letter-spacing: -0.5px;
      }
      
      .subtitle {
        font-size: clamp(1.1rem, 2vw, 1.75rem);
        color: var(--text-primary);
        margin-bottom: 1.2rem;
        font-weight: 500;
      }
      
      .cta-text {
        font-size: clamp(1rem, 1.5vw, 1.3rem);
        color: var(--text-primary);
        margin-bottom: 1.8rem;
      }
    }
    
    @keyframes fadeInUp {
      from {
        opacity: 0;
        transform: translateY(30px);
      }
      to {
        opacity: 1;
        transform: translateY(0);
      }
    }
    
    .email-form {
      display: flex;
      gap: 12px;
      width: 100%;
      max-width: 650px;
      
      @media (max-width: 768px) {
        flex-direction: column;
        gap: 16px;
      }
    }
    
    .email-input {
      flex: 1;
      padding: 18px 24px;
      font-size: 1rem;
      border: 1px solid rgba(255, 255, 255, 0.3);
      border-radius: 6px;
      background: rgba(22, 22, 22, 0.8);
      backdrop-filter: blur(4px);
      color: var(--text-primary);
      transition: all 250ms ease;
      
      &::placeholder {
        color: var(--text-muted);
      }
      
      &:focus {
        outline: none;
        border-color: var(--text-primary);
        background: rgba(22, 22, 22, 0.95);
        box-shadow: 0 0 0 3px rgba(255, 255, 255, 0.1);
      }
    }
    
    .btn-get-started {
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 18px 36px;
      font-size: clamp(1rem, 1.8vw, 1.6rem);
      font-weight: 600;
      white-space: nowrap;
      border-radius: 6px;
      transition: all 250ms ease;
      
      mat-icon {
        transition: transform 200ms ease;
      }
      
      &:hover {
        transform: scale(1.03);
        box-shadow: 0 8px 25px rgba(229, 9, 20, 0.4);
        
        mat-icon {
          transform: translateX(4px);
        }
      }
      
      @media (max-width: 768px) {
        justify-content: center;
        padding: 14px 28px;
      }
    }
    
    /* Section Divider */
    .section-divider {
      height: 8px;
      background: linear-gradient(90deg, #1a1a1a 0%, #2a2a2a 50%, #1a1a1a 100%);
    }
    
    /* Feature Sections */
    .feature-section {
      padding: 80px 4%;
      
      &.reverse .feature-content {
        flex-direction: row-reverse;
      }
    }
    
    .feature-content {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 60px;
      max-width: 1200px;
      margin: 0 auto;
      
      @media (max-width: 768px) {
        flex-direction: column !important;
        text-align: center;
        gap: 40px;
      }
    }
    
    .feature-text {
      flex: 1;
      
      h2 {
        font-size: clamp(1.8rem, 4vw, 3.2rem);
        font-weight: 800;
        margin-bottom: 1.2rem;
        letter-spacing: -0.5px;
      }
      
      p {
        font-size: clamp(1.1rem, 2vw, 1.6rem);
        color: var(--text-primary);
        line-height: 1.5;
      }
    }
    
    .feature-image {
      flex: 1;
      position: relative;
      
      img {
        width: 100%;
        position: relative;
        z-index: 2;
      }
      
      .video-container {
        position: absolute;
        top: 21%;
        left: 13%;
        width: 73%;
        height: 54%;
        z-index: 1;
        
        video {
          width: 100%;
          height: 100%;
          object-fit: contain;
        }
        
        &.devices {
          top: 8%;
          left: 19%;
          width: 63%;
          height: 47%;
        }
      }
      
      .download-card {
        position: absolute;
        bottom: 8%;
        left: 50%;
        transform: translateX(-50%);
        display: flex;
        align-items: center;
        gap: 16px;
        background: var(--bg-primary);
        border: 2px solid var(--border-color);
        border-radius: 14px;
        padding: 10px 16px;
        min-width: 320px;
        box-shadow: 0 10px 30px rgba(0, 0, 0, 0.5);
        animation: bounceIn 0.6s ease-out;
        
        img {
          width: 55px;
          height: auto;
          border-radius: 4px;
        }
        
        .download-info {
          flex: 1;
          
          .title {
            display: block;
            font-weight: 600;
            font-size: 1rem;
          }
          
          .status {
            color: #0071eb;
            font-size: 0.85rem;
          }
        }
        
        .download-icon {
          width: 52px;
          height: 52px;
          background: url('https://assets.nflxext.com/ffe/siteui/acquisition/ourStory/fuji/desktop/download-icon.gif') center/contain no-repeat;
        }
      }
    }
    
    @keyframes bounceIn {
      0% { transform: translateX(-50%) scale(0.9); opacity: 0; }
      60% { transform: translateX(-50%) scale(1.02); }
      100% { transform: translateX(-50%) scale(1); opacity: 1; }
    }
    
    /* FAQ Section */
    .faq-section {
      padding: 80px 4%;
      text-align: center;
      
      h2 {
        font-size: clamp(1.8rem, 4vw, 3.2rem);
        font-weight: 800;
        margin-bottom: 2.5rem;
        letter-spacing: -0.5px;
      }
    }
    
    .faq-item {
      max-width: 850px;
      margin: 0 auto 10px;
      background: var(--bg-tertiary);
      cursor: pointer;
      border-radius: 6px;
      overflow: hidden;
      transition: all 200ms ease;
      
      &:hover {
        background: #3a3a3a;
      }
      
      .faq-question {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 26px 28px;
        font-size: clamp(1.1rem, 2vw, 1.5rem);
        font-weight: 500;
        
        mat-icon {
          transition: transform 200ms ease;
        }
      }
      
      .faq-answer {
        padding: 28px;
        border-top: 2px solid var(--bg-primary);
        text-align: left;
        font-size: clamp(1rem, 1.8vw, 1.4rem);
        color: var(--text-primary);
        line-height: 1.6;
        animation: expandIn 0.3s ease-out;
      }
    }
    
    @keyframes expandIn {
      from {
        opacity: 0;
        max-height: 0;
      }
      to {
        opacity: 1;
        max-height: 500px;
      }
    }
    
    /* Footer */
    .landing-footer {
      padding: 80px 4% 50px;
      background: linear-gradient(180deg, rgba(0, 0, 0, 0.75) 0%, rgba(0, 0, 0, 0.9) 100%);
      
      p {
        color: var(--text-muted);
        margin-bottom: 32px;
      }
    }
    
    .footer-links {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 18px;
      margin-bottom: 36px;
      
      @media (max-width: 768px) {
        grid-template-columns: repeat(2, 1fr);
      }
      
      @media (max-width: 480px) {
        grid-template-columns: 1fr;
      }
      
      a {
        color: var(--text-muted);
        font-size: 0.9rem;
        transition: all 200ms ease;
        
        &:hover {
          color: var(--text-secondary);
          text-decoration: underline;
        }
      }
    }
    
    .copyright {
      font-size: 0.9rem;
      color: var(--text-muted);
    }
  `]
})
export class LandingComponent {
  email = '';
  
  faqs = [
    {
      question: 'What is Netflix?',
      answer: 'Netflix is a streaming service that offers a wide variety of award-winning TV shows, movies, anime, documentaries, and more on thousands of internet-connected devices.',
      open: false
    },
    {
      question: 'How much does Netflix cost?',
      answer: 'Watch Netflix on your smartphone, tablet, Smart TV, laptop, or streaming device, all for one fixed monthly fee. Plans range from $6.99 to $22.99 a month.',
      open: false
    },
    {
      question: 'Where can I watch?',
      answer: 'Watch anywhere, anytime. Sign in with your Netflix account to watch instantly on the web at netflix.com from your personal computer or on any internet-connected device.',
      open: false
    },
    {
      question: 'How do I cancel?',
      answer: 'Netflix is flexible. There are no pesky contracts and no commitments. You can easily cancel your account online in two clicks.',
      open: false
    },
    {
      question: 'What can I watch on Netflix?',
      answer: 'Netflix has an extensive library of feature films, documentaries, TV shows, anime, award-winning Netflix originals, and more. Watch as much as you want, anytime you want.',
      open: false
    }
  ];
  
  toggleFaq(faq: any): void {
    faq.open = !faq.open;
  }
  
  onGetStarted(): void {
    if (this.email) {
      // Navigate to registration with email
      window.location.href = `/auth/register?email=${encodeURIComponent(this.email)}`;
    }
  }
}
