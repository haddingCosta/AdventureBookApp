import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BookService } from '@core/services/book.service';
import { BookResponseDto } from '@core/models/book-response.dto';
import { Router } from '@angular/router';

@Component({
  selector: 'app-book-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './book-list.component.html',
  styleUrls: ['./book-list.component.scss']
})
export class BookListComponent implements OnInit {
  private bookService = inject(BookService);
  private cdr = inject(ChangeDetectorRef);
  private router = inject(Router);

  books: BookResponseDto[] = [];
  searchTerm: string = '';
  statusFilter: 'ALL' | 'PUBLISHED' | 'DRAFT' = 'ALL';
  currentPage: number = 0;
  pageSize: number = 20;
  totalElements: number = 0;
  totalPages: number = 0;

  ngOnInit(): void {
    this.loadBooks();
  }

  get filteredBooks(): BookResponseDto[] {
    return this.books.filter((book) => {
      const term = this.searchTerm.trim().toLowerCase();
      const matchesSearch =
        !term ||
        book.title?.toLowerCase().includes(term) ||
        book.author?.toLowerCase().includes(term) ||
        book.description?.toLowerCase().includes(term);

      const matchesStatus =
        this.statusFilter === 'ALL' ||
        (this.statusFilter === 'PUBLISHED' && book.isPublished) ||
        (this.statusFilter === 'DRAFT' && !book.isPublished);

      return matchesSearch && matchesStatus;
    });
  }

  loadBooks(): void {
    this.bookService.getPublishedBooks(this.currentPage, this.pageSize).subscribe({
      next: (response: any) => {
        this.books = response.content || (Array.isArray(response) ? response : []);
        this.totalElements = response.totalElements || this.books.length;
        this.totalPages = response.totalPages || 1;
        this.currentPage = response.number || 0;
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Error loading paginated books', err)
    });
  }

  protected onPlayBook(id: number): void {
    this.router.navigate(['/books', id, 'play']);
  }

  protected onCreateBook(): void {
    this.router.navigate(['/books/new']);
  }

  protected onEditBook(id: number): void {
    this.router.navigate(['/books/edit', id]);
  }

  protected onTogglePublish(book: any): void {
    const action = book.isPublished
      ? this.bookService.unpublishBook(book.id)
      : this.bookService.publishBook(book.id);

    action.subscribe({
      next: () => this.loadBooks(),
      error: (err) => console.error('Error toggling publication status', err)
    });
  }
}