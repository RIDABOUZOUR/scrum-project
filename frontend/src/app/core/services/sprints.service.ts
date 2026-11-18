import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Sprint, SprintRequest } from '../models/domain';

@Injectable({ providedIn: 'root' })
export class SprintsService {
  constructor(private http: HttpClient) {}

  list(projectId: number | string): Observable<Sprint[]> {
    return this.http.get<Sprint[]>(`${environment.apiUrl}/projects/${projectId}/sprints`);
  }

  get(projectId: number | string, id: number | string): Observable<Sprint> {
    return this.http.get<Sprint>(`${environment.apiUrl}/projects/${projectId}/sprints/${id}`);
  }

  create(projectId: number | string, dto: SprintRequest): Observable<Sprint> {
    return this.http.post<Sprint>(
      `${environment.apiUrl}/projects/${projectId}/sprints`,
      dto
    );
  }

  update(
    projectId: number | string,
    id: number | string,
    dto: SprintRequest
  ): Observable<Sprint> {
    return this.http.put<Sprint>(
      `${environment.apiUrl}/projects/${projectId}/sprints/${id}`,
      dto
    );
  }

  start(projectId: number | string, id: number | string): Observable<Sprint> {
    return this.http.post<Sprint>(
      `${environment.apiUrl}/projects/${projectId}/sprints/${id}/start`,
      {}
    );
  }

  complete(projectId: number | string, id: number | string): Observable<Sprint> {
    return this.http.post<Sprint>(
      `${environment.apiUrl}/projects/${projectId}/sprints/${id}/complete`,
      {}
    );
  }

  delete(projectId: number | string, id: number | string): Observable<void> {
    return this.http.delete<void>(
      `${environment.apiUrl}/projects/${projectId}/sprints/${id}`
    );
  }
}
