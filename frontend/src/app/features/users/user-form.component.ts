import { Component, inject, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { UsersService } from '../../core/services/users.service';
import { UserRequest } from '../../core/models/domain';

@Component({
  selector: 'app-user-form',
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule, RouterLink],
  templateUrl: './user-form.component.html',
})
export class UserFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private usersService = inject(UsersService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  id: number | null = null;
  form: FormGroup;
  loading = false;
  submitted = false;
  error = '';
  isEdit = false;

  constructor() {
    this.form = this.fb.group({
      username: ['', [Validators.required, Validators.maxLength(50)]],
      email: ['', [Validators.required, Validators.email]],
      password: [''],
    });
  }

  ngOnInit(): void {
    const param = this.route.snapshot.paramMap.get('id');
    if (param) {
      this.isEdit = true;
      this.id = Number(param);
      this.form.get('password')?.clearValidators();
      this.usersService.get(this.id).subscribe({
        next: (user) => this.form.patchValue({ username: user.username, email: user.email }),
        error: (err) => (this.error = err.error?.message || err.message || 'Failed to load user'),
      });
    } else {
      this.form.get('password')?.setValidators([Validators.required, Validators.minLength(8)]);
      this.form.get('password')?.updateValueAndValidity();
    }
  }

  get f() {
    return this.form.controls;
  }

  onSubmit(): void {
    this.submitted = true;
    this.error = '';
    if (this.form.invalid) return;

    const dto: UserRequest = {
      username: this.form.value.username,
      email: this.form.value.email,
    };
    if (this.form.value.password) dto.password = this.form.value.password;

    this.loading = true;
    const obs = this.isEdit
      ? this.usersService.update(this.id!, dto)
      : this.usersService.create(dto);

    obs.subscribe({
      next: () => this.router.navigate(['/users']),
      error: (err) => {
        this.error = err.error?.message || err.error?.error || err.message || 'Failed to save user';
        this.loading = false;
      },
    });
  }
}
