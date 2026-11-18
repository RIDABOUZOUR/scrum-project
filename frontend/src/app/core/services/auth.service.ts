import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, catchError, finalize, firstValueFrom, map, of, shareReplay, tap } from 'rxjs';
import { AuthResponse, LoginRequest, RegisterRequest } from '../models/auth.models';
import { environment } from '../../../environments/environment';

/**
 * Session handling.
 *
 * - The access token (short-lived JWT) lives in memory only, never in localStorage,
 *   so an XSS payload cannot read a long-lived credential from storage.
 * - The refresh token is an HttpOnly cookie set by the backend on /api/auth; scripts cannot read it.
 *   `restoreSession()` uses it at startup, and the error interceptor uses `refresh()` on a 401.
 */
@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly authUrl = `${environment.apiUrl}/auth`;
  /** Cookies must be sent to /api/auth even when the API is on another origin (ng serve). */
  private readonly withCredentials = { withCredentials: true };

  private accessToken: string | null = null;
  private refreshInFlight$: Observable<AuthResponse> | null = null;

  private currentUserSubject = new BehaviorSubject<AuthResponse | null>(null);
  public currentUser$ = this.currentUserSubject.asObservable();

  constructor(private http: HttpClient) {
    // Tokens were stored in localStorage by previous versions: remove them.
    try {
      localStorage.removeItem('auth_token');
      localStorage.removeItem('auth_user');
    } catch {
      /* storage unavailable: nothing to clean */
    }
  }

  public get currentUserValue(): AuthResponse | null {
    return this.currentUserSubject.value;
  }

  public get token(): string | null {
    return this.accessToken;
  }

  login(request: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.authUrl}/login`, request, this.withCredentials).pipe(
      tap(response => this.setSession(response))
    );
  }

  register(request: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.authUrl}/register`, request, this.withCredentials).pipe(
      tap(response => this.setSession(response))
    );
  }

  /**
   * Exchanges the refresh cookie for a new access token. Concurrent callers share one request,
   * so a burst of 401s triggers a single refresh (the backend rotates the token on every call).
   */
  refresh(): Observable<AuthResponse> {
    if (!this.refreshInFlight$) {
      this.refreshInFlight$ = this.http.post<AuthResponse>(`${this.authUrl}/refresh`, {}, this.withCredentials).pipe(
        tap(response => this.setSession(response)),
        finalize(() => (this.refreshInFlight$ = null)),
        shareReplay(1)
      );
    }
    return this.refreshInFlight$;
  }

  /** Called once at startup: restores the session from the refresh cookie, if any. Never rejects. */
  restoreSession(): Promise<void> {
    return firstValueFrom(
      this.refresh().pipe(
        map(() => undefined),
        catchError(() => of(undefined))
      )
    );
  }

  /** Revokes the refresh token on the server and forgets the local session. */
  logout(): void {
    this.http.post<void>(`${this.authUrl}/logout`, {}, this.withCredentials).subscribe({ error: () => {} });
    this.clearSession();
  }

  /** Forgets the local session without calling the server (e.g. after a failed refresh). */
  clearSession(): void {
    this.accessToken = null;
    this.currentUserSubject.next(null);
  }

  private setSession(response: AuthResponse): void {
    if (response && response.token) {
      this.accessToken = response.token;
      this.currentUserSubject.next(response);
    }
  }
}
