/**
 * Admin Users Component
 * User management with roles and subscription info
 */
import { Component, OnInit, signal, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatMenuModule } from '@angular/material/menu';
import { MatSelectModule } from '@angular/material/select';

interface User {
  id: string;
  email: string;
  name: string;
  role: string;
  subscription: string;
  status: string;
  createdAt: string;
  lastLogin: string;
  avatar: string;
}

@Component({
  selector: 'app-admin-users',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, MatIconModule, MatTableModule, MatPaginatorModule, MatMenuModule, MatSelectModule],
  template: `
    <div class="users-page">
      <div class="page-header">
        <div class="header-left">
          <h1>User Management</h1>
          <span class="count">{{ totalUsers() }} users</span>
        </div>
        <button class="btn-netflix btn-primary" (click)="openAddModal()">
          <mat-icon>person_add</mat-icon>
          Add User
        </button>
      </div>
      
      <div class="filters-bar">
        <div class="search-box">
          <mat-icon>search</mat-icon>
          <input type="text" placeholder="Search users..." [(ngModel)]="searchQuery" (ngModelChange)="onSearch()">
        </div>
        
        <mat-select placeholder="Role" [(ngModel)]="filterRole" (selectionChange)="applyFilters()">
          <mat-option [value]="null">All Roles</mat-option>
          <mat-option value="ADMIN">Admin</mat-option>
          <mat-option value="PRODUCER">Producer</mat-option>
          <mat-option value="CONSUMER">Consumer</mat-option>
        </mat-select>
        
        <mat-select placeholder="Status" [(ngModel)]="filterStatus" (selectionChange)="applyFilters()">
          <mat-option [value]="null">All Statuses</mat-option>
          <mat-option value="ACTIVE">Active</mat-option>
          <mat-option value="INACTIVE">Inactive</mat-option>
          <mat-option value="SUSPENDED">Suspended</mat-option>
        </mat-select>
      </div>
      
      <div class="table-container">
        <table class="data-table">
          <thead>
            <tr>
              <th>User</th>
              <th>Role</th>
              <th>Subscription</th>
              <th>Status</th>
              <th>Joined</th>
              <th>Last Login</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            @for (user of users(); track user.id) {
              <tr>
                <td>
                  <div class="user-cell">
                    <img [src]="user.avatar" [alt]="user.name" class="avatar">
                    <div class="user-info">
                      <span class="name">{{ user.name }}</span>
                      <span class="email">{{ user.email }}</span>
                    </div>
                  </div>
                </td>
                <td>
                  <span class="role-badge" [class]="user.role.toLowerCase()">{{ user.role }}</span>
                </td>
                <td>
                  <span class="subscription-badge" [class]="user.subscription.toLowerCase()">{{ user.subscription }}</span>
                </td>
                <td>
                  <span class="status-badge" [class]="user.status.toLowerCase()">{{ user.status }}</span>
                </td>
                <td>{{ formatDate(user.createdAt) }}</td>
                <td>{{ formatDate(user.lastLogin) }}</td>
                <td>
                  <button class="action-btn" [matMenuTriggerFor]="menu">
                    <mat-icon>more_vert</mat-icon>
                  </button>
                  <mat-menu #menu="matMenu">
                    <button mat-menu-item (click)="viewUser(user)">
                      <mat-icon>visibility</mat-icon>
                      <span>View Profile</span>
                    </button>
                    <button mat-menu-item (click)="editUser(user)">
                      <mat-icon>edit</mat-icon>
                      <span>Edit</span>
                    </button>
                    <button mat-menu-item (click)="changeRole(user)">
                      <mat-icon>admin_panel_settings</mat-icon>
                      <span>Change Role</span>
                    </button>
                    @if (user.status === 'ACTIVE') {
                      <button mat-menu-item (click)="suspendUser(user)">
                        <mat-icon>block</mat-icon>
                        <span>Suspend</span>
                      </button>
                    } @else if (user.status === 'SUSPENDED') {
                      <button mat-menu-item (click)="activateUser(user)">
                        <mat-icon>check_circle</mat-icon>
                        <span>Activate</span>
                      </button>
                    }
                    <button mat-menu-item class="danger" (click)="deleteUser(user)">
                      <mat-icon>delete</mat-icon>
                      <span>Delete</span>
                    </button>
                  </mat-menu>
                </td>
              </tr>
            }
          </tbody>
        </table>
      </div>
      
      <mat-paginator 
        [length]="totalUsers()"
        [pageSize]="pageSize"
        [pageSizeOptions]="[10, 25, 50, 100]"
        (page)="onPageChange($event)">
      </mat-paginator>
    </div>
  `,
  styles: [`
    .users-page {
      display: flex;
      flex-direction: column;
      gap: 24px;
    }
    
    .page-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      h1 { font-size: 1.5rem; margin: 0; }
      .count { color: var(--text-muted); font-size: 0.875rem; margin-left: 12px; }
      .header-left { display: flex; align-items: baseline; }
    }
    
    .btn-netflix {
      display: flex;
      align-items: center;
      gap: 8px;
      
      mat-icon { font-size: 20px; width: 20px; height: 20px; }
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
    
    .table-container {
      background: var(--bg-secondary);
      border-radius: 12px;
      overflow: hidden;
      border: 1px solid var(--border-color);
    }
    
    .data-table {
      width: 100%;
      border-collapse: collapse;
      
      th, td {
        padding: 16px;
        text-align: left;
        border-bottom: 1px solid var(--border-color);
      }
      
      th {
        background: var(--bg-tertiary);
        font-weight: 600;
        font-size: 0.75rem;
        text-transform: uppercase;
        letter-spacing: 0.5px;
        color: var(--text-muted);
      }
      
      tbody tr {
        transition: background 0.2s ease;
        
        &:hover { background: var(--bg-tertiary); }
        &:last-child td { border-bottom: none; }
      }
    }
    
    .user-cell {
      display: flex;
      align-items: center;
      gap: 12px;
      
      .avatar {
        width: 40px;
        height: 40px;
        border-radius: 50%;
        object-fit: cover;
      }
      
      .user-info {
        display: flex;
        flex-direction: column;
        
        .name { font-weight: 500; }
        .email { font-size: 0.8rem; color: var(--text-muted); }
      }
    }
    
    .role-badge {
      padding: 4px 10px;
      border-radius: 4px;
      font-size: 0.75rem;
      font-weight: 600;
      text-transform: uppercase;
      
      &.admin { background: rgba(155, 89, 182, 0.2); color: #9b59b6; }
      &.producer { background: rgba(52, 152, 219, 0.2); color: #3498db; }
      &.consumer { background: rgba(149, 165, 166, 0.2); color: #95a5a6; }
    }
    
    .subscription-badge {
      padding: 4px 10px;
      border-radius: 4px;
      font-size: 0.75rem;
      font-weight: 500;
      background: var(--bg-tertiary);
      
      &.premium { background: rgba(241, 196, 15, 0.2); color: #f1c40f; }
      &.standard { background: rgba(46, 204, 113, 0.2); color: #2ecc71; }
      &.basic { background: rgba(149, 165, 166, 0.2); color: #95a5a6; }
      &.none { background: var(--bg-tertiary); color: var(--text-muted); }
    }
    
    .status-badge {
      padding: 4px 10px;
      border-radius: 4px;
      font-size: 0.75rem;
      font-weight: 600;
      text-transform: uppercase;
      
      &.active { background: rgba(46, 204, 113, 0.2); color: #2ecc71; }
      &.inactive { background: rgba(149, 165, 166, 0.2); color: #95a5a6; }
      &.suspended { background: rgba(231, 76, 60, 0.2); color: #e74c3c; }
    }
    
    .action-btn {
      background: transparent;
      border: none;
      color: var(--text-muted);
      cursor: pointer;
      padding: 8px;
      border-radius: 4px;
      
      &:hover { background: var(--bg-tertiary); color: var(--text-primary); }
    }
    
    .danger { color: var(--netflix-red); }
    mat-paginator { background: transparent; }
  `]
})
export class AdminUsersComponent implements OnInit {
  users = signal<User[]>([]);
  totalUsers = signal(0);
  
