import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

export interface BookSummary {
  id: number;
  title: string;
  author?: string;
  difficulty?: string;
  description?: string;
}

@Component({
  selector: 'app-play-books',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule],
  templateUrl: './play-books-list.component.html',
  styleUrl: './play-books-list.component.scss'
})
export class PlayBooksComponent implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  books = signal<BookSummary[]>([]);
  loading = signal<boolean>(true);
  error = signal<string | null>(null);
  searchQuery = signal<string>('');
  selectedDifficulty = signal<string>('ALL');

  filteredBooks = computed(() => {
    const q = this.searchQuery().trim().toLowerCase();
    const diff = this.selectedDifficulty();

    return this.books().filter((book) => {
      const matchesDifficulty = diff === 'ALL' || (book.difficulty ?? '').toUpperCase() === diff;
      const matchesText =
        !q ||
        (book.title ?? '').toLowerCase().includes(q) ||
        (book.author ?? '').toLowerCase().includes(q);
      return matchesDifficulty && matchesText;
    });
  });

  ngOnInit(): void {
    this.loadBooks();
  }

  loadBooks(): void {
    this.loading.set(true);
    this.error.set(null);

    this.http.get<BookSummary[]>('/api/books').subscribe({
      next: (data) => {
        this.books.set(data ?? []);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Não foi possível carregar a lista de livros.');
        this.loading.set(false);
      }
    });
  }

  playBook(bookId: number): void {
    this.router.navigate(['/books', bookId, 'play']);
  }
}