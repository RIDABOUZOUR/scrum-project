import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { errorInterceptor } from './error.interceptor';
import { AuthService } from '../services/auth.service';

describe('errorInterceptor', () => {
  let http: HttpClient;
  let httpMock: HttpTestingController;
  let auth: jasmine.SpyObj<AuthService>;
  let router: jasmine.SpyObj<Router>;

  beforeEach(() => {
    auth = jasmine.createSpyObj<AuthService>('AuthService', ['refresh', 'clearSession']);
    router = jasmine.createSpyObj<Router>('Router', ['navigate'], { url: '/projects' });
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting(),
        { provide: AuthService, useValue: auth },
        { provide: Router, useValue: router },
      ],
    });
    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('refreshes the token once and replays the request after a 401', () => {
    auth.refresh.and.returnValue(of({ token: 'new-token' } as any));
    let body: unknown;
    http.get('/api/projects').subscribe((b) => (body = b));

    httpMock.expectOne('/api/projects').flush(null, { status: 401, statusText: 'Unauthorized' });
    const retry = httpMock.expectOne('/api/projects');
    expect(retry.request.headers.get('Authorization')).toBe('Bearer new-token');
    retry.flush({ ok: true });

    expect(body).toEqual({ ok: true });
    expect(auth.refresh).toHaveBeenCalledTimes(1);
  });

  it('ends the session and goes to login when the refresh fails', () => {
    auth.refresh.and.returnValue(throwError(() => new Error('expired')));
    let status = 0;
    http.get('/api/projects').subscribe({ error: (e) => (status = e.status) });

    httpMock.expectOne('/api/projects').flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(status).toBe(401);
    expect(auth.clearSession).toHaveBeenCalled();
    expect(router.navigate).toHaveBeenCalledWith(['/login'], { queryParams: { returnUrl: '/projects' } });
  });

  it('does not try to refresh for auth endpoints or other errors', () => {
    http.post('/api/auth/login', {}).subscribe({ error: () => {} });
    httpMock.expectOne('/api/auth/login').flush(null, { status: 401, statusText: 'Unauthorized' });
    http.get('/api/projects/1').subscribe({ error: () => {} });
    httpMock.expectOne('/api/projects/1').flush(null, { status: 403, statusText: 'Forbidden' });

    expect(auth.refresh).not.toHaveBeenCalled();
  });

  it('does not loop when the replayed request is rejected again', () => {
    auth.refresh.and.returnValue(of({ token: 'new-token' } as any));
    let status = 0;
    http.get('/api/projects').subscribe({ error: (e) => (status = e.status) });

    httpMock.expectOne('/api/projects').flush(null, { status: 401, statusText: 'Unauthorized' });
    httpMock.expectOne('/api/projects').flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(status).toBe(401);
    expect(auth.refresh).toHaveBeenCalledTimes(1);
  });
});
