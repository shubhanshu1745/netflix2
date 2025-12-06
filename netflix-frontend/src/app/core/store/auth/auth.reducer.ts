/**
 * Auth Reducer
 * NgRx reducer for authentication state
 */
import { createReducer, on } from '@ngrx/store';
import { AuthState } from '../../models/auth.model';
import * as AuthActions from './auth.actions';

// Initial state
export const initialState: AuthState = {
  user: null,
  accessToken: null,
  refreshToken: null,
  isAuthenticated: false,
  isLoading: false,
  error: null
};

export const authReducer = createReducer(
  initialState,
  
  // Login
  on(AuthActions.login, (state) => ({ ...state, isLoading: true, error: null })),
  on(AuthActions.loginSuccess, (state, { user, accessToken, refreshToken }) => ({
    ...state, user, accessToken, refreshToken, isAuthenticated: true, isLoading: false, error: null
  })),
  on(AuthActions.loginFailure, (state, { error }) => ({
    ...state, isLoading: false, error, isAuthenticated: false
  })),
  
  // Register
  on(AuthActions.register, (state) => ({ ...state, isLoading: true, error: null })),
  on(AuthActions.registerSuccess, (state, { user, accessToken, refreshToken }) => ({
    ...state, user, accessToken, refreshToken, isAuthenticated: true, isLoading: false, error: null
  })),
  on(AuthActions.registerFailure, (state, { error }) => ({
    ...state, isLoading: false, error, isAuthenticated: false
  })),
  
  // Logout
  on(AuthActions.logout, (state) => ({ ...state, isLoading: true })),
  on(AuthActions.logoutSuccess, () => ({ ...initialState })),
  
  // Token refresh
  on(AuthActions.refreshTokenSuccess, (state, { accessToken, refreshToken }) => ({
    ...state, accessToken, refreshToken
  })),
  on(AuthActions.refreshTokenFailure, () => ({ ...initialState })),
  
  // Load user
  on(AuthActions.loadUserSuccess, (state, { user }) => ({
    ...state, user, isAuthenticated: true
  })),
  
  // Clear error
  on(AuthActions.clearAuthError, (state) => ({ ...state, error: null }))
);
