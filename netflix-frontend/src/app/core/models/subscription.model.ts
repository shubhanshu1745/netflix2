/**
 * Subscription-related models and interfaces
 * Defines subscription plans and billing data structures
 * 
 * Requirements: 1.1
 */

// Subscription plan
export interface SubscriptionPlan {
  id: string;
  name: string;
  tier: SubscriptionTier;
  price: number;
  currency: string;
  billingPeriod: BillingPeriod;
  features: PlanFeature[];
  maxQuality: VideoQuality;
  maxStreams: number;
  downloadEnabled: boolean;
  adsEnabled: boolean;
  isPopular?: boolean;
  isActive: boolean;
}

/**
 * Card details for payment processing
 * Requirements: 1.3
 */
export interface CardDetails {
  cardNumber: string;
  expiryMonth: string;
  expiryYear: string;
  cvv: string;
  cardholderName: string;
}

// Subscription tier levels
export type SubscriptionTier = 'FREE' | 'BASIC' | 'STANDARD' | 'PREMIUM';

// Billing period options
export type BillingPeriod = 'MONTHLY' | 'YEARLY';

// Video quality levels
export type VideoQuality = '480p' | '720p' | '1080p' | '4K';

// Plan feature item
export interface PlanFeature {
  name: string;
  description?: string;
  included: boolean;
}

// User's active subscription
export interface UserSubscription {
  id: string;
  userId: string;
  planId: string;
  plan: SubscriptionPlan;
  status: SubscriptionStatus;
  startDate: string;
  endDate: string;
  autoRenew: boolean;
  paymentMethod?: PaymentMethod;
  nextBillingDate?: string;
  cancelledAt?: string;
}

// Subscription status
export type SubscriptionStatus = 
  | 'ACTIVE'
  | 'CANCELLED'
  | 'EXPIRED'
  | 'PAST_DUE'
  | 'TRIAL'
  | 'PENDING';

// Payment method
export interface PaymentMethod {
  id: string;
  type: PaymentMethodType;
  last4?: string;
  brand?: string;
  expiryMonth?: number;
  expiryYear?: number;
  isDefault: boolean;
}

// Payment method types
export type PaymentMethodType = 'CARD' | 'PAYPAL' | 'BANK_TRANSFER';

// Payment/Invoice
export interface Invoice {
  id: string;
  subscriptionId: string;
  amount: number;
  currency: string;
  status: InvoiceStatus;
  paidAt?: string;
  dueDate: string;
  invoiceUrl?: string;
}

// Invoice status
export type InvoiceStatus = 'PAID' | 'PENDING' | 'FAILED' | 'REFUNDED';

/**
 * Response from subscription creation with payment
 * Requirements: 1.3, 4.1, 4.2, 4.3
 */
export interface SubscriptionResponse {
  subscriptionId: string;
  planId: string;
  planName: string;
  status: SubscriptionStatus;
  startDate: string;
  endDate: string;
  paymentReferenceId: string;
}

/**
 * Subscription status response with plan details
 * Requirements: 5.1, 5.2, 5.3
 */
export interface SubscriptionStatusResponse {
  subscriptionId: string;
  status: SubscriptionStatus;
  startDate: string;
  endDate: string;
  renewalDate: string | null;
  autoRenew: boolean;
  plan: PlanDetails | null;
}

/**
 * Plan details in status response
 */
export interface PlanDetails {
  id: string;
  name: string;
  price: number;
  maxQuality: string;
  maxStreams: number;
  features: string[];
}
