
/**
 * Producer Service
 * Handles producer management operations for admin portal
 * Includes required X-Admin-Id and X-Admin-Email headers for audit logging
 */
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams, HttpHeaders } from '@angular/common/http';
import { Observable, map, catchError, throwError } from 'rxjs';
import { environment } from '@env/environment';
import { Producer, ProducerVideo, ContentReview } from '../models/producer.model';
import { ApiResponse, PageResponse } from '../models/api.model';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root'
})
export class ProducerService {
  private http = inject(HttpClient);
  private authService = inject(AuthService);
  private readonly API_URL = `${environment.apiUrl}/admin/producers`;

  private getAdminHeaders(): HttpHeaders {
    const user = this.authService.getCurrentUser();
    let headers = new HttpHeaders();
    
    if (user) {
      headers = headers.set('X-Admin-Id', user.id);
      if (user.email) {
        headers = headers.set('X-Admin-Email', user.email);
      }
    }
    
    return headers;
  }

  getAllProducers(page: number = 0, size: number = 20): Observable<PageResponse<Producer>> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    
    return this.http.get<ApiResponse<PageResponse<Producer>>>(this.API_URL, { 
      params,
      headers: this.getAdminHeaders()
    })
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }

  getProducer(id: string): Observable<Producer> {
    return this.http.get<ApiResponse<Producer>>(`${this.API_URL}/${id}`, {
      headers: this.getAdminHeaders()
    })
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }

  createProducer(producer: Partial<Producer>): Observable<Producer> {
    return this.http.post<ApiResponse<Producer>>(this.API_URL, producer, {
      headers: this.getAdminHeaders()
    })
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }

  verifyProducer(id: string): Observable<Producer> {
    return this.http.put<ApiResponse<Producer>>(`${this.API_URL}/${id}/verify`, {}, {
      headers: this.getAdminHeaders()
    })
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }

  rejectProducer(id: string, reason: string): Observable<Producer> {
    return this.http.put<ApiResponse<Producer>>(`${this.API_URL}/${id}/reject`, { reason }, {
      headers: this.getAdminHeaders()
    })
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }

  suspendProducer(id: string, reason: string): Observable<Producer> {
    return this.http.put<ApiResponse<Producer>>(`${this.API_URL}/${id}/suspend`, { reason }, {
      headers: this.getAdminHeaders()
    })
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }

  reactivateProducer(id: string): Observable<Producer> {
    return this.http.put<ApiResponse<Producer>>(`${this.API_URL}/${id}/reactivate`, {}, {
      headers: this.getAdminHeaders()
    })
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }

  getReviewQueue(): Observable<ContentReview[]> {
    return this.http.get<ApiResponse<ContentReview[]>>(`${environment.apiUrl}/admin/review-queue`, {
      headers: this.getAdminHeaders()
    })
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }

  approveContent(reviewId: string): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/admin/review/${reviewId}/approve`, {}, {
      headers: this.getAdminHeaders()
    })
      .pipe(catchError(this.handleError));
  }

  rejectContent(reviewId: string, reason: string): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/admin/review/${reviewId}/reject`, { reason }, {
      headers: this.getAdminHeaders()
    })
      .pipe(catchError(this.handleError));
  }

  private handleError(error: any): Observable<never> {
    const msg = error.error?.message || error.message || 'Producer service error';
    return throwError(() => new Error(msg));
  }
}
