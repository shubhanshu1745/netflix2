/**
 * Video Actions
 * NgRx actions for video state management
 */
import { createAction, props } from '@ngrx/store';
import { Video, VideoRow, Genre, VideoSearchFilters } from '../../models/video.model';

// Load browse rows
export const loadBrowseRows = createAction('[Video] Load Browse Rows');
export const loadBrowseRowsSuccess = createAction('[Video] Load Browse Rows Success', props<{ rows: VideoRow[] }>());
export const loadBrowseRowsFailure = createAction('[Video] Load Browse Rows Failure', props<{ error: string }>());

// Load video details
export const loadVideoDetails = createAction('[Video] Load Video Details', props<{ videoId: string }>());
export const loadVideoDetailsSuccess = createAction('[Video] Load Video Details Success', props<{ video: Video }>());
export const loadVideoDetailsFailure = createAction('[Video] Load Video Details Failure', props<{ error: string }>());

// Load genres
export const loadGenres = createAction('[Video] Load Genres');
export const loadGenresSuccess = createAction('[Video] Load Genres Success', props<{ genres: Genre[] }>());
export const loadGenresFailure = createAction('[Video] Load Genres Failure', props<{ error: string }>());

// Search videos
export const searchVideos = createAction('[Video] Search Videos', props<{ filters: VideoSearchFilters; page?: number }>());
export const searchVideosSuccess = createAction('[Video] Search Videos Success', props<{ videos: Video[]; totalPages: number }>());
export const searchVideosFailure = createAction('[Video] Search Videos Failure', props<{ error: string }>());
export const clearSearchResults = createAction('[Video] Clear Search Results');

// Set selected video
export const setSelectedVideo = createAction('[Video] Set Selected Video', props<{ video: Video | null }>());

// Clear errors
export const clearVideoError = createAction('[Video] Clear Error');
