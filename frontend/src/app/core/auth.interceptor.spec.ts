import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { authInterceptor } from './auth.interceptor';
import { SessionService } from './session.service';

describe('authInterceptor', () => {
  let http: HttpClient;
  let backend: HttpTestingController;
  let session: SessionService;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: '**', children: [] }]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpClient);
    backend = TestBed.inject(HttpTestingController);
    session = TestBed.inject(SessionService);
    session.login('a@example.com', 'password').subscribe();
    backend.expectOne('/api/auth/login').flush({
      token: 'abc',
      expiresAt: new Date(Date.now() + 60_000).toISOString(),
      fullName: 'Ayşe',
      role: 'PATIENT',
    });
  });

  it('sends the token to the API but nowhere else', () => {
    http.get('/api/treatments').subscribe();
    http.get('https://example.com/data').subscribe();

    expect(backend.expectOne('/api/treatments').request.headers.get('Authorization')).toBe(
      'Bearer abc',
    );
    expect(backend.expectOne('https://example.com/data').request.headers.has('Authorization')).toBe(
      false,
    );
  });

  it('signs out when the token is rejected', () => {
    http.get('/api/treatments').subscribe({ error: () => undefined });
    backend.expectOne('/api/treatments').flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(session.current()).toBeNull();
    expect(sessionStorage.length).toBe(0);
  });
});
