
/**
 * Category Models
 */

export interface Category {
  id: string;
  name: string;
  slug: string;
  description?: string;
  videoCount: number;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface CategoryFormData {
  name: string;
  description?: string;
  active: boolean;
}
