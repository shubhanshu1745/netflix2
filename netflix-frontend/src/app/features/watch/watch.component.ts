/**
 * Watch Component
 * Netflix-style video player with HLS support
 */
import { Component, OnInit, OnDestroy, ViewChild, ElementRef, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatSliderModule } from '@angular/material/slider';
import { MatMenuModule } from '@angular/material/menu';
import { FormsModule } from '@angular/forms';
import Hls from 'hls.js';
import { Video, StreamingManifest } from '@core/models/video.model';
import { VideoService } from '@core/services/video.service';

@Component({
  selector: 'app-watch',
  standalone: true,
  imports: [CommonModule, RouterModule, MatIconModule, MatSliderModule, MatMenuModule, FormsModule],
  template: `
    <div class="player-container" 
         (mousemove)="showControls()" 
         (mouseleave)="hideControlsDelayed()"
         [class.controls-visible]="controlsVisible()">
      
      <!-- Back Button -->
      <button class="back-btn" (click)="goBack()">
        <mat-icon>arrow_back</mat-icon>
      </button>
      
      <!-- Video Element -->
      <video 
        #videoPlayer
        class="video-player"
        (click)="togglePlay()"
        (timeupdate)="onTimeUpdate()"
        (loadedmetadata)="onMetadataLoaded()"
        (ended)="onVideoEnded()"
        (pause)="onPause()"
        (waiting)="buffering.set(true)"
        (playing)="buffering.set(false)"
        playsinline>
      </video>
      
      <!-- Buffering Spinner -->
      @if (buffering()) {
        <div class="buffering-overlay">
          <div class="spinner"></div>
        </div>
      }
      
      <!-- Center Play Button -->
      @if (!isPlaying() && !buffering()) {
        <button class="center-play-btn" (click)="togglePlay()">
          <mat-icon>play_arrow</mat-icon>
        </button>
      }
      
      <!-- Controls Overlay -->
      <div class="controls-overlay">
        <!-- Progress Bar -->
        <div class="progress-container">
          <div class="progress-bar" (click)="seekTo($event)">
            <div class="progress-buffered" [style.width.%]="bufferedPercent()"></div>
            <div class="progress-played" [style.width.%]="progressPercent()"></div>
            <div class="progress-thumb" [style.left.%]="progressPercent()"></div>
          </div>
          <div class="time-display">
            <span>{{ formatTime(currentTime()) }}</span>
            <span> / </span>
            <span>{{ formatTime(duration()) }}</span>
          </div>
        </div>
        
        <!-- Bottom Controls -->
        <div class="bottom-controls">
          <div class="controls-left">
            <button class="control-btn" (click)="togglePlay()">
              <mat-icon>{{ isPlaying() ? 'pause' : 'play_arrow' }}</mat-icon>
            </button>
            <button class="control-btn" (click)="skip(-10)">
              <mat-icon>replay_10</mat-icon>
            </button>
            <button class="control-btn" (click)="skip(10)">
              <mat-icon>forward_10</mat-icon>
            </button>
            <div class="volume-control">
              <button class="control-btn" (click)="toggleMute()">
                <mat-icon>{{ isMuted() ? 'volume_off' : 'volume_up' }}</mat-icon>
              </button>
              <input 
                type="range" 
                class="volume-slider"
                min="0" 
                max="1" 
                step="0.1"
                [value]="volume()"
                (input)="setVolume($event)">
            </div>
            <span class="video-title">{{ video()?.title }}</span>
          </div>
          
          <div class="controls-right">
            <!-- Quality Selector -->
            <button class="control-btn quality-btn" [matMenuTriggerFor]="qualityMenu">
              <mat-icon>settings</mat-icon>
              <span class="quality-label">{{ currentQuality() }}</span>
            </button>
            <mat-menu #qualityMenu="matMenu">
              @for (quality of availableQualities(); track quality.index) {
                <button mat-menu-item 
                        (click)="setQualityByIndex(quality.index, quality.label)"
                        [class.active]="currentQuality() === quality.label">
                  {{ quality.label }}
                  @if (currentQuality() === quality.label) {
                    <mat-icon>check</mat-icon>
                  }
                </button>
              }
            </mat-menu>
            
            <!-- Subtitles -->
            <button class="control-btn" [matMenuTriggerFor]="subtitleMenu">
              <mat-icon>subtitles</mat-icon>
            </button>
            <mat-menu #subtitleMenu="matMenu">
              <button mat-menu-item>Off</button>
              <button mat-menu-item>English</button>
              <button mat-menu-item>Spanish</button>
            </mat-menu>
            
            <!-- Fullscreen -->
            <button class="control-btn" (click)="toggleFullscreen()">
              <mat-icon>{{ isFullscreen() ? 'fullscreen_exit' : 'fullscreen' }}</mat-icon>
            </button>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .player-container {
      position: fixed;
      inset: 0;
      background: #000;
      z-index: 9999;
      cursor: none;
      
      &.controls-visible {
        cursor: default;
        
        .back-btn, .controls-overlay { 
          opacity: 1;
          visibility: visible;
        }
      }
    }
    
    .video-player {
      width: 100%;
      height: 100%;
      object-fit: contain;
    }
    
    .back-btn {
      position: absolute;
      top: 24px;
      left: 24px;
      z-index: 10;
      background: rgba(0, 0, 0, 0.5);
      backdrop-filter: blur(4px);
      border: none;
      border-radius: 50%;
      color: white;
      cursor: pointer;
      opacity: 0;
      visibility: hidden;
      transition: all 300ms ease;
      padding: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      
      mat-icon { 
        font-size: 32px; 
        width: 32px; 
        height: 32px; 
      }
      
      &:hover {
        background: rgba(255, 255, 255, 0.2);
        transform: scale(1.1);
      }
    }
    
    .buffering-overlay {
      position: absolute;
      inset: 0;
      display: flex;
      align-items: center;
      justify-content: center;
      background: rgba(0, 0, 0, 0.3);
      
      .spinner {
        width: 70px;
        height: 70px;
        border: 4px solid rgba(255,255,255,0.2);
        border-top-color: var(--netflix-red);
        border-radius: 50%;
        animation: spin 0.9s linear infinite;
      }
    }
    
    @keyframes spin { to { transform: rotate(360deg); } }
    
    .center-play-btn {
      position: absolute;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
      width: 90px;
      height: 90px;
      border-radius: 50%;
      background: rgba(0,0,0,0.7);
      backdrop-filter: blur(8px);
      border: 3px solid rgba(255, 255, 255, 0.9);
      color: white;
      cursor: pointer;
      transition: all 250ms ease;
      display: flex;
      align-items: center;
      justify-content: center;
      
      mat-icon { 
        font-size: 52px; 
        width: 52px; 
        height: 52px;
        margin-left: 4px;
      }
      
      &:hover {
        transform: translate(-50%, -50%) scale(1.1);
        background: rgba(229, 9, 20, 0.8);
        border-color: var(--netflix-red);
      }
    }
    
    .controls-overlay {
      position: absolute;
      bottom: 0;
      left: 0;
      right: 0;
      padding: 30px 24px 24px;
      background: linear-gradient(transparent 0%, rgba(0,0,0,0.5) 30%, rgba(0,0,0,0.9) 100%);
      opacity: 0;
      visibility: hidden;
      transition: all 300ms ease;
    }
    
    .progress-container {
      display: flex;
      align-items: center;
      gap: 18px;
      margin-bottom: 16px;
    }
    
    .progress-bar {
      flex: 1;
      height: 5px;
      background: rgba(255,255,255,0.25);
      border-radius: 3px;
      cursor: pointer;
      position: relative;
      transition: height 150ms ease;
      
      &:hover { 
        height: 8px;
        
        .progress-thumb {
          opacity: 1;
          transform: translate(-50%, -50%) scale(1);
        }
      }
    }
    
    .progress-buffered {
      position: absolute;
      height: 100%;
      background: rgba(255,255,255,0.4);
      border-radius: 3px;
      transition: width 200ms ease;
    }
    
    .progress-played {
      position: absolute;
      height: 100%;
      background: var(--netflix-red);
      border-radius: 3px;
      box-shadow: 0 0 8px rgba(229, 9, 20, 0.5);
    }
    
    .progress-thumb {
      position: absolute;
      top: 50%;
      width: 16px;
      height: 16px;
      background: var(--netflix-red);
      border-radius: 50%;
      transform: translate(-50%, -50%) scale(0);
      opacity: 0;
      transition: all 150ms ease;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.4);
    }
    
    .time-display {
      font-size: 0.95rem;
      color: white;
      white-space: nowrap;
      font-weight: 500;
      font-variant-numeric: tabular-nums;
    }
    
    .bottom-controls {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    
    .controls-left, .controls-right {
      display: flex;
      align-items: center;
      gap: 6px;
    }
    
    .control-btn {
      background: transparent;
      border: none;
      color: white;
      cursor: pointer;
      padding: 10px;
      border-radius: 6px;
      transition: all 200ms ease;
      display: flex;
      align-items: center;
      justify-content: center;
      
      mat-icon { 
        font-size: 30px; 
        width: 30px; 
        height: 30px; 
      }
      
      &:hover { 
        background: rgba(255, 255, 255, 0.15);
        transform: scale(1.1);
      }
      
      &.quality-btn {
        gap: 6px;
        
        .quality-label {
          font-size: 0.75rem;
          font-weight: 500;
          opacity: 0.9;
        }
      }
    }
    
    .volume-control {
      display: flex;
      align-items: center;
      
      .volume-slider {
        width: 0;
        opacity: 0;
        transition: all 300ms ease;
        accent-color: var(--netflix-red);
        cursor: pointer;
      }
      
      &:hover .volume-slider {
        width: 90px;
        opacity: 1;
        margin-left: 10px;
      }
    }
    
    .video-title {
      font-size: 1.35rem;
      font-weight: 600;
      margin-left: 20px;
      text-shadow: 1px 2px 4px rgba(0, 0, 0, 0.5);
      max-width: 400px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      
      @media (max-width: 768px) {
        display: none;
      }
    }
    
    @media (max-width: 768px) {
      .controls-overlay {
        padding: 20px 16px 16px;
      }
      
      .control-btn mat-icon {
        font-size: 26px;
        width: 26px;
        height: 26px;
      }
      
      .center-play-btn {
        width: 70px;
        height: 70px;
        
        mat-icon {
          font-size: 40px;
          width: 40px;
          height: 40px;
        }
      }
    }
  `]
})
export class WatchComponent implements OnInit, OnDestroy {
  @ViewChild('videoPlayer') videoRef!: ElementRef<HTMLVideoElement>;
  
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private videoService = inject(VideoService);
  
