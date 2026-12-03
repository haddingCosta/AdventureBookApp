export interface BookSectionDraft {
    sectionNumber: number;
    type: 'BEGIN' | 'NODE' | 'END' | string;
    content: string;
    options: BookChoiceDraft[];
  }
  
  export interface BookChoiceDraft {
    text: string;
    gotoId: number | null;
    consequenceType?: string | null;
    consequenceValue?: string | number | null;
    consequenceText?: string | null;
  }
  
  export interface BookDraft {
    title: string;
    author: string;
    description?: string;
    difficulty?: string;
    isPublished?: boolean;
    sections: BookSectionDraft[];
  }
  
  /**
   * Validates an adventure book draft against structural and gameplay rules.
   * Returns a list of human-readable validation errors (empty when valid).
   */
  export function ValidateAdventureBookDraft(book: BookDraft): string[] {
    const errors: string[] = [];
  
    if (!book.title?.trim()) {
      errors.push('Book title is required.');
    }
  
    if (!book.author?.trim()) {
      errors.push('Book author is required.');
    }
  
    const sections = book.sections ?? [];
    if (sections.length === 0) {
      errors.push('Book must contain at least one section.');
      return errors;
    }
  
    const beginSections = sections.filter((s) => s.type?.toUpperCase() === 'BEGIN');
    if (beginSections.length !== 1) {
      errors.push(
        `Book must have exactly one BEGIN section (found ${beginSections.length}).`
      );
    }
  
    const endSections = sections.filter((s) => s.type?.toUpperCase() === 'END');
    if (endSections.length < 1) {
      errors.push('Book must have at least one END section.');
    }
  
    const validSectionNumbers = new Set<number>();
    const seenNumbers = new Set<number>();
  
    for (const section of sections) {
      if (section.sectionNumber == null || Number.isNaN(Number(section.sectionNumber))) {
        errors.push('Every section must have a valid numeric section number.');
        continue;
      }
  
      const secNum = Number(section.sectionNumber);
      if (seenNumbers.has(secNum)) {
        errors.push(`Duplicate section number found: ${secNum}.`);
      }
      seenNumbers.add(secNum);
      validSectionNumbers.add(secNum);
  
      if (!section.content || !section.content.trim()) {
        errors.push(`Section #${secNum} cannot have empty content.`);
      }
    }
  
    for (const section of sections) {
      const secNum = Number(section.sectionNumber);
      const isEnd = section.type?.toUpperCase() === 'END';
      const options = section.options ?? [];
  
      if (!isEnd && options.length === 0) {
        errors.push(`Non-ending section #${secNum} must have at least one choice.`);
      }
  
      for (const option of options) {
        if (!option.text || !option.text.trim()) {
          errors.push(`A choice in section #${secNum} is missing description text.`);
        }
  
        if (option.gotoId == null || !validSectionNumbers.has(Number(option.gotoId))) {
          errors.push(
            `Choice "${option.text || '(unnamed)'}" in section #${secNum} has an invalid target section ID (${option.gotoId ?? 'none'}).`
          );
        }
  
        const hasType = Boolean(option.consequenceType && option.consequenceType.trim());
        const rawVal =
          option.consequenceValue !== undefined && option.consequenceValue !== null
            ? String(option.consequenceValue).trim()
            : '';
  
        if (hasType) {
          const numericVal = Number(rawVal);
          if (!rawVal || Number.isNaN(numericVal) || numericVal <= 0) {
            errors.push(
              `Choice "${option.text || '(unnamed)'}" in section #${secNum} requires a positive numeric consequence value.`
            );
          }
        } else if (rawVal) {
          errors.push(
            `Choice "${option.text || '(unnamed)'}" in section #${secNum} has a consequence value without a consequence type.`
          );
        }
      }
    }
  
    return errors;
  }