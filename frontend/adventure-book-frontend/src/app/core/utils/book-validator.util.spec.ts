import { BookDraft, ValidateAdventureBookDraft } from './book-validator.util';

describe('validateAdventureBookDraft', () => {
  const buildValidBook = (): BookDraft => ({
    title: 'The Crystal Caverns',
    author: 'Elena Brightwater',
    sections: [
      {
        sectionNumber: 1,
        type: 'BEGIN',
        content: 'Cave entrance',
        options: [{ text: 'Enter', gotoId: 2, consequenceType: 'LOSE_HEALTH', consequenceValue: 3 }]
      },
      {
        sectionNumber: 2,
        type: 'END',
        content: 'Treasure found',
        options: []
      }
    ]
  });

  it('should return no errors for a valid adventure book', () => {
    expect(ValidateAdventureBookDraft(buildValidBook())).toEqual([]);
  });

  it('should fail when there are zero or multiple BEGIN sections', () => {
    const noBegin = buildValidBook();
    noBegin.sections[0].type = 'NODE';
    expect(ValidateAdventureBookDraft(noBegin).some(e => e.includes('BEGIN'))).toBeTrue();

    const twoBegins = buildValidBook();
    twoBegins.sections[1].type = 'BEGIN';
    expect(ValidateAdventureBookDraft(twoBegins).some(e => e.includes('BEGIN'))).toBeTrue();
  });

  it('should fail when there is no END section', () => {
    const noEnd = buildValidBook();
    noEnd.sections[1].type = 'NODE';
    expect(ValidateAdventureBookDraft(noEnd).some(e => e.includes('END'))).toBeTrue();
  });

  it('should fail when a choice points to a non-existent section', () => {
    const badTarget = buildValidBook();
    badTarget.sections[0].options[0].gotoId = 500;
    expect(ValidateAdventureBookDraft(badTarget).some(e => e.includes('invalid target section ID'))).toBeTrue();
  });

  it('should fail when a non-ending section has no options', () => {
    const noOptions = buildValidBook();
    noOptions.sections[0].options = [];
    expect(ValidateAdventureBookDraft(noOptions).some(e => e.includes('at least one choice'))).toBeTrue();
  });
});