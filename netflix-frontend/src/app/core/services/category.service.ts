
/**
 * Category Service
 * Handles category management operations
 */
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map, catchError, throwError } from 'rxjs';
import { environment } from '@env/environment';
import { Category, CategoryFormData } from '../models/category.model';
import { ApiResponse } from '../models/api.model';

@Injectable({
  providedIn: 'root'
})
export class CategoryService {
  private http = inject(HttpClient);
  private readonly API_URL = `${environment.apiUrl}/admin/categories`;

  getAllCategories(): Observable<Category[]> {
    return this.http.get<ApiResponse<Category[]>>(this.API_URL)
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }

  getCategory(id: string): Observable<Category> {
    return this.http.get<ApiResponse<Category>>(`${this.API_URL}/${id}`)
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }

  createCategory(data: CategoryFormData): Observable<Category> {
    return this.http.post<ApiResponse<Category>>(this.API_URL, data)
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }

  updateCategory(id: string, data: Partial<CategoryFormData>): Observable<Category> {
    return this.http.put<ApiResponse<Category>>(`${this.API_URL}/${id}`, data)
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }

  deleteCategory(id: string): Observable<void> {
    return this.http.delete<void>(`${this.API_URL}/${id}`)
      .pipe(catchError(this.handleError));
  }

  private handleError(error: any): Observable<never> {
    const msg = error.error?.message || error.message || 'Category service error';
    return throwError(() => new Error(msg));
  }
}
