import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { authGuard } from './auth.guard';
import { AuthService } from '../services/auth.service';

describe('authGuard', () => {
  let authService: AuthService;
  let router: Router;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        AuthService,
        { provide: Router, useValue: { navigate: jasmine.createSpy('navigate') } },
      ],
    });
    authService = TestBed.inject(AuthService);
    router = TestBed.inject(Router);
  });

  it('should allow access when a user is logged in', () => {
    localStorage.setItem('auth_token', 't');
    localStorage.setItem('auth_user', JSON.stringify({ username: 'u', roles: ['ROLE_USER'] }));
    expect(authGuard({} as any, {} as any)).toBeTrue();
  });

  it('should redirect to login when no user is present', () => {
    const result = authGuard({} as any, { url: '/dashboard' } as any);
    expect(result).toBeFalse();
    expect(router.navigate).toHaveBeenCalledWith(['/login'], { queryParams: { returnUrl: '/dashboard' } });
  });
});
