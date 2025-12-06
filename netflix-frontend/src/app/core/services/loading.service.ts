/**
 * Loading Service
 * Manages global loading state for the application
 */
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class LoadingService {
  // Track number of active requests
  private loadingCount = 0;
  
  // Loading state subject
  private loadingSubject = new BehaviorSubject<boolean>(false);
  
  // Public observable for components to subscribe
  public loading$: Observable<boolean> = this.loadingSubject.asObservable();
  
  /**
   * Show loading indicator
   * Increments the loading counter
   */
  show(): void {
    this.loadingCount++;
    this.loadingSubject.next(true);
  }
  
  /**
   * Hide loading indicator
   * Decrements the loading counter, only hides when all requests complete
   */
  hide(): void {
    this.loadingCount = Math.max(0, this.loadingCount - 1);
    if (this.loadingCount === 0) {
      this.loadingSubject.next(false);
    }
  }
  
  /**
   * Force hide loading indicator
   * Resets the counter and hides immediately
   */
  forceHide(): void {
    this.loadingCount = 0;
    this.loadingSubject.next(false);
  }
  
  /**
   * Check if currently loading
   */
  isLoading(): boolean {
    return this.loadingSubject.value;
  }
}
