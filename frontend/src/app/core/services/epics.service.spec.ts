import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { EpicsService } from './epics.service';
import { environment } from '../../../environments/environment';

describe('EpicsService', () => {
  let service: EpicsService;
  let httpMock: HttpTestingController;
  const base = `${environment.apiUrl}/projects/3/productbacklog/epics`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [EpicsService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(EpicsService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('lists epics', () => {
    service.list(3).subscribe();
    const req = httpMock.expectOne(base);
    expect(req.request.method).toBe('GET');
    req.flush({ content: [], page: 0, size: 100, totalElements: 0, totalPages: 0 });
  });

  it('gets a single epic', () => {
    service.get(3, 9).subscribe();
    const req = httpMock.expectOne(`${base}/9`);
    expect(req.request.method).toBe('GET');
    req.flush({ id: 9, title: 'Epic', userStories: [] });
  });

  it('creates an epic', () => {
    service.create(3, { title: 'New' }).subscribe();
    const req = httpMock.expectOne(base);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ title: 'New' });
    req.flush({ id: 1, title: 'New' });
  });

  it('updates an epic', () => {
    service.update(3, 9, { title: 'Edited' }).subscribe();
    const req = httpMock.expectOne(`${base}/9`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual({ title: 'Edited' });
    req.flush({ id: 9, title: 'Edited' });
  });

  it('deletes an epic', () => {
    service.delete(3, 9).subscribe();
    const req = httpMock.expectOne(`${base}/9`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});
