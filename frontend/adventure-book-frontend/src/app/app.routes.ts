import { Routes } from '@angular/router';
import { HomeComponent } from './features/home/home.component';
import { BookListComponent } from './features/book-list/book-list.component';
import { BookFormComponent } from './features/book-form/book-form.component';
import { ImportComponent } from './features/import/import.component';
import { AdventurePlayComponent } from './features/adventure-play/adventure-play.component';
import { PlayBooksComponent } from './features/play-books-list/play-books-list.component';

/**
 * Application route definitions.
 */
export const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'books', component: BookListComponent },
  { path: 'books/new', component: BookFormComponent },
  { path: 'books/edit/:id', component: BookFormComponent },
  { path: 'books/:id/play', component: AdventurePlayComponent },
  { path: 'play-books', component: PlayBooksComponent },
  { path: 'import', component: ImportComponent },
  { path: '**', redirectTo: '' }
];