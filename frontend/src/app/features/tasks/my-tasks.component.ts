import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { UsersService } from '../../core/services/users.service';
import { ToastService } from '../../core/services/toast.service';
import { SpinnerComponent } from '../../shared/spinner/spinner.component';
import { Task } from '../../core/models/domain';
import { STATUS_OPTIONS } from '../../core/models/enums';

@Component({
  selector: 'app-my-tasks',
  standalone: true,
  imports: [CommonModule, RouterLink, SpinnerComponent],
  templateUrl: './my-tasks.component.html',
})
export class MyTasksComponent implements OnInit {
  private usersService = inject(UsersService);
  private toast = inject(ToastService);

  loading = true;
  tasks: Task[] = [];
  statusOptions = STATUS_OPTIONS;

  ngOnInit(): void {
    this.usersService.myTasks().subscribe({
      next: (tasks) => {
        this.tasks = tasks;
        this.loading = false;
      },
      error: (err) => {
        this.toast.error(err.error?.message || err.message || 'Failed to load tasks');
        this.loading = false;
      },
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
}
