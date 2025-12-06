
/**
 * Audit Log Models
 */

export interface AuditLog {
  id: string;
  action: string;
  entityType: 'USER' | 'VIDEO' | 'PRODUCER' | 'SUBSCRIPTION' | 'CATEGORY';
  entityId: string;
  adminId: string;
  adminEmail: string;
  details: any;
  timestamp: string;
  ipAddress?: string;
}

export interface AuditLogFilters {
  action?: string;
  entityType?: string;
  startDate?: string;
  endDate?: string;
  adminId?: string;
}
