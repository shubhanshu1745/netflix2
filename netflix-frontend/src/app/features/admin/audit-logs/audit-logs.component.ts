/**
 * Admin Audit Logs Component
 * View system audit logs and activity history
 */
import { Component, OnInit, signal, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatSelectModule } from '@angular/material/select';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatDatepickerModule } from '@angular/material/datepicker';

interface AuditLog {
  id: string;
  action: string;
  actor: string;
  actorEmail: string;
  target: string;
  details: string;
  ipAddress: string;
  timestamp: string;
  severity: 'info' | 'warning' | 'error' | 'success';
}

@Component({
  selector: 'app-admin-audit-logs',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, MatIconModule, MatSelectModule, MatPaginatorModule, MatDatepickerModule],
  template: `
    <div class="audit-logs-page">
      <div class="page-header">
        <h1>Audit Logs</h1>
        <button class="btn-netflix btn-secondary" (click)="exportLogs()">
          <mat-icon>download</mat-icon>
          Export
        </button>
      </div>
      
      <div class="filters-bar">
        <div class="search-box">
          <mat-icon>search</mat-icon>
          <input type="text" placeholder="Search logs..." [(ngModel)]="searchQuery" (ngModelChange)="applyFilters()">
        </div>
        
        <mat-select placeholder="Action Type" [(ngModel)]="filterAction" (selectionChange)="applyFilters()">
          <mat-option [value]="null">All Actions</mat-option>
          <mat-option value="LOGIN">Login</mat-option>
          <mat-option value="LOGOUT">Logout</mat-option>
          <mat-option value="CREATE">Create</mat-option>
          <mat-option value="UPDATE">Update</mat-option>
          <mat-option value="DELETE">Delete</mat-option>
          <mat-option value="PERMISSION">Permission Change</mat-option>
        </mat-select>
        
        <mat-select placeholder="Severity" [(ngModel)]="filterSeverity" (selectionChange)="applyFilters()">
          <mat-option [value]="null">All Severities</mat-option>
          <mat-option value="info">Info</mat-option>
          <mat-option value="success">Success</mat-option>
          <mat-option value="warning">Warning</mat-option>
          <mat-option value="error">Error</mat-option>
        </mat-select>
      </div>
      
      <div class="logs-container">
        @for (log of logs(); track log.id) {
          <div class="log-item" [class]="log.severity">
            <div class="log-icon">
              <mat-icon>{{ getIcon(log.severity) }}</mat-icon>
            </div>
            <div class="log-content">
              <div class="log-header">
                <span class="action">{{ log.action }}</span>
                <span class="timestamp">{{ formatTimestamp(log.timestamp) }}</span>
              </div>
              <p class="details">{{ log.details }}</p>
              <div class="log-meta">
                <span class="actor">
                  <mat-icon>person</mat-icon>
                  {{ log.actor }} ({{ log.actorEmail }})
                </span>
                <span class="target" *ngIf="log.target">
                  <mat-icon>adjust</mat-icon>
                  {{ log.target }}
                </span>
                <span class="ip">
                  <mat-icon>language</mat-icon>
                  {{ log.ipAddress }}
                </span>
              </div>
            </div>
          </div>
        }
        
        @if (logs().length === 0) {
          <div class="empty-state">
            <mat-icon>history</mat-icon>
            <h3>No logs found</h3>
            <p>Try adjusting your filters</p>
          </div>
        }
      </div>
      
      <mat-paginator 
        [length]="totalLogs()"
        [pageSize]="pageSize"
        [pageSizeOptions]="[25, 50, 100]"
        (page)="onPageChange($event)">
      </mat-paginator>
    </div>
  `,
  styles: [`
    .audit-logs-page {
      display: flex;
      flex-direction: column;
      gap: 24px;
    }
    
    .page-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      h1 { font-size: 1.5rem; margin: 0; }
    }
    
    .btn-secondary {
      display: flex;
      align-items: center;
      gap: 8px;
      background: var(--bg-tertiary);
      border: 1px solid var(--border-color);
      color: var(--text-primary);
      padding: 10px 20px;
      border-radius: 4px;
      cursor: pointer;
      
      mat-icon { font-size: 20px; width: 20px; height: 20px; }
      
      &:hover { background: var(--bg-secondary); }
    }
    
    .filters-bar {
      display: flex;
      gap: 16px;
      flex-wrap: wrap;
    }
    
    .search-box {
      flex: 1;
      min-width: 250px;
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px 16px;
      background: var(--bg-secondary);
      border: 1px solid var(--border-color);
      border-radius: 8px;
      
      mat-icon { color: var(--text-muted); }
      
      input {
        flex: 1;
        background: transparent;
        border: none;
        color: var(--text-primary);
        font-size: 0.9rem;
        
        &::placeholder { color: var(--text-muted); }
        &:focus { outline: none; }
      }
    }
    
    mat-select { width: 150px; }
    
    .logs-container {
      background: var(--bg-secondary);
      border-radius: 12px;
      border: 1px solid var(--border-color);
      overflow: hidden;
    }
    
    .log-item {
      display: flex;
      gap: 16px;
      padding: 20px;
      border-bottom: 1px solid var(--border-color);
      transition: background 0.2s ease;
      
      &:hover { background: var(--bg-tertiary); }
      &:last-child { border-bottom: none; }
    }
    
    .log-icon {
      width: 40px;
      height: 40px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;
      
      mat-icon { font-size: 20px; width: 20px; height: 20px; }
    }
    
    .log-item.info .log-icon {
      background: rgba(52, 152, 219, 0.2);
      color: #3498db;
    }
    
    .log-item.success .log-icon {
      background: rgba(46, 204, 113, 0.2);
      color: #2ecc71;
    }
    
    .log-item.warning .log-icon {
      background: rgba(241, 196, 15, 0.2);
      color: #f1c40f;
    }
    
    .log-item.error .log-icon {
      background: rgba(231, 76, 60, 0.2);
      color: #e74c3c;
    }
    
    .log-content {
      flex: 1;
      min-width: 0;
    }
    
    .log-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 8px;
    }
    
    .action {
      font-weight: 600;
      font-size: 0.9rem;
    }
    
    .timestamp {
      font-size: 0.8rem;
      color: var(--text-muted);
    }
    
    .details {
      color: var(--text-secondary);
      font-size: 0.9rem;
      margin-bottom: 12px;
      line-height: 1.5;
    }
    
    .log-meta {
      display: flex;
      gap: 20px;
      flex-wrap: wrap;
    }
    
    .log-meta span {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 0.8rem;
      color: var(--text-muted);
      
      mat-icon { font-size: 16px; width: 16px; height: 16px; }
    }
    
    .empty-state {
      text-align: center;
      padding: 60px 20px;
      
      mat-icon {
        font-size: 48px;
        width: 48px;
        height: 48px;
        color: var(--text-muted);
        margin-bottom: 16px;
      }
      
      h3 { margin-bottom: 8px; }
      p { color: var(--text-muted); }
    }
    
    mat-paginator { background: transparent; }
  `]
})
export class AdminAuditLogsComponent implements OnInit {
  logs = signal<AuditLog[]>([]);
  totalLogs = signal(0);
  