  private hls: Hls | null = null;
  private controlsTimeout: any;
  private progressInterval: any;
  private savedProgress: number = 0;
  private hasResumed: boolean = false;
  
  video = signal<Video | null>(null);
  isPlaying = signal(false);
  isMuted = signal(false);
  isFullscreen = signal(false);
  buffering = signal(false);
  controlsVisible = signal(true);
  currentTime = signal(0);
  duration = signal(0);
  volume = signal(1);
  progressPercent = signal(0);
  bufferedPercent = signal(0);
  
  // Quality switching signals
  availableQualities = signal<{index: number, label: string}[]>([]);
  currentQuality = signal<string>('Auto');
  
  ngOnInit(): void {
    const videoId = this.route.snapshot.params['id'];
    
    // Check for resume position from query params (from continue watching)
    const resumePosition = this.route.snapshot.queryParams['t'];
    if (resumePosition) {
      this.savedProgress = parseInt(resumePosition, 10);
    }
    
    this.loadVideo(videoId);
    
    // Keyboard shortcuts
    document.addEventListener('keydown', this.handleKeydown.bind(this));
    
    // Save progress on page unload (Requirements: 1.4)
    window.addEventListener('beforeunload', this.handleBeforeUnload.bind(this));
  }
  
  ngOnDestroy(): void {
    if (this.hls) this.hls.destroy();
    if (this.controlsTimeout) clearTimeout(this.controlsTimeout);
    if (this.progressInterval) clearInterval(this.progressInterval);
    document.removeEventListener('keydown', this.handleKeydown.bind(this));
    window.removeEventListener('beforeunload', this.handleBeforeUnload.bind(this));
    this.saveProgress();
  }
  
