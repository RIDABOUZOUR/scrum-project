import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ProjectsService } from '../../core/services/projects.service';
import { ToastService } from '../../core/services/toast.service';
import { SpinnerComponent } from '../../shared/spinner/spinner.component';
import { Project } from '../../core/models/domain';

interface ProjectStat {
  project: Project;
  total: number;
  done: number;
  progress: number;
  counts: { todo: number; inProgress: number; done: number };
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink, SpinnerComponent],
  templateUrl: './dashboard.component.html',
})
export class DashboardComponent implements OnInit {
  private projectsService = inject(ProjectsService);
  private router = inject(Router);
  private toast = inject(ToastService);

  loading = true;
  projects: Project[] = [];
  totalProjects = 0;
  totalMembers = 0;
  backlogItems = 0;
  stats: ProjectStat[] = [];

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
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
          this.stats = [];
          return;
        }

        forkJoin(
          this.projects.map((p) => this.projectsService.getBacklogDetails(p.id))
        ).subscribe({
          next: (details) => {
            this.backlogItems = details.reduce(
              (sum, d) => sum + (d.userStories?.length ?? 0),
              0
            );
            this.stats = this.projects.map((project, i) => {
              const stories = details[i].userStories ?? [];
              const total = stories.length;
              const done = stories.filter((s) => s.status === 'DONE').length;
              const inProgress = stories.filter((s) => s.status === 'IN_PROGRESS').length;
              const todo = total - done - inProgress;
              return {
                project,
                total,
                done,
                progress: total === 0 ? 0 : Math.round((done / total) * 100),
                counts: { todo, inProgress, done },
              };
            });
            this.loading = false;
          },
          error: () => {
            this.loading = false;
            this.toast.error('Some project statistics failed to load.');
          },
        });
      },
      error: (err) => {
        this.toast.error(err.error?.message || err.message || 'Failed to load dashboard');
        this.loading = false;
      },
    });
  }

  openProject(id: number): void {
    this.router.navigate(['/projects', id]);
  }

  stackedWidth(count: number, total: number): string {
    if (!total) return '0%';
    return `${(count / total) * 100}%`;
  }
}
