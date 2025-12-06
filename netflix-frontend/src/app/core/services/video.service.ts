/**
 * Video Service
 * Handles video catalog operations, streaming, and user interactions
 */
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map, catchError, throwError } from 'rxjs';
import { environment } from '@env/environment';
import { 
  Video, 
  VideoRow, 
  Genre, 
  VideoSearchFilters,
  StreamingManifest,
  VideoProgress,
  PaginatedResponse
} from '../models/video.model';
import { ApiResponse, PageRequest } from '../models/api.model';

@Injectable({
  providedIn: 'root'
})
export class VideoService {
  private http = inject(HttpClient);
  
  // API endpoints
  private readonly CATALOG_URL = `${environment.apiUrl}/videos`;
  private readonly STREAMING_URL = `${environment.apiUrl}/stream`;
  private readonly RECOMMENDATION_URL = `${environment.apiUrl}/recommendations`;
  
  // ============================================
  // Video Catalog Operations
  // ============================================
  
  /**
   * Get all videos with pagination
   */
  getVideos(page: number = 0, size: number = 20): Observable<PaginatedResponse<Video>> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    
    return this.http.get<ApiResponse<PaginatedResponse<Video>>>(this.CATALOG_URL, { params })
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }
  
  /**
   * Get video by ID
   */
  getVideoById(id: string): Observable<Video> {
    return this.http.get<ApiResponse<Video>>(`${this.CATALOG_URL}/${id}`)
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }
  
  /**
   * Get videos by genre
   */
  getVideosByGenre(genreId: string, page: number = 0, size: number = 20): Observable<PaginatedResponse<Video>> {
    const params = new HttpParams()
      .set('genreId', genreId)
      .set('page', page.toString())
      .set('size', size.toString());
    
    return this.http.get<ApiResponse<PaginatedResponse<Video>>>(`${this.CATALOG_URL}/genre`, { params })
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }
  
  /**
   * Get all genres
   */
  getGenres(): Observable<Genre[]> {
    return this.http.get<ApiResponse<Genre[]>>(`${this.CATALOG_URL}/genres`)
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }
  
  /**
   * Search videos with filters
   */
  searchVideos(filters: VideoSearchFilters, page: number = 0, size: number = 20): Observable<PaginatedResponse<Video>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    
    if (filters.query) params = params.set('q', filters.query);
    if (filters.genres?.length) params = params.set('genres', filters.genres.join(','));
    if (filters.type) params = params.set('type', filters.type);
    if (filters.minRating) params = params.set('minRating', filters.minRating.toString());
    if (filters.releaseYearFrom) params = params.set('yearFrom', filters.releaseYearFrom.toString());
    if (filters.releaseYearTo) params = params.set('yearTo', filters.releaseYearTo.toString());
    if (filters.sortBy) params = params.set('sortBy', filters.sortBy);
    if (filters.sortOrder) params = params.set('sortOrder', filters.sortOrder);
    
    return this.http.get<ApiResponse<PaginatedResponse<Video>>>(`${environment.apiUrl}/search`, { params })
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }
  
  // ============================================
  // Browse Page Data
  // ============================================
  
  /**
   * Get video rows for browse page
   */
  getBrowseRows(): Observable<VideoRow[]> {
    return this.http.get<ApiResponse<VideoRow[]>>(`${this.CATALOG_URL}/browse`)
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }
  
  /**
   * Get trending videos
   */
  getTrending(limit: number = 10): Observable<Video[]> {
    const params = new HttpParams().set('limit', limit.toString());
    
    return this.http.get<ApiResponse<Video[]>>(`${this.CATALOG_URL}/trending`, { params })
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }
  
  /**
   * Get new releases
   */
  getNewReleases(limit: number = 20): Observable<Video[]> {
    const params = new HttpParams().set('limit', limit.toString());
    
    return this.http.get<ApiResponse<Video[]>>(`${this.CATALOG_URL}/new-releases`, { params })
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }
  
  /**
   * Get Top 10 videos
   */
  getTop10(): Observable<Video[]> {
    return this.http.get<ApiResponse<Video[]>>(`${this.CATALOG_URL}/top-10`)
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }
  
  // ============================================
  // Recommendations
  // ============================================
  
  /**
   * Get personalized recommendations for user
   */
  getRecommendations(userId: string, limit: number = 20): Observable<Video[]> {
    const params = new HttpParams().set('limit', limit.toString());
    
    return this.http.get<ApiResponse<Video[]>>(`${this.RECOMMENDATION_URL}/personalized/${userId}`, { params })
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }
  
  /**
   * Get similar videos
   */
  getSimilarVideos(videoId: string, limit: number = 10): Observable<Video[]> {
    const params = new HttpParams().set('limit', limit.toString());
    
    return this.http.get<ApiResponse<Video[]>>(`${this.RECOMMENDATION_URL}/similar/${videoId}`, { params })
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }
  
  // ============================================
  // Streaming
  // ============================================
  
  /**
   * Get streaming manifest for video playback
   */
  getStreamingManifest(videoId: string): Observable<StreamingManifest> {
    return this.http.get<ApiResponse<StreamingManifest>>(`${this.STREAMING_URL}/${videoId}/manifest`)
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }
  
  /**
   * Create streaming session
   */
  createStreamingSession(videoId: string, quality?: string): Observable<{ sessionId: string }> {
    return this.http.post<ApiResponse<{ sessionId: string }>>(`${this.STREAMING_URL}/session`, {
      videoId,
      quality
    }).pipe(
      map(response => response.data),
      catchError(this.handleError)
    );
  }
  
  /**
   * End streaming session
   */
  endStreamingSession(sessionId: string): Observable<void> {
    return this.http.delete<void>(`${this.STREAMING_URL}/session/${sessionId}`)
      .pipe(catchError(this.handleError));
  }
  
  // ============================================
  // Progress Tracking
  // ============================================
  
  /**
   * Update video progress
   */
  updateProgress(videoId: string, progressSeconds: number, episodeId?: string): Observable<void> {
    return this.http.post<void>(`${this.CATALOG_URL}/${videoId}/progress`, {
      progressSeconds,
      episodeId
    }).pipe(catchError(this.handleError));
  }
  
  /**
   * Get video progress
   */
  getProgress(videoId: string): Observable<VideoProgress | null> {
    return this.http.get<ApiResponse<VideoProgress>>(`${this.CATALOG_URL}/${videoId}/progress`)
      .pipe(
        map(response => response.data),
        catchError(() => {
          // Return null if no progress found
          return [null];
        })
      );
  }
  
  /**
   * Get continue watching list
   */
  getContinueWatching(userId: string, limit: number = 10): Observable<Video[]> {
    const params = new HttpParams().set('limit', limit.toString());
    
    return this.http.get<ApiResponse<Video[]>>(`${environment.apiUrl}/users/${userId}/continue-watching`, { params })
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }
  
  // ============================================
  // Error Handling
  // ============================================
  
  private handleError(error: any): Observable<never> {
    let errorMessage = 'An error occurred while fetching video data';
    
    if (error.error?.message) {
      errorMessage = error.error.message;
    } else if (error.message) {
      errorMessage = error.message;
    }
    
    console.error('VideoService Error:', errorMessage);
    return throwError(() => new Error(errorMessage));
  }
}
