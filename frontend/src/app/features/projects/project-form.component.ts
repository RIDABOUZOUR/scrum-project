import { Component, inject } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { NgClass } from '@angular/common';
import { ProjectsService } from '../../core/services/projects.service';

@Component({
  selector: 'app-project-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, NgClass],
  templateUrl: './project-form.component.html',
})
export class ProjectFormComponent {
  private fb = inject(FormBuilder);
  private projectsService = inject(ProjectsService);
  private router = inject(Router);

  projectForm: FormGroup = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(100)]],
    description: ['', [Validators.required, Validators.maxLength(500)]],
    startDate: ['', Validators.required],
    endDate: ['', Validators.required],
  });

  loading = false;
  submitted = false;
  error = '';

  today = new Date().toISOString().split('T')[0];

  get f() {
    return this.projectForm.controls;
  }

  get startDateValue(): string {
    return this.projectForm.get('startDate')?.value || '';
  }

  onSubmit(): void {
    this.submitted = true;
    this.error = '';
    if (this.projectForm.invalid) {
      return;
    }

    this.loading = true;
    this.projectsService.create(this.projectForm.value).subscribe({
      next: (project) => this.router.navigate(['/projects', project.id]),
      error: (err) => {
        this.error = err.error?.message || err.error?.error || err.message || 'Failed to create project';
        this.loading = false;
      },
    });
  }
}
