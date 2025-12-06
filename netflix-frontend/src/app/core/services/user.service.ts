/**
 * User Service
 * Handles user profile, watchlist, and history operations
 */
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map, catchError, throwError } from 'rxjs';
import { environment } from '@env/environment';
import { User, UserProfile, WatchHistoryItem, WatchlistItem, UserPreferences } from '../models/user.model';
import { Video } from '../models/video.model';
import { ApiResponse, PageResponse } from '../models/api.model';

@Injectable({
  providedIn: 'root'
})
export class UserService {
  private http = inject(HttpClient);
  private readonly API_URL = `${environment.apiUrl}/users`;

  /** Get user profile by ID */
  getUserProfile(userId: string): Observable<User> {
    return this.http.get<ApiResponse<User>>(`${this.API_URL}/${userId}`)
      .pipe(map(r => r.data), catchError(this.handleError));
  }

  /** Update user profile */
  updateProfile(userId: string, updates: Partial<User>): Observable<User> {
    return this.http.put<ApiResponse<User>>(`${this.API_URL}/${userId}`, updates)
      .pipe(map(r => r.data), catchError(this.handleError));
  }

  /** Update user preferences */
  updatePreferences(userId: string, preferences: Partial<UserPreferences>): Observable<UserPreferences> {
    return this.http.put<ApiResponse<UserPreferences>>(`${this.API_URL}/${userId}/preferences`, preferences)
      .pipe(map(r => r.data), catchError(this.handleError));
  }

  /** Get user's watchlist (My List) */
  getWatchlist(userId: string, page = 0, size = 20): Observable<PageResponse<Video>> {
    const params = new HttpParams().set('page', page.toString()).set('size', size.toString());
    return this.http.get<ApiResponse<PageResponse<Video>>>(`${this.API_URL}/${userId}/watchlist`, { params })
      .pipe(map(r => r.data), catchError(this.handleError));
  }

  /** Add video to watchlist */
  addToWatchlist(userId: string, videoId: string): Observable<void> {
    return this.http.post<void>(`${this.API_URL}/${userId}/watchlist`, { videoId })
      .pipe(catchError(this.handleError));
  }

  /** Remove video from watchlist */
  removeFromWatchlist(userId: string, videoId: string): Observable<void> {
    return this.http.delete<void>(`${this.API_URL}/${userId}/watchlist/${videoId}`)
      .pipe(catchError(this.handleError));
  }

  /** Check if video is in watchlist */
  isInWatchlist(userId: string, videoId: string): Observable<boolean> {
    return this.http.get<ApiResponse<boolean>>(`${this.API_URL}/${userId}/watchlist/${videoId}/check`)
      .pipe(map(r => r.data), catchError(() => [false]));
  }

  /** Get watch history */
  getWatchHistory(userId: string, page = 0, size = 20): Observable<PageResponse<WatchHistoryItem>> {
    const params = new HttpParams().set('page', page.toString()).set('size', size.toString());
    return this.http.get<ApiResponse<PageResponse<WatchHistoryItem>>>(`${this.API_URL}/${userId}/history`, { params })
      .pipe(map(r => r.data), catchError(this.handleError));
  }

  /** Clear watch history */
  clearWatchHistory(userId: string): Observable<void> {
    return this.http.delete<void>(`${this.API_URL}/${userId}/history`)
      .pipe(catchError(this.handleError));
  }

  private handleError(error: any): Observable<never> {
    const msg = error.error?.message || error.message || 'User service error';
    return throwError(() => new Error(msg));
  }
}
