/**
 * Video Effects
 * NgRx effects for video side effects
 */
import { Injectable, inject } from '@angular/core';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { of } from 'rxjs';
import { map, exhaustMap, catchError } from 'rxjs/operators';
import { VideoService } from '../../services/video.service';
import * as VideoActions from './video.actions';

@Injectable()
export class VideoEffects {
  private actions$ = inject(Actions);
  private videoService = inject(VideoService);

  // Load browse rows
  loadBrowseRows$ = createEffect(() =>
    this.actions$.pipe(
      ofType(VideoActions.loadBrowseRows),
      exhaustMap(() =>
        this.videoService.getBrowseRows().pipe(
          map(rows => VideoActions.loadBrowseRowsSuccess({ rows })),
          catchError(error => of(VideoActions.loadBrowseRowsFailure({ error: error.message })))
        )
      )
    )
  );

  // Load video details
  loadVideoDetails$ = createEffect(() =>
    this.actions$.pipe(
      ofType(VideoActions.loadVideoDetails),
      exhaustMap(({ videoId }) =>
        this.videoService.getVideoById(videoId).pipe(
          map(video => VideoActions.loadVideoDetailsSuccess({ video })),
          catchError(error => of(VideoActions.loadVideoDetailsFailure({ error: error.message })))
        )
      )
    )
  );

  // Load genres
  loadGenres$ = createEffect(() =>
    this.actions$.pipe(
      ofType(VideoActions.loadGenres),
      exhaustMap(() =>
        this.videoService.getGenres().pipe(
          map(genres => VideoActions.loadGenresSuccess({ genres })),
          catchError(error => of(VideoActions.loadGenresFailure({ error: error.message })))
        )
      )
    )
  );

  // Search videos
  searchVideos$ = createEffect(() =>
    this.actions$.pipe(
      ofType(VideoActions.searchVideos),
      exhaustMap(({ filters, page }) =>
        this.videoService.searchVideos(filters, page || 0).pipe(
          map(response => VideoActions.searchVideosSuccess({
            videos: response.content,
            totalPages: response.totalPages
          })),
          catchError(error => of(VideoActions.searchVideosFailure({ error: error.message })))
        )
      )
    )
  );
}
