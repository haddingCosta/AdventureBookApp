import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BookResponseDto, PageResponse } from '../models/book-response.dto';

@Injectable({
  providedIn: 'root'
})
export class BookService {
  private apiUrl = '/api/books';

  constructor(private http: HttpClient) {}

  /**
   * Retrieves a paginated list of published books from the backend.
   */
  getPublishedBooks(page: number = 0, size: number = 10): Observable<PageResponse<BookResponseDto>> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    return this.http.get<PageResponse<BookResponseDto>>(this.apiUrl, { params });
  }

  /**
   * Retrieves a specific book by its unique identifier.
   */
  getBookById(id: number): Observable<BookResponseDto> {
    return this.http.get<BookResponseDto>(`${this.apiUrl}/${id}`);
  }

  /**
   * Creates a new book.
   * @param bookDto The book payload to create
   */
  createBook(bookDto: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}`, bookDto);
  }

  /**
   * Updates an existing book by its ID.
   * @param id The book ID
   * @param bookDto The updated book payload
   */
  updateBook(id: number, bookDto: any): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/${id}`, bookDto);
  }

  /**
   * Publishes a book by its ID.
   * @param id The book ID
   */
  publishBook(id: number): Observable<any> {
    return this.http.patch<any>(`${this.apiUrl}/${id}/publish`, {});
  }

  /**
   * Unpublishes a book by its ID.
   * @param id The book ID
   */
  unpublishBook(id: number): Observable<any> {
    return this.http.patch<any>(`${this.apiUrl}/${id}/unpublish`, {});
  }
}