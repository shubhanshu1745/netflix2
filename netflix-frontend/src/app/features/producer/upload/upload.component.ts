/**
 * Producer Upload Component
 * Upload new videos with metadata and file handling
 */
import { Component, signal, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { FormsModule, ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatSelectModule } from '@angular/material/select';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatChipsModule } from '@angular/material/chips';

@Component({
  selector: 'app-producer-upload',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, RouterModule, FormsModule, ReactiveFormsModule, MatIconModule, MatSelectModule, MatProgressBarModule, MatChipsModule],
  template: `
    <div class="upload-page">
      <div class="page-header">
        <a routerLink="/producer/videos" class="back-link">
          <mat-icon>arrow_back</mat-icon>
          Back to Videos
        </a>
        <h1>Upload New Video</h1>
      </div>
      
      <div class="upload-container">
        @if (uploadStep() === 'select') {
          <div 
            class="upload-zone"
            [class.dragover]="isDragover()"
            (dragover)="onDragOver($event)"
            (dragleave)="onDragLeave()"
            (drop)="onDrop($event)"
            (click)="fileInput.click()">
            <input #fileInput type="file" accept="video/*" (change)="onFileSelect($event)" style="display: none">
            <mat-icon>cloud_upload</mat-icon>
            <h3>Drag and drop your video here</h3>
            <p>or click to browse</p>
            <span class="supported-formats">Supported formats: MP4, MOV, AVI, MKV (Max 10GB)</span>
          </div>
        }
        
        @if (uploadStep() === 'uploading') {
          <div class="upload-progress">
            <div class="file-info">
              <mat-icon>movie</mat-icon>
              <div class="details">
                <span class="filename">{{ selectedFile()?.name }}</span>
                <span class="filesize">{{ formatFileSize(selectedFile()?.size || 0) }}</span>
              </div>
            </div>
            <mat-progress-bar mode="determinate" [value]="uploadProgress()"></mat-progress-bar>
            <div class="progress-info">
              <span>{{ uploadProgress() }}% uploaded</span>
              <span>{{ estimatedTime() }}</span>
            </div>
            <button class="btn-netflix btn-secondary" (click)="cancelUpload()">Cancel</button>
          </div>
        }
        
        @if (uploadStep() === 'details') {
          <form class="details-form" [formGroup]="videoForm" (ngSubmit)="submitVideo()">
            <div class="preview-section">
              <div class="thumbnail-preview">
                @if (thumbnailPreview()) {
                  <img [src]="thumbnailPreview()" alt="Thumbnail">
                } @else {
                  <div class="placeholder">
                    <mat-icon>image</mat-icon>
                  </div>
                }
                <button type="button" class="change-thumbnail" (click)="thumbnailInput.click()">
                  <mat-icon>edit</mat-icon>
                </button>
                <input #thumbnailInput type="file" accept="image/*" (change)="onThumbnailSelect($event)" style="display: none">
              </div>
              <div class="file-details">
                <span class="filename">{{ selectedFile()?.name }}</span>
                <span class="filesize">{{ formatFileSize(selectedFile()?.size || 0) }}</span>
                <span class="status">Upload complete</span>
              </div>
            </div>
            
            <div class="form-group">
              <label>Title *</label>
              <input type="text" formControlName="title" placeholder="Enter video title">
            </div>
            
            <div class="form-group">
              <label>Description *</label>
              <textarea formControlName="description" rows="4" placeholder="Describe your video"></textarea>
            </div>
            
            <div class="form-row">
              <div class="form-group">
                <label>Type *</label>
                <mat-select formControlName="type" placeholder="Select type">
                  <mat-option value="MOVIE">Movie</mat-option>
                  <mat-option value="TV_SHOW">TV Show</mat-option>
                  <mat-option value="DOCUMENTARY">Documentary</mat-option>
                </mat-select>
              </div>
              
              <div class="form-group">
                <label>Release Year *</label>
                <input type="number" formControlName="releaseYear" placeholder="2024">
              </div>
            </div>
            
            <div class="form-row">
              <div class="form-group">
                <label>Genre *</label>
                <mat-select formControlName="genres" multiple placeholder="Select genres">
                  <mat-option value="action">Action</mat-option>
                  <mat-option value="comedy">Comedy</mat-option>
                  <mat-option value="drama">Drama</mat-option>
                  <mat-option value="thriller">Thriller</mat-option>
                  <mat-option value="sci-fi">Sci-Fi</mat-option>
                  <mat-option value="horror">Horror</mat-option>
                  <mat-option value="romance">Romance</mat-option>
                </mat-select>
              </div>
              
              <div class="form-group">
                <label>Maturity Rating *</label>
                <mat-select formControlName="maturityRating" placeholder="Select rating">
                  <mat-option value="G">G</mat-option>
                  <mat-option value="PG">PG</mat-option>
                  <mat-option value="PG-13">PG-13</mat-option>
                  <mat-option value="R">R</mat-option>
                  <mat-option value="NC-17">NC-17</mat-option>
                  <mat-option value="TV-MA">TV-MA</mat-option>
                </mat-select>
              </div>
            </div>
            
            <div class="form-group">
              <label>Cast (comma separated)</label>
              <input type="text" formControlName="cast" placeholder="Actor 1, Actor 2, Actor 3">
            </div>
            
            <div class="form-group">
              <label>Tags (comma separated)</label>
              <input type="text" formControlName="tags" placeholder="action, adventure, epic">
            </div>
            
            <div class="form-actions">
              <button type="button" class="btn-netflix btn-secondary" (click)="saveDraft()">Save as Draft</button>
              <button type="submit" class="btn-netflix btn-primary" [disabled]="videoForm.invalid || submitting()">
                @if (submitting()) {
                  <span>Submitting...</span>
                } @else {
                  <span>Submit for Review</span>
                }
              </button>
            </div>
          </form>
        }
      </div>
    </div>
  `,
  styles: [`
    .upload-page {
      max-width: 800px;
      margin: 0 auto;
    }
    
    .page-header {
      margin-bottom: 32px;
      
      .back-link {
        display: inline-flex;
        align-items: center;
        gap: 8px;
        color: var(--text-muted);
        margin-bottom: 16px;
        font-size: 0.9rem;
        
        &:hover { color: var(--text-primary); }
        
        mat-icon { font-size: 20px; width: 20px; height: 20px; }
      }
      
      h1 { font-size: 1.75rem; margin: 0; }
    }
    
    .upload-container {
      background: var(--bg-secondary);
      border-radius: 16px;
      padding: 32px;
      border: 1px solid var(--border-color);
    }
    
    .upload-zone {
      border: 2px dashed var(--border-color);
      border-radius: 12px;
      padding: 60px 40px;
      text-align: center;
      cursor: pointer;
      transition: all 0.2s ease;
      
      &:hover, &.dragover {
        border-color: var(--netflix-red);
        background: rgba(229, 9, 20, 0.05);
      }
      
      mat-icon {
        font-size: 64px;
        width: 64px;
        height: 64px;
        color: var(--netflix-red);
        margin-bottom: 16px;
      }
      
      h3 { font-size: 1.25rem; margin-bottom: 8px; }
      p { color: var(--text-muted); margin-bottom: 16px; }
      
      .supported-formats {
        font-size: 0.8rem;
        color: var(--text-muted);
      }
    }
    
    .upload-progress {
      text-align: center;
      
      .file-info {
        display: flex;
        align-items: center;
        gap: 16px;
        margin-bottom: 24px;
        justify-content: center;
        
        mat-icon {
          font-size: 48px;
          width: 48px;
          height: 48px;
          color: var(--netflix-red);
        }
        
        .details {
          text-align: left;
          
          .filename { display: block; font-weight: 500; }
          .filesize { display: block; font-size: 0.875rem; color: var(--text-muted); }
        }
      }
      
      mat-progress-bar { margin-bottom: 16px; border-radius: 4px; }
      
      .progress-info {
        display: flex;
        justify-content: space-between;
        font-size: 0.875rem;
        color: var(--text-muted);
        margin-bottom: 24px;
      }
    }
    
    .btn-secondary {
      background: var(--bg-tertiary);
      border: 1px solid var(--border-color);
      color: var(--text-primary);
      padding: 12px 24px;
      border-radius: 4px;
      cursor: pointer;
      
      &:hover { background: var(--bg-card); }
    }
    
    .details-form {
      display: flex;
      flex-direction: column;
      gap: 24px;
    }
    
    .preview-section {
      display: flex;
      gap: 24px;
      padding-bottom: 24px;
      border-bottom: 1px solid var(--border-color);
    }
    
    .thumbnail-preview {
      width: 200px;
      height: 113px;
      border-radius: 8px;
      overflow: hidden;
      position: relative;
      background: var(--bg-tertiary);
      
      img { width: 100%; height: 100%; object-fit: cover; }
      
      .placeholder {
        width: 100%;
        height: 100%;
        display: flex;
        align-items: center;
        justify-content: center;
        
        mat-icon { font-size: 48px; width: 48px; height: 48px; color: var(--text-muted); }
      }
      
      .change-thumbnail {
        position: absolute;
        bottom: 8px;
        right: 8px;
        width: 32px;
        height: 32px;
        border-radius: 50%;
        background: rgba(0,0,0,0.7);
        border: none;
        color: white;
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        
        mat-icon { font-size: 18px; width: 18px; height: 18px; }
        
        &:hover { background: var(--netflix-red); }
      }
    }
    
    .file-details {
      display: flex;
      flex-direction: column;
      gap: 4px;
      justify-content: center;
      
      .filename { font-weight: 500; }
      .filesize { font-size: 0.875rem; color: var(--text-muted); }
      .status { font-size: 0.875rem; color: #2ecc71; }
    }
    
    .form-group {
      display: flex;
      flex-direction: column;
      gap: 8px;
      
      label {
        font-size: 0.875rem;
        color: var(--text-secondary);
      }
      
      input, textarea {
        padding: 12px 16px;
        background: var(--bg-tertiary);
        border: 1px solid var(--border-color);
        border-radius: 8px;
        color: var(--text-primary);
        font-size: 0.95rem;
        
        &:focus { outline: none; border-color: var(--netflix-red); }
        &::placeholder { color: var(--text-muted); }
      }
      
      textarea { resize: vertical; min-height: 100px; }
    }
    
    .form-row {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 16px;
      
      @media (max-width: 600px) { grid-template-columns: 1fr; }
    }
    
    mat-select {
      background: var(--bg-tertiary);
      border-radius: 8px;
    }
    
    .form-actions {
      display: flex;
      gap: 16px;
      justify-content: flex-end;
      padding-top: 24px;
      border-top: 1px solid var(--border-color);
    }
    
    .btn-netflix {
      padding: 14px 28px;
      font-size: 0.95rem;
      
      &:disabled { opacity: 0.6; cursor: not-allowed; }
    }
  `]
})
export class ProducerUploadComponent {
  private fb = new FormBuilder();
  private router = new Router();
  
