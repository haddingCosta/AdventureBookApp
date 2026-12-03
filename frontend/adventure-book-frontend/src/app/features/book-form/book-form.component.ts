import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, FormArray, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { BookService } from '@core/services/book.service';
import { ValidateAdventureBookDraft } from '@core/utils/book-validator.util';

@Component({
  selector: 'app-book-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './book-form.component.html',
  styleUrls: ['./book-form.component.scss']
})
export class BookFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private bookService = inject(BookService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  bookForm!: FormGroup;
  isEditMode: boolean = false;
  bookId?: number;
  errorMessage: string = '';

  ngOnInit(): void {
    this.initForm();

    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.isEditMode = true;
      this.bookId = Number(idParam);
      this.loadBookData(this.bookId);
    }
  }

  /**
   * Initializes the reactive form structure with support for nested sections and options.
   */
  private initForm(): void {
    this.bookForm = this.fb.group({
      title: ['', [Validators.required, Validators.maxLength(100)]],
      author: ['', [Validators.required, Validators.maxLength(100)]],
      description: [''],
      sections: this.fb.array([])
    });
  }

  /**
   * Getter for the sections FormArray.
   */
  get sections(): FormArray {
    return this.bookForm.get('sections') as FormArray;
  }

  /**
   * Getter for the options FormArray of a specific section.
   * @param sectionIndex index of the target section
   */
  getOptions(sectionIndex: number): FormArray {
    return this.sections.at(sectionIndex).get('options') as FormArray;
  }

  /**
   * Adds a new section to the book form.
   */
  protected addSection(): void {
    const nextNumber = this.sections.length + 1;
    const defaultType = this.sections.length === 0 ? 'BEGIN' : 'NODE';

    const sectionGroup = this.fb.group({
      sectionNumber: [nextNumber, [Validators.required]],
      type: [defaultType, [Validators.required]], // 'BEGIN', 'NODE', 'END'
      content: ['', [Validators.required]],
      options: this.fb.array([])
    });

    this.sections.push(sectionGroup);
  }

  /**
   * Removes a section by index.
   * @param index index of the section to remove
   */
  protected removeSection(index: number): void {
    this.sections.removeAt(index);
  }

  /**
   * Adds an option/choice to a specific section.
   * @param sectionIndex index of the target section
   */
  protected addOption(sectionIndex: number): void {
    const optionGroup = this.fb.group({
      text: ['', [Validators.required]],
      gotoId: [1, [Validators.required]]
    });
    this.getOptions(sectionIndex).push(optionGroup);
  }

  /**
   * Removes an option from a specific section.
   * @param sectionIndex index of the section
   * @param optionIndex index of the option to remove
   */
  protected removeOption(sectionIndex: number, optionIndex: number): void {
    this.getOptions(sectionIndex).removeAt(optionIndex);
  }

  /**
   * Loads existing book data when in edit mode.
   * @param id the book ID
   */
  private loadBookData(id: number): void {
    this.bookService.getBookById(id).subscribe({
      next: (book: any) => {
        console.log('Loaded book for edit:', book);

        this.bookForm.patchValue({
          title: book.title,
          author: book.author,
          description: book.description
        });

        // Clear existing sections in form
        this.sections.clear();

        // Populate sections if available in response
        if (book.sections && Array.isArray(book.sections)) {
          book.sections.forEach((sec: any) => {
            const sectionGroup = this.fb.group({
              sectionNumber: [sec.sectionNumber, [Validators.required]],
              type: [sec.type || 'NODE', [Validators.required]],
              content: [sec.content || sec.text || '', [Validators.required]],
              options: this.fb.array([])
            });

            const optionsArray = sectionGroup.get('options') as FormArray;
            
            // Handle both 'options' or legacy choices arrays if present
            const rawOptions = sec.options || sec.choices || [];
            if (Array.isArray(rawOptions)) {
              rawOptions.forEach((opt: any) => {
                optionsArray.push(this.fb.group({
                  text: [opt.text || opt.choiceText || '', [Validators.required]],
                  gotoId: [opt.gotoId || opt.nextSectionNumber || 1, [Validators.required]]
                }));
              });
            }

            this.sections.push(sectionGroup);
          });
        }
      },
      error: (err) => {
        console.error('Error loading book details:', err);
        this.errorMessage = 'Failed to load book details for editing.';
      }
    });
  }

  /**
   * Handles form submission for both Create and Update operations.
   */
  onSubmit(): void {
    if (this.bookForm.invalid) {
      this.bookForm.markAllAsTouched();
      return;
    }

    const payload = this.bookForm.value;

    if (this.isEditMode && this.bookId) {
      this.bookService.updateBook(this.bookId, payload).subscribe({
        next: () => this.router.navigate(['/books']),
        error: (err) => {
          console.error('Error updating book:', err);
          this.errorMessage = err.error?.message || 'Failed to update book.';
        }
      });
    } else {
      this.bookService.createBook(payload).subscribe({
        next: () => this.router.navigate(['/books']),
        error: (err) => {
          console.error('Error creating book:', err);
          this.errorMessage = err.error?.message || 'Failed to create book.';
        }
      });
    }
  }

  /**
   * Navigates back to the main list on cancel.
   */
  onCancel(): void {
    this.router.navigate(['/books']);
  }
}