import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { roleGuard } from './role.guard';
import { AuthService } from '../services/auth.service';

describe('roleGuard', () => {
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

  function login(roles: string[]) {
    localStorage.setItem('auth_token', 't');
    localStorage.setItem('auth_user', JSON.stringify({ username: 'u', roles }));
  }

  it('should redirect to login when not authenticated', () => {
    expect(roleGuard(['ROLE_ADMIN'])({} as any, {} as any)).toBeFalse();
  });

  it('should allow when the user has the required role', () => {
    login(['ROLE_ADMIN']);
    expect(roleGuard(['ROLE_ADMIN'])({} as any, {} as any)).toBeTrue();
  });

  it('should redirect to dashboard when lacking the required role', () => {
    login(['ROLE_USER']);
    expect(roleGuard(['ROLE_ADMIN'])({} as any, {} as any)).toBeFalse();
    expect(router.navigate).toHaveBeenCalledWith(['/dashboard']);
  });
});
