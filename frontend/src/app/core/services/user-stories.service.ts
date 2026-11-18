import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Page, UserStory, UserStoryRequest } from '../models/domain';

@Injectable({ providedIn: 'root' })
export class UserStoriesService {
  constructor(private http: HttpClient) {}

  list(projectId: number | string): Observable<Page<UserStory>> {
    return this.http.get<Page<UserStory>>(
      `${environment.apiUrl}/projects/${projectId}/productbacklog/userstories`
    );
  }

  get(projectId: number | string, id: number | string): Observable<UserStory> {
    return this.http.get<UserStory>(
      `${environment.apiUrl}/projects/${projectId}/productbacklog/userstories/${id}`
    );
  }

  create(projectId: number | string, dto: UserStoryRequest): Observable<UserStory> {
    return this.http.post<UserStory>(
      `${environment.apiUrl}/projects/${projectId}/productbacklog/userstories`,
      dto
    );
  }

  update(
    projectId: number | string,
    id: number | string,
    dto: UserStoryRequest
  ): Observable<UserStory> {
    return this.http.put<UserStory>(
      `${environment.apiUrl}/projects/${projectId}/productbacklog/userstories/${id}`,
      dto
    );
  }

  /** Changes only the status; other fields (epic, priority...) are kept. */
  updateStatus(projectId: number | string, id: number | string, status: string): Observable<UserStory> {
    return this.http.patch<UserStory>(
      `${environment.apiUrl}/projects/${projectId}/productbacklog/userstories/${id}/status`,
      { status }
    );
  }

  delete(projectId: number | string, id: number | string): Observable<void> {
    return this.http.delete<void>(
      `${environment.apiUrl}/projects/${projectId}/productbacklog/userstories/${id}`
    );
  }
}
