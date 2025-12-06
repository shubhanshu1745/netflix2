
/**
 * Analytics Models
 * Data structures for analytics and metrics
 */

export interface DashboardStats {
  totalUsers: number;
  activeUsers: number;
  totalVideos: number;
  activeSubscriptions: number;
  monthlyRevenue: number;
  userGrowth: number;
  revenueGrowth: number;
}

export interface VideoAnalytics {
  videoId: string;
  title: string;
  views: number;
  uniqueViewers: number;
  averageWatchTime: number;
  completionRate: number;
  likes: number;
  shares: number;
  watchTimeByDay: { date: string; minutes: number }[];
  viewerDemographics: {
    ageGroups: { group: string; count: number }[];
    countries: { country: string; count: number }[];
  };
}

export interface ProducerAnalytics {
  producerId: string;
  totalViews: number;
  totalVideos: number;
  totalRevenue: number;
  averageRating: number;
  subscriberCount: number;
  viewsByVideo: { videoId: string; title: string; views: number }[];
  revenueByMonth: { month: string; revenue: number }[];
}

export interface UserAnalytics {
  userId: string;
  watchTime: number;
  videosWatched: number;
  favoriteGenres: string[];
  deviceUsage: { device: string; percentage: number }[];
  activityByHour: { hour: number; count: number }[];
}

export interface ChartData {
  labels: string[];
  datasets: {
    label: string;
    data: number[];
    backgroundColor?: string | string[];
    borderColor?: string;
    fill?: boolean;
  }[];
}
