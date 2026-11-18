import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { roleGuard } from './role.guard';
import { AuthService } from '../services/auth.service';

describe('roleGuard', () => {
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

  const run = () => TestBed.runInInjectionContext(() => roleGuard(['ROLE_ADMIN'])({} as any, {} as any));
  const login = (roles: string[]) => (currentUser = { username: 'u', roles });

  it('should redirect to login when not authenticated', () => {
    expect(run()).toBeFalse();
  });

  it('should allow when the user has the required role', () => {
    login(['ROLE_ADMIN']);
    expect(run()).toBeTrue();
  });

  it('should redirect to dashboard when lacking the required role', () => {
    login(['ROLE_USER']);
    expect(run()).toBeFalse();
    expect(router.navigate).toHaveBeenCalledWith(['/dashboard']);
  });
});
