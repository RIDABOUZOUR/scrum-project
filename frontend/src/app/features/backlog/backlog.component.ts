import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ProjectsService } from '../../core/services/projects.service';
import { UserStoriesService } from '../../core/services/user-stories.service';
import { EpicsService } from '../../core/services/epics.service';
import { ToastService } from '../../core/services/toast.service';
import { SpinnerComponent } from '../../shared/spinner/spinner.component';
import { ProjectDetails, UserStory } from '../../core/models/domain';
import { PRIORITY_OPTIONS, STATUS_OPTIONS } from '../../core/models/enums';

@Component({
  selector: 'app-backlog',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule, SpinnerComponent],
  templateUrl: './backlog.component.html',
})
export class BacklogComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private projectsService = inject(ProjectsService);
  private userStoriesService = inject(UserStoriesService);
  private epicsService = inject(EpicsService);
  private toast = inject(ToastService);

  id!: number;
  loading = true;
  project: ProjectDetails | null = null;
  stories: UserStory[] = [];
  epics: { id: number; title: string }[] = [];

  priorityOptions = PRIORITY_OPTIONS;
  statusOptions = STATUS_OPTIONS;
  filterPriority = '';
  filterStatus = '';

  showForm = false;
  newRole = '';
  newWant = '';
  newBenefit = '';
  newPriority = PRIORITY_OPTIONS[0];
  newEpicId: number | null = null;
  storyError = '';

  ngOnInit(): void {
    this.id = Number(this.route.snapshot.paramMap.get('id'));
    this.load();
  }

  load(): void {
    this.loading = true;
    this.projectsService.get(this.id).subscribe({ next: (p) => (this.project = p) });
    this.epicsService.list(this.id).subscribe({ next: (p) => (this.epics = p.content ?? []) });
    this.projectsService.getBacklogDetails(this.id).subscribe({
      next: (b) => {
        this.stories = b.userStories ?? [];
        this.loading = false;
      },
      error: (err) => {
        this.toast.error(err.error?.message || err.message || 'Failed to load backlog');
        this.loading = false;
      },
    });
  }

  get filtered(): UserStory[] {
    return this.stories.filter(
      (s) =>
        (!this.filterPriority || s.priority === this.filterPriority) &&
        (!this.filterStatus || s.status === this.filterStatus)
    );
  }

  get storyPreview(): string {
    const role = this.newRole.trim();
    const want = this.newWant.trim();
    const benefit = this.newBenefit.trim();
    if (!role && !want && !benefit) return '';
    return `As a ${role || '?'} I want ${want || '?'} So that ${benefit || '?'}`;
  }

  openForm(): void {
    this.showForm = true;
    this.newRole = '';
    this.newWant = '';
    this.newBenefit = '';
    this.newPriority = this.priorityOptions[0];
    this.newEpicId = null;
    this.storyError = '';
  }

  save(): void {
    const role = this.newRole.trim();
    const want = this.newWant.trim();
    const benefit = this.newBenefit.trim();
    if (!role || !want || !benefit) {
      this.storyError = 'Please fill in all three parts: role, what you want, and the benefit.';
      return;
    }
    const description = `As a ${role} I want ${want} So that ${benefit}`;
    this.userStoriesService
      .create(this.id, { description, priority: this.newPriority, epicId: this.newEpicId ?? undefined })
      .subscribe({
        next: (s) => {
          this.stories = [...this.stories, s];
          this.showForm = false;
          this.toast.success('User story created.');
        },
        error: (err) => (this.toast.error(err.error?.message || err.message || 'Failed to create story')),
      });
  }

  delete(story: UserStory): void {
    if (!confirm('Delete this user story?')) return;
    this.userStoriesService.delete(this.id, story.id).subscribe({
      next: () => {
        this.stories = this.stories.filter((s) => s.id !== story.id);
        this.toast.success('User story deleted.');
      },
      error: (err) => (this.toast.error(err.error?.message || err.message || 'Failed to delete story')),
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
