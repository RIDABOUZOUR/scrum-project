import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ProjectsService } from '../../core/services/projects.service';
import { Epic, ProjectDetails, Sprint, UserStory } from '../../core/models/domain';

@Component({
  selector: 'app-project-detail',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './project-detail.component.html',
})
export class ProjectDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private projectsService = inject(ProjectsService);

  id!: number;
  loading = true;
  error = '';
  project: ProjectDetails | null = null;
  stories: UserStory[] = [];
  epics: Epic[] = [];
  sprints: Sprint[] = [];

  ngOnInit(): void {
    this.id = Number(this.route.snapshot.paramMap.get('id'));
    this.load();
  }

  load(): void {
    this.loading = true;
    forkJoin({
      project: this.projectsService.get(this.id),
      backlog: this.projectsService.getBacklogDetails(this.id),
      epics: this.projectsService.getEpics(this.id),
      sprints: this.projectsService.getSprints(this.id),
    }).subscribe({
      next: ({ project, backlog, epics, sprints }) => {
        this.project = project;
        this.stories = backlog.userStories ?? [];
        this.epics = epics.content ?? [];
        this.sprints = sprints ?? [];
        this.loading = false;
      },
      error: (err) => {
        this.error = err.error?.message || err.message || 'Failed to load project';
        this.loading = false;
      },
    });
  }

  deleteProject(): void {
    if (!confirm('Delete this project? This cannot be undone.')) {
      return;
    }
    this.projectsService.delete(this.id).subscribe({
      next: () => this.router.navigate(['/projects']),
      error: (err) => {
        this.error = err.error?.message || err.message || 'Failed to delete project';
      },
    });
  }

  pretty(value: string | undefined): string {
    if (!value) return '';
    return value
      .toLowerCase()
      .split('_')
      .map((w) => w.charAt(0).toUpperCase() + w.slice(1))
      .join(' ');
  }
}
