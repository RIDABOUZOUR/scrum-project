import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { authGuard } from './auth.guard';
import { AuthService } from '../services/auth.service';

describe('authGuard', () => {
  let currentUser: unknown = null;
  let router: Router;

  beforeEach(() => {
    currentUser = null;
    TestBed.configureTestingModule({
      providers: [
        { provide: AuthService, useValue: { get currentUserValue() { return currentUser; } } },
        { provide: Router, useValue: { navigate: jasmine.createSpy('navigate') } },
      ],
    });
    router = TestBed.inject(Router);
  });

  const run = (url = '/dashboard') => TestBed.runInInjectionContext(() => authGuard({} as any, { url } as any));

  it('should allow access when a user is logged in', () => {
    currentUser = { username: 'u', roles: ['ROLE_USER'] };
    expect(run()).toBeTrue();
  });

  it('should redirect to login when no user is present', () => {
    expect(run('/dashboard')).toBeFalse();
    expect(router.navigate).toHaveBeenCalledWith(['/login'], { queryParams: { returnUrl: '/dashboard' } });
  });
});
