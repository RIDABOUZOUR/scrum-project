import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Epic, EpicDetails, EpicRequest, Page } from '../models/domain';

@Injectable({ providedIn: 'root' })
export class EpicsService {
  constructor(private http: HttpClient) {}

  list(projectId: number | string): Observable<Page<Epic>> {
    return this.http.get<Page<Epic>>(
      `${environment.apiUrl}/projects/${projectId}/productbacklog/epics`
    );
  }

  get(projectId: number | string, id: number | string): Observable<EpicDetails> {
    return this.http.get<EpicDetails>(
      `${environment.apiUrl}/projects/${projectId}/productbacklog/epics/${id}`
    );
  }

  create(projectId: number | string, dto: EpicRequest): Observable<Epic> {
    return this.http.post<Epic>(
      `${environment.apiUrl}/projects/${projectId}/productbacklog/epics`,
      dto
    );
  }

  delete(projectId: number | string, id: number | string): Observable<void> {
    return this.http.delete<void>(
      `${environment.apiUrl}/projects/${projectId}/productbacklog/epics/${id}`
    );
  }

  update(projectId: number | string, id: number | string, dto: EpicRequest): Observable<Epic> {
    return this.http.put<Epic>(
      `${environment.apiUrl}/projects/${projectId}/productbacklog/epics/${id}`,
      dto
    );
  }
}
