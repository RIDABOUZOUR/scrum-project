import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { AuthService } from './auth.service';
import { environment } from '../../../environments/environment';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  const authResponse = {
    token: 'abc',
    type: 'Bearer',
    userId: 1,
    username: 'alice',
    email: 'a@b.c',
    roles: ['ROLE_USER'],
  };

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [AuthService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should login and persist the token', () => {
    service.login({ username: 'alice', password: 'pw' }).subscribe();
    const req = httpMock.expectOne(`${environment.apiUrl}/auth/login`);
    expect(req.request.method).toBe('POST');
    req.flush(authResponse);

    expect(localStorage.getItem('auth_token')).toBe('abc');
    expect(service.currentUserValue?.username).toBe('alice');
  });

  it('should clear storage on logout', () => {
    service.login({ username: 'alice', password: 'pw' }).subscribe();
    httpMock.expectOne(`${environment.apiUrl}/auth/login`).flush(authResponse);
    service.logout();
    expect(localStorage.getItem('auth_token')).toBeNull();
    expect(service.currentUserValue).toBeNull();
  });
});
