import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { ProfileComponent } from './profile.component';
import { AuthService } from '../../core/services/auth.service';
import { UsersService } from '../../core/services/users.service';
import { ToastService } from '../../core/services/toast.service';
import { environment } from '../../../environments/environment';

describe('ProfileComponent', () => {
  let component: ProfileComponent;
  let fixture: ComponentFixture<ProfileComponent>;
  let httpMock: HttpTestingController;

  const authUser = {
    token: 't',
    type: 'Bearer',
    userId: 1,
    username: 'alice',
    email: 'a@b.c',
    roles: ['ROLE_USER'],
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ProfileComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        ToastService,
        UsersService,
        { provide: AuthService, useValue: { currentUserValue: authUser } },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(ProfileComponent);
    component = fixture.componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should create and load my tasks on init', () => {
    fixture.detectChanges();
    const req = httpMock.expectOne(`${environment.apiUrl}/users/me/tasks`);
    expect(req.request.method).toBe('GET');
    req.flush([]);
    expect(component).toBeTruthy();
    expect(component.tasksLoading).toBeFalse();
  });

  it('blocks password change when fields mismatch', () => {
    component.newPassword = 'short1';
    component.confirmPassword = 'different1';
    component.changePassword();
    expect(component.passwordError).toContain('match');
  });

  it('updates password via UsersService', () => {
    component.newPassword = 'newpassword';
    component.confirmPassword = 'newpassword';
    component.changePassword();
    const req = httpMock.expectOne(`${environment.apiUrl}/users/1`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body.password).toBe('newpassword');
    req.flush({ id: 1, username: 'alice', email: 'a@b.c' });
    expect(component.newPassword).toBe('');
  });
});
