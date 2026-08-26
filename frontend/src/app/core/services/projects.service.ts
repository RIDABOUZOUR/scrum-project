import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Page, Project, ProjectDetails, ProjectRequest } from '../models/domain';

@Injectable({ providedIn: 'root' })
export class ProjectsService {
  private readonly base = `${environment.apiUrl}/projects`;

  constructor(private http: HttpClient) {}

  list(page = 0, size = 100): Observable<Page<Project>> {
    return this.http.get<Page<Project>>(this.base, {
      params: { page: page.toString(), size: size.toString() },
    });
  }

  get(id: number | string): Observable<ProjectDetails> {
    return this.http.get<ProjectDetails>(`${this.base}/${id}`);
  }

  create(request: ProjectRequest): Observable<Project> {
    return this.http.post<Project>(this.base, request);
  }

  update(id: number | string, request: ProjectRequest): Observable<Project> {
    return this.http.put<Project>(`${this.base}/${id}`, request);
  }

  delete(id: number | string): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }

  getBacklog(id: number | string): Observable<{ id: number; projectId: number; userStoriesCount: number }> {
    return this.http.get<{ id: number; projectId: number; userStoriesCount: number }>(
      `${this.base}/${id}/productbacklog`
    );
  }

  getBacklogDetails(id: number | string): Observable<{ id: number; projectId: number; userStories: any[] }> {
    return this.http.get<{ id: number; projectId: number; userStories: any[] }>(
      `${this.base}/${id}/productbacklog/details`
    );
  }

  getSprints(id: number | string): Observable<any[]> {
    return this.http.get<any[]>(`${this.base}/${id}/sprints`);
  }

  getEpics(id: number | string): Observable<{ content: any[] }> {
    return this.http.get<{ content: any[] }>(`${this.base}/${id}/productbacklog/epics`);
  }
}
