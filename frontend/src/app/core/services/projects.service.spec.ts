import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ProjectsService } from './projects.service';
import { environment } from '../../../environments/environment';

describe('ProjectsService', () => {
  let service: ProjectsService;
  let httpMock: HttpTestingController;
  const base = `${environment.apiUrl}/projects`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [ProjectsService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ProjectsService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('lists projects', () => {
    service.list().subscribe();
    const req = httpMock.expectOne(`${base}?page=0&size=100`);
    expect(req.request.method).toBe('GET');
    req.flush({ content: [], page: 0, size: 100, totalElements: 0, totalPages: 0 });
  });

  it('gets backlog details', () => {
    service.getBacklogDetails(2).subscribe();
    const req = httpMock.expectOne(`${base}/2/productbacklog/details`);
    expect(req.request.method).toBe('GET');
    req.flush({ id: 1, projectId: 2, userStories: [] });
  });

  it('updates a member', () => {
    service.updateMember(2, 5, ['ROLE_DEV']).subscribe();
    const req = httpMock.expectOne(`${base}/2/members/5`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual({ roles: ['ROLE_DEV'] });
    req.flush(null);
  });

  it('removes a member', () => {
    service.removeMember(2, 5).subscribe();
    const req = httpMock.expectOne(`${base}/2/members/5`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});
