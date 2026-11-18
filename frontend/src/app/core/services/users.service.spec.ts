import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { UsersService } from './users.service';
import { environment } from '../../../environments/environment';

describe('UsersService', () => {
  let service: UsersService;
  let httpMock: HttpTestingController;
  const base = `${environment.apiUrl}/users`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [UsersService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(UsersService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('lists users', () => {
    service.list().subscribe();
    const req = httpMock.expectOne(`${base}?page=0&size=100`);
    expect(req.request.method).toBe('GET');
    req.flush({ content: [], page: 0, size: 100, totalElements: 0, totalPages: 0 });
  });

  it('loads the user directory', () => {
    service.directory().subscribe((users) => expect(users[0].username).toBe('bob'));
    const req = httpMock.expectOne(`${base}/directory`);
    expect(req.request.method).toBe('GET');
    req.flush([{ id: 7, username: 'bob' }]);
  });

  it('updates a user with password', () => {
    service.update(7, { username: 'bob', email: 'b@c.d', password: 'secret12' }).subscribe();
    const req = httpMock.expectOne(`${base}/7`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body.password).toBe('secret12');
    req.flush({ id: 7, username: 'bob', email: 'b@c.d' });
  });

  it('fetches my tasks', () => {
    service.myTasks().subscribe();
    const req = httpMock.expectOne(`${base}/me/tasks`);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });
});
