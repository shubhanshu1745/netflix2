/**
 * Video-related models and interfaces
 * Defines all video/content data structures
 */

// Main video/content model
export interface Video {
  id: string;
  title: string;
  description: string;
  thumbnailUrl: string;
  backdropUrl?: string;
  trailerUrl?: string;
  releaseYear: number;
  duration: number;           // Duration in seconds
  rating: number;             // Rating out of 10
  maturityRating: string;     // e.g., 'PG-13', 'R', 'TV-MA'
  genres: string[];
  cast: string[];
  director?: string;
  type: VideoType;
  status: VideoStatus;
  viewCount?: number;
  createdAt: string;
  updatedAt: string;
  
  // For TV shows
  seasons?: Season[];
  totalSeasons?: number;
  totalEpisodes?: number;
  
  // User-specific data (populated when user is logged in)
  userProgress?: VideoProgress;
  isInWatchlist?: boolean;
  userRating?: number;
}

// Video types
export type VideoType = 'MOVIE' | 'TV_SHOW' | 'DOCUMENTARY' | 'SHORT';

// Video processing status
export type VideoStatus = 'PROCESSING' | 'READY' | 'ERROR' | 'ARCHIVED';

// TV Show season
export interface Season {
  id: string;
  videoId: string;
  seasonNumber: number;
  title: string;
  description?: string;
  releaseYear: number;
  episodes: Episode[];
}

// TV Show episode
export interface Episode {
  id: string;
  seasonId: string;
  episodeNumber: number;
  title: string;
  description: string;
  thumbnailUrl: string;
  duration: number;
  releaseDate: string;
  userProgress?: VideoProgress;
}

// User's progress on a video
export interface VideoProgress {
  videoId: string;
  episodeId?: string;
  progressSeconds: number;
  durationSeconds: number;
  percentComplete: number;
  lastWatchedAt: string;
  completed: boolean;
}

// Genre/Category
export interface Genre {
  id: string;
  name: string;
  slug: string;
  description?: string;
  thumbnailUrl?: string;
}

// Video row for browse page (e.g., "Trending Now", "Action Movies")
export interface VideoRow {
  id: string;
  title: string;
  type: VideoRowType;
  videos: Video[];
  genreId?: string;
}

// Types of video rows
export type VideoRowType = 
  | 'CONTINUE_WATCHING'
  | 'TRENDING'
  | 'TOP_10'
  | 'NEW_RELEASES'
  | 'GENRE'
  | 'RECOMMENDED'
  | 'SIMILAR'
  | 'MY_LIST';

// Search filters
export interface VideoSearchFilters {
  query?: string;
  genres?: string[];
  type?: VideoType;
  minRating?: number;
  maxRating?: number;
  releaseYearFrom?: number;
  releaseYearTo?: number;
  sortBy?: VideoSortOption;
  sortOrder?: 'asc' | 'desc';
}

// Sort options for video lists
export type VideoSortOption = 
  | 'relevance'
  | 'title'
  | 'releaseYear'
  | 'rating'
  | 'dateAdded'
  | 'popularity';

// Paginated response wrapper
export interface PaginatedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

// Streaming manifest for HLS playback
export interface StreamingManifest {
  videoId: string;
  manifestUrl: string;
  qualities: StreamingQuality[];
  subtitles: Subtitle[];
  sessionId: string;
  expiresAt: string;
}

// Available streaming qualities
export interface StreamingQuality {
  label: string;           // e.g., '1080p', '720p', '480p'
  resolution: string;      // e.g., '1920x1080'
  bitrate: number;         // in kbps
  available: boolean;      // Based on subscription tier
}

// Subtitle track
export interface Subtitle {
  language: string;
  languageCode: string;
  url: string;
  isDefault: boolean;
}
