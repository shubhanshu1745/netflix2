/**
 * API-related models and interfaces
 * Defines common API response structures
 */

// Standard API response wrapper
export interface ApiResponse<T> {
  success: boolean;
  data: T;
  message?: string;
  errorCode?: string;
  timestamp?: string;
  path?: string;
}

// Error response from API
export interface ApiError {
  success: false;
  message: string;
  errorCode: string;
  errors?: FieldError[];
  timestamp: string;
  path: string;
  status: number;
}

// Field-level validation error
export interface FieldError {
  field: string;
  message: string;
  rejectedValue?: any;
}

// Pagination request parameters
export interface PageRequest {
  page: number;
  size: number;
  sort?: string;
  direction?: 'asc' | 'desc';
}

// Paginated response from API
export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}

// Common HTTP status codes
export enum HttpStatusCode {
  OK = 200,
  CREATED = 201,
  NO_CONTENT = 204,
  BAD_REQUEST = 400,
  UNAUTHORIZED = 401,
  FORBIDDEN = 403,
  NOT_FOUND = 404,
  CONFLICT = 409,
  UNPROCESSABLE_ENTITY = 422,
  TOO_MANY_REQUESTS = 429,
  INTERNAL_SERVER_ERROR = 500,
  SERVICE_UNAVAILABLE = 503
}

// API error codes
export enum ApiErrorCode {
  // Auth errors
  INVALID_CREDENTIALS = 'AUTH_001',
  TOKEN_EXPIRED = 'AUTH_002',
  TOKEN_INVALID = 'AUTH_003',
  ACCOUNT_LOCKED = 'AUTH_004',
  EMAIL_NOT_VERIFIED = 'AUTH_005',
  
  // User errors
  USER_NOT_FOUND = 'USER_001',
  EMAIL_ALREADY_EXISTS = 'USER_002',
  USERNAME_ALREADY_EXISTS = 'USER_003',
  
  // Video errors
  VIDEO_NOT_FOUND = 'VIDEO_001',
  VIDEO_NOT_AVAILABLE = 'VIDEO_002',
  STREAM_LIMIT_REACHED = 'VIDEO_003',
  
  // Subscription errors
  SUBSCRIPTION_REQUIRED = 'SUB_001',
  SUBSCRIPTION_EXPIRED = 'SUB_002',
  PAYMENT_FAILED = 'SUB_003',
  
  // General errors
  VALIDATION_ERROR = 'GEN_001',
  RATE_LIMIT_EXCEEDED = 'GEN_002',
  SERVER_ERROR = 'GEN_003'
}
