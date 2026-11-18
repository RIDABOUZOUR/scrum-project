import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { SprintsService } from '../../core/services/sprints.service';
import { SprintBacklogService } from '../../core/services/sprint-backlog.service';
import { UserStoriesService } from '../../core/services/user-stories.service';
import { ToastService } from '../../core/services/toast.service';
import { SpinnerComponent } from '../../shared/spinner/spinner.component';
import { Sprint, UserStory } from '../../core/models/domain';
import { STATUS_OPTIONS } from '../../core/models/enums';

@Component({
  selector: 'app-sprint-board',
  standalone: true,
  imports: [CommonModule, RouterLink, SpinnerComponent],
  templateUrl: './sprint-board.component.html',
})
export class SprintBoardComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private sprintsService = inject(SprintsService);
  private sprintBacklogService = inject(SprintBacklogService);
  private userStoriesService = inject(UserStoriesService);
  private toast = inject(ToastService);

  projectId!: number;
  sprintId!: number;
  loading = true;
  sprint: Sprint | null = null;
  stories: UserStory[] = [];
  statusOptions = STATUS_OPTIONS;

  readonly radius = 40;
  readonly circumference = 2 * Math.PI * 40;

  ngOnInit(): void {
    this.projectId = Number(this.route.snapshot.paramMap.get('id'));
    this.sprintId = Number(this.route.snapshot.paramMap.get('sprintId'));
    this.load();
  }

  load(): void {
    this.loading = true;
    this.sprintsService.get(this.projectId, this.sprintId).subscribe({
      next: (sprint) => {
        this.sprint = sprint;
        this.sprintBacklogService.get(this.projectId, this.sprintId).subscribe({
          next: (sb) => {
            this.stories = sb.userStories ?? [];
            this.loading = false;
          },
          error: (err) => this.fail(err),
        });
      },
      error: (err) => this.fail(err),
    });
  }

  private fail(err: any): void {
    this.toast.error(err.error?.message || err.message || 'Failed to load sprint board');
    this.loading = false;
  }

  get total(): number {
    return this.stories.length;
  }

  get done(): number {
    return this.stories.filter((s) => s.status === 'DONE').length;
  }

  get inProgress(): number {
    return this.stories.filter((s) => s.status === 'IN_PROGRESS').length;
  }

  get todo(): number {
    return this.total - this.done - this.inProgress;
  }

  get progress(): number {
    return this.total === 0 ? 0 : Math.round((this.done / this.total) * 100);
  }

  get gaugeOffset(): number {
    return this.circumference * (1 - (this.total === 0 ? 0 : this.done / this.total));
  }

  donutSegments(): { dash: string; offset: number; color: string }[] {
    const counts = [
      { count: this.todo, color: '#64748b' },
      { count: this.inProgress, color: '#f59e0b' },
      { count: this.done, color: '#10b981' },
    ];
    let cumulative = 0;
    return counts.map(({ count, color }) => {
      const len = this.total === 0 ? 0 : (count / this.total) * this.circumference;
      const seg = { dash: `${len} ${this.circumference - len}`, offset: -cumulative, color };
      cumulative += len;
      return seg;
    });
  }

  byStatus(status: string): UserStory[] {
    return this.stories.filter((s) => s.status === status);
  }

  move(story: UserStory, status: string): void {
    if (story.status === status) return;
    this.userStoriesService.update(this.projectId, story.id, { description: story.description, priority: story.priority, status }).subscribe({
      next: (updated) => (this.stories = this.stories.map((s) => (s.id === updated.id ? updated : s))),
      error: (err) => (this.toast.error(err.error?.message || err.message || 'Failed to update story')),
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
