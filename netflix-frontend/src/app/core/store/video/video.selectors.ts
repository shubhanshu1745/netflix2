/**
 * Video Selectors
 * NgRx selectors for accessing video state
 */
import { createFeatureSelector, createSelector } from '@ngrx/store';
import { VideoState } from './video.reducer';

export const selectVideoState = createFeatureSelector<VideoState>('video');

export const selectBrowseRows = createSelector(selectVideoState, (state) => state.browseRows);
export const selectGenres = createSelector(selectVideoState, (state) => state.genres);
export const selectSearchResults = createSelector(selectVideoState, (state) => state.searchResults);
export const selectSearchTotalPages = createSelector(selectVideoState, (state) => state.searchTotalPages);
export const selectSelectedVideo = createSelector(selectVideoState, (state) => state.selectedVideo);
export const selectVideoLoading = createSelector(selectVideoState, (state) => state.isLoading);
export const selectVideoError = createSelector(selectVideoState, (state) => state.error);