  private handleBeforeUnload(): void {
    // Save progress immediately on page close (Requirements: 1.4)
    this.saveProgressSync();
  }
  
  private loadVideo(videoId: string): void {
    // Load video details and saved progress in parallel
    this.videoService.getVideoById(videoId).subscribe({
      next: (video) => {
        this.video.set(video);
        
        // Fetch saved progress if not provided via query params (Requirements: 1.1)
        if (!this.savedProgress) {
          this.videoService.getProgress(videoId).subscribe({
            next: (progress) => {
              if (progress && progress.progressSeconds > 0) {
                this.savedProgress = progress.progressSeconds;
              }
              this.initPlayer(video);
            },
            error: () => this.initPlayer(video)
          });
        } else {
          this.initPlayer(video);
        }
      }
    });
  }
  
  private initPlayer(video: Video): void {
    const videoEl = this.videoRef.nativeElement;
    
    // For demo, use a sample HLS stream
    const sampleUrl = 'https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8';
    
    if (Hls.isSupported()) {
      this.hls = new Hls({
        startLevel: -1, // Auto quality selection
        capLevelToPlayerSize: true
      });
      this.hls.loadSource(sampleUrl);
      this.hls.attachMedia(videoEl);
      
      // Get available quality levels from manifest (Requirements: 1.5)
      this.hls.on(Hls.Events.MANIFEST_PARSED, (event, data) => {
        const qualities: {index: number, label: string}[] = [
          { index: -1, label: 'Auto' }
        ];
        
        data.levels.forEach((level, index) => {
          const height = level.height;
          let label = `${height}p`;
          if (height >= 1080) label = '1080p HD';
          else if (height >= 720) label = '720p';
          else if (height >= 480) label = '480p';
          else if (height >= 360) label = '360p';
          else if (height >= 240) label = '240p';
          qualities.push({ index, label });
        });
        
        this.availableQualities.set(qualities);
        videoEl.play().catch(() => {});
      });
      
      // Track quality level changes
      this.hls.on(Hls.Events.LEVEL_SWITCHED, (event, data) => {
        const level = this.hls?.levels[data.level];
        if (level) {
          this.currentQuality.set(`${level.height}p`);
        }
      });
    } else if (videoEl.canPlayType('application/vnd.apple.mpegurl')) {
      videoEl.src = sampleUrl;
      videoEl.play().catch(() => {});
    }
    
    // Start periodic progress tracking every 30 seconds (Requirements: 1.3)
    this.progressInterval = setInterval(() => this.saveProgress(), 30000);
  }
  
