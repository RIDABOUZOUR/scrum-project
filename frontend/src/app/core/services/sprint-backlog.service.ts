import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { SprintBacklog } from '../models/domain';

@Injectable({ providedIn: 'root' })
export class SprintBacklogService {
  constructor(private http: HttpClient) {}

  get(projectId: number | string, sprintId: number | string): Observable<SprintBacklog> {
    return this.http.get<SprintBacklog>(
      `${environment.apiUrl}/projects/${projectId}/sprints/${sprintId}/backlog`
    );
  }

  addStory(
    projectId: number | string,
    sprintId: number | string,
    storyId: number | string
  ): Observable<SprintBacklog> {
    return this.http.post<SprintBacklog>(
      `${environment.apiUrl}/projects/${projectId}/sprints/${sprintId}/backlog/stories/${storyId}`,
      {}
    );
  }

  removeStory(
    projectId: number | string,
    sprintId: number | string,
    storyId: number | string
  ): Observable<SprintBacklog> {
    return this.http.delete<SprintBacklog>(
      `${environment.apiUrl}/projects/${projectId}/sprints/${sprintId}/backlog/stories/${storyId}`
    );
  }
}
