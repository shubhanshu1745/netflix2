/**
 * User-related models and interfaces
 * Defines all user data structures used throughout the application
 */

// User profile information
export interface User {
  id: string;
  email: string;
  username?: string;
  firstName?: string;
  lastName?: string;
  avatarUrl?: string;
  subscriptionTier: SubscriptionTier;
  createdAt: string;
  updatedAt: string;
  preferences?: UserPreferences;
}

// User preferences for personalization
export interface UserPreferences {
  language: string;
  subtitleLanguage?: string;
  autoplayEnabled: boolean;
  autoplayPreviews: boolean;
  maturityRating: MaturityRating;
  notificationsEnabled: boolean;
}

// Subscription tier levels
export type SubscriptionTier = 'FREE' | 'BASIC' | 'STANDARD' | 'PREMIUM';

// Content maturity ratings
export type MaturityRating = 'G' | 'PG' | 'PG-13' | 'R' | 'NC-17' | 'TV-MA';

// User profile (for multiple profiles per account)
export interface UserProfile {
  id: string;
  userId: string;
  name: string;
  avatarUrl: string;
  isKids: boolean;
  maturityRating: MaturityRating;
  language: string;
}

// Watch history entry
export interface WatchHistoryItem {
  id: string;
  userId: string;
  videoId: string;
  video?: Video;
  watchedAt: string;
  progressSeconds: number;
  durationSeconds: number;
  completed: boolean;
}

// Watchlist item (My List)
export interface WatchlistItem {
  id: string;
  userId: string;
  videoId: string;
  video?: Video;
  addedAt: string;
}

// Import Video type for references
import { Video } from './video.model';
