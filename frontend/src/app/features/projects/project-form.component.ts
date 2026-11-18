import { Component, inject, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { NgClass } from '@angular/common';
import { ProjectsService } from '../../core/services/projects.service';

@Component({
  selector: 'app-project-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, NgClass],
  templateUrl: './project-form.component.html',
})
export class ProjectFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private projectsService = inject(ProjectsService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);

  projectForm: FormGroup = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(100)]],
    description: ['', [Validators.required, Validators.maxLength(500)]],
    startDate: ['', Validators.required],
    endDate: ['', Validators.required],
  });

  loading = false;
  submitted = false;
  error = '';
  isEdit = false;
  id: number | null = null;

  today = new Date().toISOString().split('T')[0];

  get f() {
    return this.projectForm.controls;
  }

  get startDateValue(): string {
    return this.projectForm.get('startDate')?.value || '';
  }

  ngOnInit(): void {
    const param = this.route.snapshot.paramMap.get('id');
    if (param) {
      this.isEdit = true;
      this.id = Number(param);
      this.projectsService.get(this.id).subscribe({
        next: (project) =>
          this.projectForm.patchValue({
            name: project.name,
            description: project.description,
            startDate: project.startDate,
            endDate: project.endDate,
          }),
        error: (err) => (this.error = err.error?.message || err.message || 'Failed to load project'),
      });
    }
  }

  onSubmit(): void {
    this.submitted = true;
    this.error = '';
    if (this.projectForm.invalid) {
      return;
    }

    this.loading = true;
    const obs = this.isEdit
      ? this.projectsService.update(this.id!, this.projectForm.value)
      : this.projectsService.create(this.projectForm.value);

    obs.subscribe({
      next: (project) => this.router.navigate(['/projects', project.id]),
      error: (err) => {
        this.error = err.error?.message || err.error?.error || err.message || 'Failed to save project';
        this.loading = false;
      },
    });
  }
}