  uploadStep = signal<'select' | 'uploading' | 'details'>('select');
  isDragover = signal(false);
  selectedFile = signal<File | null>(null);
  uploadProgress = signal(0);
  estimatedTime = signal('Calculating...');
  thumbnailPreview = signal<string | null>(null);
  submitting = signal(false);
  
  videoForm = this.fb.group({
    title: ['', Validators.required],
    description: ['', Validators.required],
    type: ['', Validators.required],
    releaseYear: [2024, [Validators.required, Validators.min(1900)]],
    genres: [[], Validators.required],
    maturityRating: ['', Validators.required],
    cast: [''],
    tags: ['']
  });
  
  onDragOver(event: DragEvent): void {
    event.preventDefault();
    this.isDragover.set(true);
  }
  
  onDragLeave(): void {
    this.isDragover.set(false);
  }
  
  onDrop(event: DragEvent): void {
    event.preventDefault();
    this.isDragover.set(false);
    
    const files = event.dataTransfer?.files;
    if (files && files.length > 0) {
      this.handleFile(files[0]);
    }
  }
  
  onFileSelect(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      this.handleFile(input.files[0]);
    }
  }
  
  private handleFile(file: File): void {
    if (!file.type.startsWith('video/')) {
      alert('Please select a video file');
      return;
    }
    
    this.selectedFile.set(file);
    this.uploadStep.set('uploading');
    this.simulateUpload();
  }
  
  private simulateUpload(): void {
    let progress = 0;
    const interval = setInterval(() => {
      progress += Math.random() * 15;
      if (progress >= 100) {
        progress = 100;
        clearInterval(interval);
        this.uploadStep.set('details');
      }
      this.uploadProgress.set(Math.min(progress, 100));
      this.estimatedTime.set(progress >= 100 ? 'Complete' : `${Math.ceil((100 - progress) / 10)} seconds remaining`);
    }, 500);
  }
  
  cancelUpload(): void {
    this.uploadStep.set('select');
    this.selectedFile.set(null);
    this.uploadProgress.set(0);
  }
  
  onThumbnailSelect(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      const reader = new FileReader();
      reader.onload = (e) => {
        this.thumbnailPreview.set(e.target?.result as string);
      };
      reader.readAsDataURL(input.files[0]);
    }
  }
  
  saveDraft(): void {
    console.log('Saving draft...', this.videoForm.value);
  }
  
  submitVideo(): void {
    if (this.videoForm.valid) {
      this.submitting.set(true);
      console.log('Submitting video...', this.videoForm.value);
      
      setTimeout(() => {
        this.submitting.set(false);
        alert('Video submitted for review!');
      }, 2000);
    }
  }
  
  formatFileSize(bytes: number): string {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  }
}
