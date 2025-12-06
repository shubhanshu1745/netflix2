/**
 * Subscription Service
 * Handles subscription plans, payment processing, and subscription management
 * 
 * Requirements: 1.1, 1.3, 5.1
 */
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, map, catchError, throwError } from 'rxjs';
import { environment } from '@env/environment';
import { 
  SubscriptionPlan, 
  CardDetails, 
  SubscriptionResponse,
  SubscriptionStatusResponse,
  UserSubscription
} from '../models/subscription.model';
import { ApiResponse } from '../models/api.model';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root'
})
export class SubscriptionService {
  private http = inject(HttpClient);
  private authService = inject(AuthService);
  
  // API endpoint
  private readonly API_URL = `${environment.apiUrl}/subscriptions`;
  
  /**
   * Get all available subscription plans
   * Requirements: 1.1
   */
  getPlans(): Observable<SubscriptionPlan[]> {
    return this.http.get<ApiResponse<SubscriptionPlan[]>>(`${this.API_URL}/plans`)
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }
  
  /**
   * Create a subscription with payment processing
   * Requirements: 1.3
   * 
   * @param planId - The ID of the subscription plan
   * @param cardDetails - Payment card details
   * @param idempotencyKey - Unique key to prevent duplicate subscriptions
   */
  createSubscription(
    planId: string, 
    cardDetails: CardDetails, 
    idempotencyKey: string
  ): Observable<SubscriptionResponse> {
    const user = this.authService.getCurrentUser();
    const userId = user?.id || '';
    
    const headers = new HttpHeaders({
      'X-User-Id': userId,
      'Idempotency-Key': idempotencyKey
    });
    
    const request = {
      planId,
      cardDetails
    };
    
    return this.http.post<ApiResponse<SubscriptionResponse>>(
      `${this.API_URL}/checkout`, 
      request, 
      { headers }
    ).pipe(
      map(response => response.data),
      catchError(this.handleError)
    );
  }
  
  /**
   * Get current user's subscription status
   * Requirements: 5.1
   */
  getSubscriptionStatus(): Observable<SubscriptionStatusResponse> {
    const user = this.authService.getCurrentUser();
    const userId = user?.id || '';
    
    const headers = new HttpHeaders({
      'X-User-Id': userId
    });
    
    return this.http.get<ApiResponse<SubscriptionStatusResponse>>(
      `${this.API_URL}/status`,
      { headers }
    ).pipe(
      map(response => response.data),
      catchError(this.handleError)
    );
  }
  
  /**
   * Cancel the current user's subscription
   * Requirements: 5.4
   */
  cancelSubscription(): Observable<UserSubscription> {
    const user = this.authService.getCurrentUser();
    const userId = user?.id || '';
    
    return this.http.delete<ApiResponse<UserSubscription>>(`${this.API_URL}/${userId}`)
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }
  
  /**
   * Change subscription plan
   * Requirements: 7.1
   * 
   * @param planId - The ID of the new plan
   */
  changePlan(planId: string): Observable<UserSubscription> {
    const user = this.authService.getCurrentUser();
    const userId = user?.id || '';
    
    return this.http.put<ApiResponse<UserSubscription>>(
      `${this.API_URL}/${userId}/plan`,
      { planId }
    ).pipe(
      map(response => response.data),
      catchError(this.handleError)
    );
  }
  
  /**
   * Generate a unique idempotency key for subscription requests
   */
  generateIdempotencyKey(): string {
    return `${Date.now()}-${Math.random().toString(36).substring(2, 15)}`;
  }
  
  /**
   * Handle HTTP errors
   */
  private handleError(error: any): Observable<never> {
    let errorMessage = 'An error occurred while processing subscription';
    
    if (error.error?.message) {
      errorMessage = error.error.message;
    } else if (error.message) {
      errorMessage = error.message;
    }
    
    console.error('SubscriptionService Error:', errorMessage);
    return throwError(() => new Error(errorMessage));
  }
}