  searchQuery = '';
  filterAction: string | null = null;
  filterSeverity: string | null = null;
  pageSize = 25;
  currentPage = 0;
  
  ngOnInit(): void {
    this.loadLogs();
  }
  
  private loadLogs(): void {
    const actions = ['User Login', 'User Logout', 'Video Created', 'Video Updated', 'Video Deleted', 'User Role Changed', 'Subscription Activated', 'Password Reset'];
    const severities: ('info' | 'warning' | 'error' | 'success')[] = ['info', 'success', 'warning', 'error'];
    
    const mockLogs: AuditLog[] = Array.from({ length: 100 }, (_, i) => ({
      id: `log-${i}`,
      action: actions[i % actions.length],
      actor: `User ${Math.floor(Math.random() * 50) + 1}`,
      actorEmail: `user${Math.floor(Math.random() * 50) + 1}@example.com`,
      target: i % 3 === 0 ? `Resource ${i}` : '',
      details: `Performed ${actions[i % actions.length].toLowerCase()} action on the platform`,
      ipAddress: `192.168.${Math.floor(Math.random() * 255)}.${Math.floor(Math.random() * 255)}`,
      timestamp: new Date(Date.now() - Math.random() * 7 * 24 * 60 * 60 * 1000).toISOString(),
      severity: severities[i % severities.length]
    }));
    
    this.logs.set(mockLogs.slice(0, this.pageSize));
    this.totalLogs.set(mockLogs.length);
  }
  
  applyFilters(): void {
    this.loadLogs();
  }
  
  onPageChange(event: PageEvent): void {
    this.currentPage = event.pageIndex;
    this.pageSize = event.pageSize;
    this.loadLogs();
  }
  
  exportLogs(): void {
    console.log('Export logs');
  }
  
  getIcon(severity: string): string {
    switch (severity) {
      case 'info': return 'info';
      case 'success': return 'check_circle';
      case 'warning': return 'warning';
      case 'error': return 'error';
      default: return 'info';
    }
  }
  
  formatTimestamp(timestamp: string): string {
    const date = new Date(timestamp);
    const now = new Date();
    const diff = now.getTime() - date.getTime();
    
    if (diff < 60000) return 'Just now';
    if (diff < 3600000) return `${Math.floor(diff / 60000)} min ago`;
    if (diff < 86400000) return `${Math.floor(diff / 3600000)} hours ago`;
    
    return date.toLocaleDateString('en-US', {
      month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit'
    });
  }
}
