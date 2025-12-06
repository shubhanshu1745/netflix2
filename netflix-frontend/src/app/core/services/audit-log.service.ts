
/**
 * Audit Log Service
 * Handles audit logging operations
 */
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map, catchError, throwError } from 'rxjs';
import { environment } from '@env/environment';
import { AuditLog, AuditLogFilters } from '../models/audit-log.model';
import { ApiResponse, PageResponse } from '../models/api.model';

@Injectable({
  providedIn: 'root'
})
export class AuditLogService {
  private http = inject(HttpClient);
  private readonly API_URL = `${environment.apiUrl}/admin/audit-logs`;

  getAuditLogs(filters: AuditLogFilters = {}, page: number = 0, size: number = 50): Observable<PageResponse<AuditLog>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (filters.action) params = params.set('action', filters.action);
    if (filters.entityType) params = params.set('entityType', filters.entityType);
    if (filters.startDate) params = params.set('startDate', filters.startDate);
    if (filters.endDate) params = params.set('endDate', filters.endDate);
    if (filters.adminId) params = params.set('adminId', filters.adminId);

    return this.http.get<ApiResponse<PageResponse<AuditLog>>>(this.API_URL, { params })
      .pipe(
        map(response => response.data),
        catchError(this.handleError)
      );
  }

  exportLogs(filters: AuditLogFilters = {}): Observable<Blob> {
    let params = new HttpParams();
    if (filters.action) params = params.set('action', filters.action);
    if (filters.entityType) params = params.set('entityType', filters.entityType);
    if (filters.startDate) params = params.set('startDate', filters.startDate);
    if (filters.endDate) params = params.set('endDate', filters.endDate);

    return this.http.get(`${this.API_URL}/export`, {
      params,
      responseType: 'blob'
    }).pipe(catchError(this.handleError));
  }

  private handleError(error: any): Observable<never> {
    const msg = error.error?.message || error.message || 'Audit log service error';
    return throwError(() => new Error(msg));
  }
}
