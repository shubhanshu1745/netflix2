/**
 * Production Environment Configuration
 * Contains API URLs and feature flags for production deployment
 */
export const environment = {
  production: true,
  
  // API Gateway URL (update with your production URL)
  apiUrl: '/api/v1',
  
  // Individual Service URLs (not used in production - all goes through gateway)
  services: {
    auth: '/api/v1',
    user: '/api/v1',
    videoCatalog: '/api/v1',
    videoProcessing: '/api/v1',
    streaming: '/api/v1',
    recommendation: '/api/v1',
    search: '/api/v1',
    subscription: '/api/v1',
    analytics: '/api/v1',
    notification: '/api/v1'
  },
  
  // Feature Flags
  features: {
    enableAnalytics: true,
    enableNotifications: true,
    enableRecommendations: true,
    enableSearch: true,
    debugMode: false
  },
  
  // JWT Configuration
  jwt: {
    tokenKey: 'netflix_access_token',
    refreshTokenKey: 'netflix_refresh_token',
    tokenExpiryKey: 'netflix_token_expiry'
  },
  
  // Pagination Defaults
  pagination: {
    defaultPageSize: 20,
    maxPageSize: 100
  },
  
  // Cache Configuration (in milliseconds)
  cache: {
    videoCacheDuration: 5 * 60 * 1000,
    userCacheDuration: 10 * 60 * 1000,
    searchCacheDuration: 2 * 60 * 1000
  }
};
