import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { ProjectsService } from '../../core/services/projects.service';
import { Project } from '../../core/models/domain';

@Component({
  selector: 'app-projects-list',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './projects-list.component.html',
})
export class ProjectsListComponent implements OnInit {
  private projectsService = inject(ProjectsService);
  private router = inject(Router);

  loading = true;
  error = '';
  projects: Project[] = [];
  deleting = false;

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.projectsService.list().subscribe({
      next: (page) => {
        this.projects = page.content;
        this.loading = false;
      },
      error: (err) => {
        this.error = err.error?.message || err.message || 'Failed to load projects';
        this.loading = false;
      },
    });
  }

  open(id: number): void {
    this.router.navigate(['/projects', id]);
  }

  deleteProject(project: Project): void {
    if (!confirm(`Delete project "${project.name}"? This cannot be undone.`)) {
      return;
    }
    this.deleting = true;
    this.projectsService.delete(project.id).subscribe({
      next: () => this.load(),
      error: (err) => {
        this.error = err.error?.message || err.message || 'Failed to delete project';
        this.deleting = false;
      },
    });
  }
}
