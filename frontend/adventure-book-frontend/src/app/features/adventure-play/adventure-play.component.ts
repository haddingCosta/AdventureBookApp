import { Component, OnInit, inject, ChangeDetectorRef} from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { GameplayService, PlaySectionResponseDto } from '@core/services/gameplay.service';

/**
 * Interactive component for reading sections, tracking health, making choices,
 * saving/pausing progression, and restarting an adventure.
 */
@Component({
  selector: 'app-adventure-play',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './adventure-play.component.html',
  styleUrl: './adventure-play.component.scss'
})
export class AdventurePlayComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly gameplayService = inject(GameplayService);
  private readonly cdr = inject(ChangeDetectorRef);

  playState: PlaySectionResponseDto | null = null;
  loading = false;
  errorMessage = '';
  statusMessage = '';
  private bookId!: number;

  ngOnInit(): void {
    const rawId = this.route.snapshot.paramMap.get('id') ?? this.route.snapshot.paramMap.get('bookId');
    this.bookId = Number(rawId);

    if (!this.bookId) {
      this.errorMessage = 'Invalid book identifier.';
      this.cdr.detectChanges();
      return;
    }

    this.loadAdventure();
  }

  /**
   * Starts or resumes the adventure for the active book ID.
   */
  private loadAdventure(): void {
    this.loading = true;
    this.errorMessage = '';
    this.statusMessage = '';
    this.cdr.detectChanges();

    this.gameplayService.startOrResume(this.bookId).subscribe({
      next: (response) => {
        this.playState = response;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Unable to start adventure.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  /**
   * Handles player choice selection and updates the active gameplay state.
   */
  onSelectChoice(choiceId: number): void {
    if (this.loading) {
      return;
    }

    this.loading = true;
    this.errorMessage = '';
    this.statusMessage = '';
    this.cdr.detectChanges();

    this.gameplayService.makeChoice(this.bookId, choiceId).subscribe({
      next: (response) => {
        this.playState = response;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Unable to submit choice.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  /**
   * Explicitly saves current progress and displays confirmation feedback.
   */
  onSave(): void {
    if (this.loading || !this.playState) {
      return;
    }

    this.loading = true;
    this.errorMessage = '';
    this.statusMessage = '';
    this.cdr.detectChanges();

    this.gameplayService.saveProgress(this.bookId).subscribe({
      next: (response) => {
        this.playState = response;
        this.statusMessage = 'Progress saved.';
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Unable to save progress.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  /**
   * Pauses the current playthrough and navigates back to the books list.
   */
  onPause(): void {
    this.router.navigate(['/books']);
  }

  /**
   * Restarts the current adventure from the beginning.
   */
  onRestart(): void {
    if (this.loading) {
      return;
    }

    this.loading = true;
    this.errorMessage = '';
    this.statusMessage = '';
    this.cdr.detectChanges();

    this.gameplayService.restartAdventure(this.bookId).subscribe({
      next: (response) => {
        this.playState = response;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Unable to restart adventure.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  /**
   * Returns true when the player died due to reaching zero health points.
   */
  isPlayerDefeated(): boolean {
    return (this.playState?.healthPoints ?? 10) <= 0;
  }
}