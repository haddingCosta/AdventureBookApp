import { Component, OnInit, inject, ChangeDetectionStrategy } from '@angular/core';
import { AdventureService, UserProgress } from '@core/services/adventure.service';

@Component({
    selector: 'app-game',
    imports: [],
    changeDetection: ChangeDetectionStrategy.Eager,
    template: `
    @if (progress) {
      <div class="game-container">
        <h2>Adventure Progress</h2>
        <div class="stats-bar">
          <span>Health Points: <strong>{{ progress.healthPoints }}</strong></span>
          <span>Current Section: <strong>{{ progress.currentSectionId }}</strong></span>
        </div>
      </div>
    }
    `
})
export class GameComponent implements OnInit {
  private adventureService = inject(AdventureService);
  progress: UserProgress | null = null;

  ngOnInit(): void {
    this.adventureService.getUserProgress(1, 1).subscribe({
      next: (data: UserProgress) => this.progress = data,
      error: (err: unknown) => console.error('Failed to load progress', err)
    });
  }
}