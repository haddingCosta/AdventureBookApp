import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BookResponseDto } from '@core/models/book-response.dto';

export interface UserProgress {
  // Current health points of the user in the adventure
  healthPoints: number;
  // Current section identifier the user is at
  currentSectionId: number;
}

@Injectable({
  providedIn: 'root'
})
export class AdventureService {
  private http = inject(HttpClient);
  private apiUrl = '/api/adventure';
  private apiImportUrl = '/api/import/adventure';

  /**
   * Retrieves user progress for a specific adventure.
   * 
   * @param userId The unique identifier of the user
   * @param adventureId The unique identifier of the adventure
   * @returns An Observable containing user progress data
   */
  getUserProgress(userId: number, adventureId: number): Observable<UserProgress> {
    return this.http.get<UserProgress>(`${this.apiUrl}/progress/${userId}/${adventureId}`);
  }

  /**
   * Uploads an adventure JSON file to be imported into the system.
   * 
   * @param file The JSON file containing adventure data
   * @returns An Observable with the created book response DTO
   */
  importAdventureJson(file: File): Observable<BookResponseDto> {
    const formData = new FormData();
    formData.append('file', file);

    // Angular's HttpClient detects FormData and sets the multipart boundary automatically,
    // as long as no interceptor forces application/json by default.
    return this.http.post<BookResponseDto>(this.apiImportUrl, formData);
  }
}