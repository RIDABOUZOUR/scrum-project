import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { UsersService } from '../../core/services/users.service';
import { ToastService } from '../../core/services/toast.service';
import { SpinnerComponent } from '../../shared/spinner/spinner.component';
import { Task } from '../../core/models/domain';
import { STATUS_OPTIONS } from '../../core/models/enums';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, SpinnerComponent],
  templateUrl: './profile.component.html',
})
export class ProfileComponent implements OnInit {
  private authService = inject(AuthService);
  private usersService = inject(UsersService);
  private toast = inject(ToastService);

  statusOptions = STATUS_OPTIONS;

  get user() {
    return this.authService.currentUserValue;
  }

  tasks: Task[] = [];
  tasksLoading = true;

  currentPassword = '';
  newPassword = '';
  confirmPassword = '';
  passwordSaving = false;
  passwordError = '';

  ngOnInit(): void {
    this.loadTasks();
  }

  loadTasks(): void {
    this.tasksLoading = true;
    this.usersService.myTasks().subscribe({
      next: (tasks) => {
        this.tasks = tasks;
        this.tasksLoading = false;
      },
      error: () => (this.tasksLoading = false),
    });
  }

  byStatus(status: string): Task[] {
    return this.tasks.filter((t) => t.status === status);
  }

  pretty(value: string | undefined): string {
    if (!value) return '';
    return value
      .toLowerCase()
      .split('_')
      .map((w) => w.charAt(0).toUpperCase() + w.slice(1))
      .join(' ');
  }

  changePassword(): void {
    this.passwordError = '';
    if (!this.currentPassword) {
      this.passwordError = 'Please enter your current password.';
      return;
    }
    if (!this.newPassword) {
      this.passwordError = 'Please enter a new password.';
      return;
    }
    if (this.newPassword.length < 8) {
      this.passwordError = 'Password must be at least 8 characters.';
      return;
    }
    if (this.newPassword !== this.confirmPassword) {
      this.passwordError = 'Passwords do not match.';
      return;
    }
    this.passwordSaving = true;
    this.usersService
      .changeMyPassword(this.currentPassword, this.newPassword)
      .subscribe({
        next: () => {
          this.passwordSaving = false;
          this.currentPassword = '';
          this.newPassword = '';
          this.confirmPassword = '';
          this.toast.success('Password updated successfully.');
        },
        error: (err) => {
          this.passwordSaving = false;
          this.passwordError = err.error?.message || err.message || 'Failed to update password.';
        },
      });
  }
}
