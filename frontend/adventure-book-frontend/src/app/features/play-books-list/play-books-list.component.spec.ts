import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PlayBooksComponent } from './play-books-list.component';

describe('PlayBooksListComponent', () => {
  let component: PlayBooksComponent;
  let fixture: ComponentFixture<PlayBooksComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PlayBooksComponent]
    })
      .compileComponents();

    fixture = TestBed.createComponent(PlayBooksComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
