import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Page, Task, User, UserDetails, UserRequest, UserSummary } from '../models/domain';

@Injectable({ providedIn: 'root' })
export class UsersService {
  private readonly base = `${environment.apiUrl}/users`;

  constructor(private http: HttpClient) {}

  list(page = 0, size = 100): Observable<Page<User>> {
    return this.http.get<Page<User>>(this.base, {
      params: { page: page.toString(), size: size.toString() },
    });
  }

  /** Id + username of all users (available to any authenticated user). */
  directory(): Observable<UserSummary[]> {
    return this.http.get<UserSummary[]>(`${this.base}/directory`);
  }

  get(id: number | string): Observable<UserDetails> {
    return this.http.get<UserDetails>(`${this.base}/${id}`);
  }

  create(dto: UserRequest): Observable<User> {
    return this.http.post<User>(this.base, dto);
  }

  update(id: number | string, dto: UserRequest): Observable<User> {
    return this.http.put<User>(`${this.base}/${id}`, dto);
  }

  delete(id: number | string): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }

  /** Changes the authenticated user's password; the current password is required. */
  changeMyPassword(currentPassword: string, newPassword: string): Observable<void> {
    return this.http.put<void>(`${this.base}/me/password`, { currentPassword, newPassword });
  }

  myTasks(): Observable<Task[]> {
    return this.http.get<Task[]>(`${this.base}/me/tasks`);
  }
}
