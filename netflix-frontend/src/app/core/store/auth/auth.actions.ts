/**
 * Auth Actions
 * NgRx actions for authentication state management
 */
import { createAction, props } from '@ngrx/store';
import { LoginRequest, RegisterRequest, AuthUser } from '../../models/auth.model';

// Login actions
export const login = createAction('[Auth] Login', props<{ request: LoginRequest }>());
export const loginSuccess = createAction('[Auth] Login Success', props<{ user: AuthUser; accessToken: string; refreshToken: string }>());
export const loginFailure = createAction('[Auth] Login Failure', props<{ error: string }>());

// Register actions
export const register = createAction('[Auth] Register', props<{ request: RegisterRequest }>());
export const registerSuccess = createAction('[Auth] Register Success', props<{ user: AuthUser; accessToken: string; refreshToken: string }>());
export const registerFailure = createAction('[Auth] Register Failure', props<{ error: string }>());

// Logout actions
export const logout = createAction('[Auth] Logout');
export const logoutSuccess = createAction('[Auth] Logout Success');

// Token refresh actions
export const refreshToken = createAction('[Auth] Refresh Token');
export const refreshTokenSuccess = createAction('[Auth] Refresh Token Success', props<{ accessToken: string; refreshToken: string }>());
export const refreshTokenFailure = createAction('[Auth] Refresh Token Failure', props<{ error: string }>());

// Load user from storage
export const loadUserFromStorage = createAction('[Auth] Load User From Storage');
export const loadUserSuccess = createAction('[Auth] Load User Success', props<{ user: AuthUser }>());

// Clear error
export const clearAuthError = createAction('[Auth] Clear Error');
