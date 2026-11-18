import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AddMemberRequest, Epic, Page, ProductBacklog, ProductBacklogDetails, Project, ProjectDetails, ProjectRequest, Sprint } from '../models/domain';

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

  addMember(id: number | string, dto: AddMemberRequest): Observable<void> {
    return this.http.post<void>(`${this.base}/${id}/members`, dto);
  }

  updateMember(id: number | string, userId: number | string, roles: string[]): Observable<void> {
    return this.http.put<void>(`${this.base}/${id}/members/${userId}`, { roles });
  }

  removeMember(id: number | string, userId: number | string): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}/members/${userId}`);
  }

  getBacklog(id: number | string): Observable<ProductBacklog> {
    return this.http.get<ProductBacklog>(`${this.base}/${id}/productbacklog`);
  }

  getBacklogDetails(id: number | string): Observable<ProductBacklogDetails> {
    return this.http.get<ProductBacklogDetails>(`${this.base}/${id}/productbacklog/details`);
  }

  getSprints(id: number | string): Observable<Sprint[]> {
    return this.http.get<Sprint[]>(`${this.base}/${id}/sprints`);
  }

  getEpics(id: number | string): Observable<Page<Epic>> {
    return this.http.get<Page<Epic>>(`${this.base}/${id}/productbacklog/epics`);
  }
}
