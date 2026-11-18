import { Routes } from '@angular/router';
import { LoginComponent } from './features/auth/login/login.component';
import { RegisterComponent } from './features/auth/register/register.component';
import { DashboardComponent } from './features/dashboard/dashboard.component';
import { LayoutComponent } from './core/layout/layout.component';
import { ProjectsListComponent } from './features/projects/projects-list.component';
import { ProjectFormComponent } from './features/projects/project-form.component';
import { ProjectDetailComponent } from './features/projects/project-detail.component';
import { UsersListComponent } from './features/users/users-list.component';
import { UserFormComponent } from './features/users/user-form.component';
import { MyTasksComponent } from './features/tasks/my-tasks.component';
import { SprintBoardComponent } from './features/sprints/sprint-board.component';
import { BacklogComponent } from './features/backlog/backlog.component';
import { ProfileComponent } from './features/users/profile.component';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  {
    path: '',
    component: LayoutComponent,
    canActivate: [authGuard],
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard', component: DashboardComponent },
      { path: 'projects', component: ProjectsListComponent },
      { path: 'projects/new', component: ProjectFormComponent },
      { path: 'projects/:id', component: ProjectDetailComponent },
      { path: 'projects/:id/edit', component: ProjectFormComponent },
      { path: 'projects/:id/backlog', component: BacklogComponent },
      { path: 'projects/:id/sprints/:sprintId/board', component: SprintBoardComponent },
      { path: 'my-tasks', component: MyTasksComponent },
      { path: 'profile', component: ProfileComponent },
      { path: 'users', component: UsersListComponent, canActivate: [roleGuard(['ROLE_ADMIN'])] },
      { path: 'users/new', component: UserFormComponent, canActivate: [roleGuard(['ROLE_ADMIN'])] },
      { path: 'users/:id/edit', component: UserFormComponent, canActivate: [roleGuard(['ROLE_ADMIN'])] },
    ],
  },
  { path: '**', redirectTo: '' },
];
