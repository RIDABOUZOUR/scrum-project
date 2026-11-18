import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Task, TaskRequest } from '../models/domain';

@Injectable({ providedIn: 'root' })
export class TasksService {
  constructor(private http: HttpClient) {}

  list(projectId: number | string, userStoryId: number | string): Observable<Task[]> {
    return this.http.get<Task[]>(
      `${environment.apiUrl}/projects/${projectId}/productbacklog/userstories/${userStoryId}/tasks`
    );
  }

  get(
    projectId: number | string,
    userStoryId: number | string,
    taskId: number | string
  ): Observable<Task> {
    return this.http.get<Task>(
      `${environment.apiUrl}/projects/${projectId}/productbacklog/userstories/${userStoryId}/tasks/${taskId}`
    );
  }

  create(
    projectId: number | string,
    userStoryId: number | string,
    dto: TaskRequest
  ): Observable<Task> {
    return this.http.post<Task>(
      `${environment.apiUrl}/projects/${projectId}/productbacklog/userstories/${userStoryId}/tasks`,
      dto
    );
  }

  update(
    projectId: number | string,
    userStoryId: number | string,
    taskId: number | string,
    dto: TaskRequest
  ): Observable<Task> {
    return this.http.put<Task>(
      `${environment.apiUrl}/projects/${projectId}/productbacklog/userstories/${userStoryId}/tasks/${taskId}`,
      dto
    );
  }

  delete(
    projectId: number | string,
    userStoryId: number | string,
    taskId: number | string
  ): Observable<void> {
    return this.http.delete<void>(
      `${environment.apiUrl}/projects/${projectId}/productbacklog/userstories/${userStoryId}/tasks/${taskId}`
    );
  }
}
