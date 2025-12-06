
/**
 * Analytics Service
 * Handles analytics and metrics operations
 */
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map, catchError, throwError } from 'rxjs';
import { environment } from '@env/environment';
import { DashboardStats, VideoAnalytics, ProducerAnalytics, UserAnalytics } from '../models/analytics.model';
import { ApiResponse } from '../models/api.model';

@Injectable({
  providedIn: 'root'
})
export class AnalyticsService {
  private http = inject(HttpClient);
  private readonly API_URL = `${environment.apiUrl}/analytics`;

  getDashboardStats(): Observable<DashboardStats> {
    return this.http.get<ApiResponse<DashboardStats>>(`${this.API_URL}/dashboard`)
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }

  getVideoAnalytics(videoId: string): Observable<VideoAnalytics> {
    return this.http.get<ApiResponse<VideoAnalytics>>(`${this.API_URL}/video/${videoId}`)
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }

  getProducerAnalytics(producerId: string): Observable<ProducerAnalytics> {
    return this.http.get<ApiResponse<ProducerAnalytics>>(`${this.API_URL}/producer/${producerId}`)
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }

  getUserAnalytics(userId: string): Observable<UserAnalytics> {
    return this.http.get<ApiResponse<UserAnalytics>>(`${this.API_URL}/user/${userId}`)
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }

  private handleError(error: any): Observable<never> {
    const msg = error.error?.message || error.message || 'Analytics service error';
    console.error('AnalyticsService Error:', msg);
    return throwError(() => new Error(msg));
  }
}
