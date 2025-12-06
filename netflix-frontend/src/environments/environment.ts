/**
 * Development Environment Configuration
 * Contains API URLs and feature flags for local development
 */
export const environment = {
  production: false,
  
  // API Gateway URL (port 9000 is the API Gateway port)
  apiUrl: 'http://localhost:9000/api/v1',
  
  // Individual Service URLs (for direct access if needed)
  services: {
    auth: 'http://localhost:8081/api/v1',
    user: 'http://localhost:8082/api/v1',
    videoCatalog: 'http://localhost:8083/api/v1',
    videoProcessing: 'http://localhost:8084/api/v1',
    streaming: 'http://localhost:8085/api/v1',
    recommendation: 'http://localhost:8086/api/v1',
    search: 'http://localhost:8087/api/v1',
    subscription: 'http://localhost:8088/api/v1',
    analytics: 'http://localhost:8089/api/v1',
    notification: 'http://localhost:8090/api/v1'
  },
  
  // Feature Flags
  features: {
    enableAnalytics: true,
    enableNotifications: true,
    enableRecommendations: true,
    enableSearch: true,
    debugMode: true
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
    videoCacheDuration: 5 * 60 * 1000,      // 5 minutes
    userCacheDuration: 10 * 60 * 1000,      // 10 minutes
    searchCacheDuration: 2 * 60 * 1000      // 2 minutes
  }
};
