/**
 * Video Reducer
 * NgRx reducer for video state
 */
import { createReducer, on } from '@ngrx/store';
import { Video, VideoRow, Genre } from '../../models/video.model';
import * as VideoActions from './video.actions';

export interface VideoState {
  browseRows: VideoRow[];
  genres: Genre[];
  searchResults: Video[];
  searchTotalPages: number;
  selectedVideo: Video | null;
  isLoading: boolean;
  error: string | null;
}

export const initialState: VideoState = {
  browseRows: [],
  genres: [],
  searchResults: [],
  searchTotalPages: 0,
  selectedVideo: null,
  isLoading: false,
  error: null
};

export const videoReducer = createReducer(
  initialState,
  
  // Browse rows
  on(VideoActions.loadBrowseRows, (state) => ({ ...state, isLoading: true, error: null })),
  on(VideoActions.loadBrowseRowsSuccess, (state, { rows }) => ({ ...state, browseRows: rows, isLoading: false })),
  on(VideoActions.loadBrowseRowsFailure, (state, { error }) => ({ ...state, isLoading: false, error })),
  
  // Video details
  on(VideoActions.loadVideoDetails, (state) => ({ ...state, isLoading: true, error: null })),
  on(VideoActions.loadVideoDetailsSuccess, (state, { video }) => ({ ...state, selectedVideo: video, isLoading: false })),
  on(VideoActions.loadVideoDetailsFailure, (state, { error }) => ({ ...state, isLoading: false, error })),
  
  // Genres
  on(VideoActions.loadGenres, (state) => ({ ...state, isLoading: true })),
  on(VideoActions.loadGenresSuccess, (state, { genres }) => ({ ...state, genres, isLoading: false })),
  on(VideoActions.loadGenresFailure, (state, { error }) => ({ ...state, isLoading: false, error })),
  
  // Search
  on(VideoActions.searchVideos, (state) => ({ ...state, isLoading: true, error: null })),
  on(VideoActions.searchVideosSuccess, (state, { videos, totalPages }) => ({
    ...state, searchResults: videos, searchTotalPages: totalPages, isLoading: false
  })),
  on(VideoActions.searchVideosFailure, (state, { error }) => ({ ...state, isLoading: false, error })),
  on(VideoActions.clearSearchResults, (state) => ({ ...state, searchResults: [], searchTotalPages: 0 })),
  
  // Selected video
  on(VideoActions.setSelectedVideo, (state, { video }) => ({ ...state, selectedVideo: video })),
  
  // Clear error
  on(VideoActions.clearVideoError, (state) => ({ ...state, error: null }))
);
