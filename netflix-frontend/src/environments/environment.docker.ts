/**
 * Docker Development Environment Configuration
 * Used when running the frontend in Docker containers
 * 
 * Key difference: Uses relative URLs so nginx can proxy to API Gateway
 * This avoids CORS issues entirely (same-origin requests)
 */
export const environment = {
  production: false,
  
  // API Gateway URL - RELATIVE for Docker (nginx proxies to api-gateway:9000)
  apiUrl: '/api/v1',
  
  // Individual Service URLs (not used in Docker - all goes through gateway)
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
    debugMode: true  // Keep debug mode on for development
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
