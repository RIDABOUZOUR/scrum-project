import { inject } from '@angular/core';
import { Router, CanActivateFn } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const roleGuard = (allowedRoles: string[]): CanActivateFn => {
  return () => {
    const authService = inject(AuthService);
    const router = inject(Router);

    const user = authService.currentUserValue;
    if (!user) {
      router.navigate(['/login']);
      return false;
    }

    const hasRole = (user.roles ?? []).some((r) => allowedRoles.includes(r));
    if (!hasRole) {
      router.navigate(['/dashboard']);
      return false;
    }

    return true;
  };
};
