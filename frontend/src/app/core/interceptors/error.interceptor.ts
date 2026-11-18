import { HttpContextToken, HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, switchMap, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';

/** Marks a request already replayed after a refresh, so it is never retried twice. */
const RETRIED = new HttpContextToken<boolean>(() => false);

/**
 * On a 401 from the API, renews the access token once with the refresh cookie and replays the request.
 * If the refresh fails, the session is over: clear it and go to the login page.
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      const isAuthEndpoint = req.url.includes('/auth/');
      if (error.status !== 401 || isAuthEndpoint || req.context.get(RETRIED)) {
        return throwError(() => error);
      }

      return authService.refresh().pipe(
        catchError(() => {
          authService.clearSession();
          router.navigate(['/login'], { queryParams: { returnUrl: router.url } });
          return throwError(() => error);
        }),
        switchMap((session) =>
          next(
            req.clone({
              setHeaders: { Authorization: `Bearer ${session.token}` },
              context: req.context.set(RETRIED, true),
            })
          )
        )
      );
    })
  );
};
