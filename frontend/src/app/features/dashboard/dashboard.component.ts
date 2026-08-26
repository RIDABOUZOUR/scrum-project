import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ProjectsService } from '../../core/services/projects.service';
import { Project } from '../../core/models/domain';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.component.html',
})
export class DashboardComponent implements OnInit {
  private projectsService = inject(ProjectsService);
  private router = inject(Router);

  loading = true;
  error = '';
  projects: Project[] = [];
  totalProjects = 0;
  totalMembers = 0;
  backlogItems = 0;

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.error = '';
    this.projectsService.list().subscribe({
      next: (page) => {
        this.projects = page.content;
        this.totalProjects = page.totalElements;
        this.totalMembers = this.projects.reduce(
          (sum, p) => sum + (p.memberships?.length ?? 0),
          0
        );

        if (this.projects.length === 0) {
          this.loading = false;
          this.backlogItems = 0;
          return;
        }

        forkJoin(
          this.projects.map((p) => this.projectsService.getBacklog(p.id))
        ).subscribe({
          next: (backlogs) => {
            this.backlogItems = backlogs.reduce(
              (sum, b) => sum + (b.userStoriesCount ?? 0),
              0
            );
            this.loading = false;
          },
          error: () => {
            this.loading = false;
          },
        });
      },
      error: (err) => {
        this.error = err.error?.message || err.message || 'Failed to load dashboard';
        this.loading = false;
      },
    });
  }

  openProject(id: number): void {
    this.router.navigate(['/projects', id]);
  }
}
