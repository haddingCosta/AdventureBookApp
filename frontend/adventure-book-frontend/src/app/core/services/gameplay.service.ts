import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface GameplayChoiceDto {
  id: number;
  choiceText: string;
  nextSectionNumber: number | null;
  consequenceType: string | null;
  consequenceValue: string | null;
}

export interface PlaySectionResponseDto {
  progressId: number;
  bookId: number;
  bookTitle: string;
  currentSectionNumber: number;
  sectionType: string;
  content: string;
  choices: GameplayChoiceDto[];
  completed: boolean;
  healthPoints: number;
}

/**
 * Service responsible for communicating with the backend adventure gameplay endpoints.
 */
@Injectable({
  providedIn: 'root'
})
export class GameplayService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api/books';

  /**
   * Starts a new playthrough or resumes an existing one for the specified book.
   */
  startOrResume(bookId: number): Observable<PlaySectionResponseDto> {
    return this.http.post<PlaySectionResponseDto>(`${this.baseUrl}/${bookId}/play/start`, {});
  }

  /**
   * Submits a player's choice and returns the updated section state.
   */
  makeChoice(bookId: number, choiceId: number): Observable<PlaySectionResponseDto> {
    return this.http.post<PlaySectionResponseDto>(`${this.baseUrl}/${bookId}/play/choose`, { choiceId });
  }

  /**
   * Explicitly saves the current gameplay progress on the backend.
   */
  saveProgress(bookId: number): Observable<PlaySectionResponseDto> {
    return this.http.post<PlaySectionResponseDto>(`${this.baseUrl}/${bookId}/play/save`, {});
  }

  /**
   * Resets the playthrough back to the starting section and default health points.
   */
  restartAdventure(bookId: number): Observable<PlaySectionResponseDto> {
    return this.http.post<PlaySectionResponseDto>(`${this.baseUrl}/${bookId}/play/restart`, {});
  }
}