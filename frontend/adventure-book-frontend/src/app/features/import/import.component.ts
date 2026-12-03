import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AdventureService } from '@core/services/adventure.service';

@Component({
  selector: 'app-import',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './import.component.html',
  styleUrls: ['./import.component.scss']
})
export class ImportComponent {
  private adventureService = inject(AdventureService);

  // Stores the selected file from the file input
  protected selectedFile: File | null = null;
  
  // Feedback message displayed to the user after import attempt
  protected uploadMessage: string = '';
  
  // Flag to determine if the feedback message represents an error
  protected isError: boolean = false;

  /**
   * Handles the file selection event from the input.
   * @param event The file input change event
   */
  protected onFileSelected(event: any): void {
    const file: File = event.target.files[0];
    if (file) {
      this.selectedFile = file;
      this.uploadMessage = '';
    }
  }

  /**
   * Submits the selected adventure JSON file to the backend server.
   */
  protected uploadFile(): void {
    if (!this.selectedFile) {
      this.isError = true;
      this.uploadMessage = 'Please select a file before uploading.';
      return;
    }

    this.adventureService.importAdventureJson(this.selectedFile).subscribe({
      next: (response) => {
        this.isError = false;
        this.uploadMessage = 'File uploaded and processed successfully!';
      },
      error: (err) => {
        this.isError = true;
        this.uploadMessage = 'Import failed. Please try again.';
      }
    });
  }
}