
/**
 * Producer Models
 */

export interface Producer {
  id: string;
  email: string;
  name: string;
  companyName?: string;
  status: 'PENDING' | 'VERIFIED' | 'REJECTED' | 'SUSPENDED';
  verified: boolean;
  videosUploaded: number;
  totalViews: number;
  joinedAt: string;
  avatar?: string;
  bio?: string;
  website?: string;
  country?: string;
}

export interface ProducerVideo {
  id: string;
  title: string;
  status: 'DRAFT' | 'PENDING_REVIEW' | 'APPROVED' | 'REJECTED' | 'PUBLISHED';
  uploadProgress?: number;
  views: number;
  createdAt: string;
  reviewNotes?: string;
}

export interface ContentReview {
  id: string;
  videoId: string;
  videoTitle: string;
  producerId: string;
  producerName: string;
  status: 'PENDING' | 'APPROVED' | 'REJECTED';
  submittedAt: string;
  thumbnailUrl?: string;
}
