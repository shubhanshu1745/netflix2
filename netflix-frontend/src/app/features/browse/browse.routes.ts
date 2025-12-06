/**
 * Browse Routes
 * Routes for browse/home feature module
 */
import { Routes } from '@angular/router';

export const BROWSE_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () => import('./home/home.component').then(m => m.HomeComponent)
  },
  {
    path: 'genre/:id',
    loadComponent: () => import('./genre/genre.component').then(m => m.GenreComponent)
  },
  {
    path: 'tv-shows',
    loadComponent: () => import('./tv-shows/tv-shows.component').then(m => m.TvShowsComponent)
  },
  {
    path: 'movies',
    loadComponent: () => import('./movies/movies.component').then(m => m.MoviesComponent)
  },
  {
    path: 'new',
    loadComponent: () => import('./new-popular/new-popular.component').then(m => m.NewPopularComponent)
  }
];