  togglePlay(): void {
    const video = this.videoRef.nativeElement;
    if (video.paused) {
      video.play();
      this.isPlaying.set(true);
    } else {
      video.pause();
      this.isPlaying.set(false);
    }
  }
  
  skip(seconds: number): void {
    this.videoRef.nativeElement.currentTime += seconds;
  }
  
  toggleMute(): void {
    const video = this.videoRef.nativeElement;
    video.muted = !video.muted;
    this.isMuted.set(video.muted);
  }
  
  setVolume(event: Event): void {
    const value = parseFloat((event.target as HTMLInputElement).value);
    this.videoRef.nativeElement.volume = value;
    this.volume.set(value);
    this.isMuted.set(value === 0);
  }
  
  seekTo(event: MouseEvent): void {
    const bar = event.currentTarget as HTMLElement;
    const percent = event.offsetX / bar.offsetWidth;
    this.videoRef.nativeElement.currentTime = percent * this.duration();
  }
  
  toggleFullscreen(): void {
    if (!document.fullscreenElement) {
      document.documentElement.requestFullscreen();
      this.isFullscreen.set(true);
    } else {
      document.exitFullscreen();
      this.isFullscreen.set(false);
    }
  }
  
  /**
   * Set video quality level (Requirements: 1.2)
   * Uses HLS.js API to switch quality without interrupting playback
   */
  setQuality(quality: string): void {
    if (!this.hls) return;
    
    if (quality === 'auto' || quality === 'Auto') {
      // Enable automatic quality selection
      this.hls.currentLevel = -1;
      this.currentQuality.set('Auto');
    } else {
      // Find the level index matching the requested quality
      const targetHeight = parseInt(quality.replace('p', '').replace(' HD', ''), 10);
      const levelIndex = this.hls.levels.findIndex(level => level.height === targetHeight);
      
      if (levelIndex !== -1) {
        this.hls.currentLevel = levelIndex;
        this.currentQuality.set(quality);
      }
    }
  }
  