  searchQuery = '';
  filterRole: string | null = null;
  filterStatus: string | null = null;
  pageSize = 10;
  currentPage = 0;
  
  ngOnInit(): void {
    this.loadUsers();
  }
  
  private loadUsers(): void {
    const mockUsers: User[] = Array.from({ length: 50 }, (_, i) => ({
      id: `user-${i}`,
      email: `user${i}@example.com`,
      name: `User ${i + 1}`,
      role: ['ADMIN', 'PRODUCER', 'CONSUMER', 'CONSUMER', 'CONSUMER'][i % 5],
      subscription: ['Premium', 'Standard', 'Basic', 'None'][i % 4],
      status: ['ACTIVE', 'ACTIVE', 'ACTIVE', 'INACTIVE', 'SUSPENDED'][i % 5],
      createdAt: new Date(Date.now() - Math.random() * 365 * 24 * 60 * 60 * 1000).toISOString(),
      lastLogin: new Date(Date.now() - Math.random() * 7 * 24 * 60 * 60 * 1000).toISOString(),
      avatar: `https://i.pravatar.cc/150?img=${(i % 70) + 1}`
    }));
    
    this.users.set(mockUsers.slice(0, this.pageSize));
    this.totalUsers.set(mockUsers.length);
  }
  
  onSearch(): void { this.loadUsers(); }
  applyFilters(): void { this.loadUsers(); }
  
  onPageChange(event: PageEvent): void {
    this.currentPage = event.pageIndex;
    this.pageSize = event.pageSize;
    this.loadUsers();
  }
  
  openAddModal(): void { console.log('Open add user modal'); }
  viewUser(user: User): void { console.log('View user:', user); }
  editUser(user: User): void { console.log('Edit user:', user); }
  changeRole(user: User): void { console.log('Change role:', user); }
  suspendUser(user: User): void { console.log('Suspend user:', user); }
  activateUser(user: User): void { console.log('Activate user:', user); }
  
  deleteUser(user: User): void {
    if (confirm(`Are you sure you want to delete "${user.name}"?`)) {
      this.users.update(list => list.filter(u => u.id !== user.id));
    }
  }
  
  formatDate(dateStr: string): string {
    return new Date(dateStr).toLocaleDateString('en-US', {
      month: 'short', day: 'numeric', year: 'numeric'
    });
  }
}
