import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import Keycloak from 'keycloak-js';
import { AppComponent } from '../../app.component';

describe('AppComponent', () => {
  const keycloakMock = {
    logout: jasmine.createSpy('logout')
  };

  beforeEach(async () => {
    keycloakMock.logout.calls.reset();

    await TestBed.configureTestingModule({
      imports: [AppComponent],
      providers: [
        provideRouter([]),
        { provide: Keycloak, useValue: keycloakMock }
      ]
    }).compileComponents();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(AppComponent);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('should render navigation links', () => {
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Adventure Book Platform');
    expect(compiled.textContent).toContain('Library');
    expect(compiled.textContent).toContain('Import Adventure');
  });

  it('should call keycloak logout when logout is triggered', () => {
    const fixture = TestBed.createComponent(AppComponent);
    fixture.componentInstance.logout();
    expect(keycloakMock.logout).toHaveBeenCalled();
  });
});