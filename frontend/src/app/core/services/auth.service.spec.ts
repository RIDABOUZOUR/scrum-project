import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { AuthService } from './auth.service';
import { environment } from '../../../environments/environment';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;
  const authUrl = `${environment.apiUrl}/auth`;

  const authResponse = {
    token: 'abc',
    type: 'Bearer',
    userId: 1,
    username: 'alice',
    email: 'a@b.c',
    roles: ['ROLE_USER'],
    expiresIn: 900,
  };

  beforeEach(() => {
    localStorage.setItem('auth_token', 'legacy');
    TestBed.configureTestingModule({
      providers: [AuthService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('removes tokens left in localStorage by older versions', () => {
    expect(localStorage.getItem('auth_token')).toBeNull();
  });

  it('keeps the access token in memory only, and sends cookies on login', () => {
    service.login({ username: 'alice', password: 'pw' }).subscribe();
    const req = httpMock.expectOne(`${authUrl}/login`);
    expect(req.request.method).toBe('POST');
    expect(req.request.withCredentials).toBeTrue();
    req.flush(authResponse);

    expect(service.token).toBe('abc');
    expect(service.currentUserValue?.username).toBe('alice');
    expect(localStorage.getItem('auth_token')).toBeNull();
  });

  it('shares a single refresh request between concurrent callers', () => {
    const tokens: string[] = [];
    service.refresh().subscribe((r) => tokens.push(r.token));
    service.refresh().subscribe((r) => tokens.push(r.token));

    const req = httpMock.expectOne(`${authUrl}/refresh`);
    expect(req.request.withCredentials).toBeTrue();
    req.flush({ ...authResponse, token: 'renewed' });

    expect(tokens).toEqual(['renewed', 'renewed']);
    expect(service.token).toBe('renewed');
  });

  it('restoreSession resolves even when there is no session', async () => {
    const restored = service.restoreSession();
    httpMock.expectOne(`${authUrl}/refresh`).flush({ message: 'expired' }, { status: 401, statusText: 'Unauthorized' });
    await expectAsync(restored).toBeResolved();
    expect(service.currentUserValue).toBeNull();
  });

  it('logout revokes the refresh token on the server and clears the session', () => {
    service.login({ username: 'alice', password: 'pw' }).subscribe();
    httpMock.expectOne(`${authUrl}/login`).flush(authResponse);

    service.logout();

    const req = httpMock.expectOne(`${authUrl}/logout`);
    expect(req.request.withCredentials).toBeTrue();
    req.flush(null, { status: 204, statusText: 'No Content' });
    expect(service.token).toBeNull();
    expect(service.currentUserValue).toBeNull();
  });
});
