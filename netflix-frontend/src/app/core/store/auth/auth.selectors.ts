/**
 * Auth Selectors
 * NgRx selectors for accessing auth state
 */
import { createFeatureSelector, createSelector } from '@ngrx/store';
import { AuthState } from '../../models/auth.model';

// Feature selector
export const selectAuthState = createFeatureSelector<AuthState>('auth');

// Individual selectors
export const selectCurrentUser = createSelector(selectAuthState, (state) => state.user);
export const selectIsAuthenticated = createSelector(selectAuthState, (state) => state.isAuthenticated);
export const selectAuthLoading = createSelector(selectAuthState, (state) => state.isLoading);
export const selectAuthError = createSelector(selectAuthState, (state) => state.error);
export const selectAccessToken = createSelector(selectAuthState, (state) => state.accessToken);
export const selectUserSubscriptionPlan = createSelector(selectCurrentUser, (user) => user?.subscriptionPlan || 'FREE');
