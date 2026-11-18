import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { UsersService } from '../../core/services/users.service';
import { User } from '../../core/models/domain';

@Component({
  selector: 'app-users-list',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './users-list.component.html',
})
export class UsersListComponent implements OnInit {
  private usersService = inject(UsersService);
  private router = inject(Router);

  users: User[] = [];
  loading = true;
  error = '';

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.usersService.list().subscribe({
      next: (page) => {
        this.users = page.content ?? [];
        this.loading = false;
      },
      error: (err) => {
        this.error = err.error?.message || err.message || 'Failed to load users';
        this.loading = false;
      },
    });
  }

  deleteUser(id: number): void {
    if (!confirm('Delete this user?')) return;
    this.usersService.delete(id).subscribe({
      next: () => this.load(),
      error: (err) => {
        this.error = err.error?.message || err.message || 'Failed to delete user';
      },
    });
  }

  edit(id: number): void {
    this.router.navigate(['/users', id, 'edit']);
  }
}