  /**
   * Set quality by level index (for dynamic quality menu)
   */
  setQualityByIndex(index: number, label: string): void {
    if (!this.hls) return;
    this.hls.currentLevel = index;
    this.currentQuality.set(label);
  }
  
  showControls(): void {
    this.controlsVisible.set(true);
    this.hideControlsDelayed();
  }
  
  hideControlsDelayed(): void {
    if (this.controlsTimeout) clearTimeout(this.controlsTimeout);
    this.controlsTimeout = setTimeout(() => {
      if (this.isPlaying()) this.controlsVisible.set(false);
    }, 3000);
  }
  
  onTimeUpdate(): void {
    const video = this.videoRef.nativeElement;
    this.currentTime.set(video.currentTime);
    this.progressPercent.set((video.currentTime / video.duration) * 100);
    
    if (video.buffered.length > 0) {
      this.bufferedPercent.set((video.buffered.end(0) / video.duration) * 100);
    }
  }
  
  onMetadataLoaded(): void {
    const videoEl = this.videoRef.nativeElement;
    this.duration.set(videoEl.duration);
    
    // Resume from saved position (Requirements: 1.1)
    if (this.savedProgress > 0 && !this.hasResumed) {
      this.hasResumed = true;
      // Don't resume if we're near the end (>95%)
      const progressPercent = (this.savedProgress / videoEl.duration) * 100;
      if (progressPercent < 95) {
        videoEl.currentTime = this.savedProgress;
      }
    }
    
    this.isPlaying.set(true);
  }
  
  onVideoEnded(): void {
    this.isPlaying.set(false);
    this.controlsVisible.set(true);
  }
  
  goBack(): void {
    this.router.navigate(['/browse']);
  }
  
  formatTime(seconds: number): string {
    const h = Math.floor(seconds / 3600);
    const m = Math.floor((seconds % 3600) / 60);
    const s = Math.floor(seconds % 60);
    
    if (h > 0) {
      return `${h}:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`;
    }
    return `${m}:${s.toString().padStart(2, '0')}`;
  }
  
  /**
   * Save progress asynchronously (Requirements: 1.3)
   */
  private saveProgress(): void {
    const video = this.video();
    if (video && this.currentTime() > 0) {
      this.videoService.updateProgress(video.id, this.currentTime()).subscribe();
    }
  }
  
  /**
   * Save progress synchronously for beforeunload (Requirements: 1.4)
   * Uses navigator.sendBeacon for reliable delivery
   */
  private saveProgressSync(): void {
    const video = this.video();
    if (video && this.currentTime() > 0) {
      // Use sendBeacon for reliable delivery on page unload
      const data = JSON.stringify({
        progressSeconds: Math.floor(this.currentTime())
      });
      navigator.sendBeacon(
        `/api/v1/videos/${video.id}/progress`,
        new Blob([data], { type: 'application/json' })
      );
    }
  }
  
  /**
   * Save progress on pause (Requirements: 1.4)
   */
  onPause(): void {
    this.isPlaying.set(false);
    this.saveProgress();
  }
  
  private handleKeydown(event: KeyboardEvent): void {
    switch (event.key) {
      case ' ':
      case 'k':
        event.preventDefault();
        this.togglePlay();
        break;
      case 'ArrowLeft':
        this.skip(-10);
        break;
      case 'ArrowRight':
        this.skip(10);
        break;
      case 'm':
        this.toggleMute();
        break;
      case 'f':
        this.toggleFullscreen();
        break;
      case 'Escape':
        if (this.isFullscreen()) this.toggleFullscreen();
        else this.goBack();
        break;
    }
  }
}
