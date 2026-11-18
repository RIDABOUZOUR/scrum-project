import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ProjectsService } from '../../core/services/projects.service';
import { EpicsService } from '../../core/services/epics.service';
import { UserStoriesService } from '../../core/services/user-stories.service';
import { TasksService } from '../../core/services/tasks.service';
import { SprintsService } from '../../core/services/sprints.service';
import { SprintBacklogService } from '../../core/services/sprint-backlog.service';
import { UsersService } from '../../core/services/users.service';
import { ToastService } from '../../core/services/toast.service';
import { SpinnerComponent } from '../../shared/spinner/spinner.component';
import { Epic, EpicDetails, ProjectDetails, Sprint, SprintBacklog, Task, UserStory, UserSummary } from '../../core/models/domain';
import { PRIORITY_OPTIONS, ROLE_OPTIONS, SPRINT_STATUS_OPTIONS, STATUS_OPTIONS } from '../../core/models/enums';

@Component({
  selector: 'app-project-detail',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule, SpinnerComponent],
  templateUrl: './project-detail.component.html',
})
export class ProjectDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private projectsService = inject(ProjectsService);
  private epicsService = inject(EpicsService);
  private userStoriesService = inject(UserStoriesService);
  private tasksService = inject(TasksService);
  private sprintsService = inject(SprintsService);
  private sprintBacklogService = inject(SprintBacklogService);
  private usersService = inject(UsersService);
  private toast = inject(ToastService);

  id!: number;
  loading = true;

  project: ProjectDetails | null = null;
  stories: UserStory[] = [];
  epics: Epic[] = [];
  sprints: Sprint[] = [];
  users: UserSummary[] = [];

  backlogLoading = false;
  backlogError = '';
  epicsLoading = false;
  epicsError = '';
  sprintsLoading = false;
  sprintsError = '';

  priorityOptions = PRIORITY_OPTIONS;
  statusOptions = STATUS_OPTIONS;
  sprintStatusOptions = SPRINT_STATUS_OPTIONS;
  roleOptions = ROLE_OPTIONS;

  showEpicForm = false;
  newEpicTitle = '';

  showStoryForm = false;
  newStoryRole = '';
  newStoryWant = '';
  newStoryBenefit = '';
  newStoryPriority = PRIORITY_OPTIONS[0];
  newStoryEpicId: number | null = null;
  editingStoryId: number | null = null;
  storyError = '';

  showMemberForm = false;
  newMemberUserId: number | null = null;
  newMemberRoles: string[] = [ROLE_OPTIONS[0]];

  showSprintForm = false;
  newSprintGoal = '';
  newSprintStart = '';
  newSprintEnd = '';
  newSprintStatus = SPRINT_STATUS_OPTIONS[0];
  editingSprintId: number | null = null;

  expandedStory: number | null = null;
  tasksByStory: Record<number, Task[] | undefined> = {};
  newTaskDescription = '';
  newTaskStatus = STATUS_OPTIONS[0];
  newTaskAssignee: number | null = null;

  expandedSprint: number | null = null;
  sprintBacklogs: Record<number, SprintBacklog> = {};

  ngOnInit(): void {
    this.id = Number(this.route.snapshot.paramMap.get('id'));
    this.load();
  }

  load(): void {
    this.loading = true;
    this.projectsService.get(this.id).subscribe({
      next: (project) => {
        this.project = project;
        this.loading = false;
        this.loadUsers();
        this.loadBacklog();
        this.loadEpics();
        this.loadSprints();
      },
      error: (err) => {
        this.fail(err, 'Failed to load project');
        this.loading = false;
      },
    });
  }

  private fail(err: any, fallback: string): void {
    this.toast.error(err.error?.message || err.message || fallback);
  }

  private loadUsers(): void {
    this.usersService.directory().subscribe({
      next: (users) => (this.users = users ?? []),
      error: () => {},
    });
  }

  private loadBacklog(): void {
    this.backlogLoading = true;
    this.backlogError = '';
    this.projectsService.getBacklogDetails(this.id).subscribe({
      next: (b) => {
        this.stories = b.userStories ?? [];
        this.backlogLoading = false;
      },
      error: (err) => {
        this.backlogError = err.error?.message || err.message || 'Failed to load backlog';
        this.backlogLoading = false;
      },
    });
  }

  private loadEpics(): void {
    this.epicsLoading = true;
    this.epicsError = '';
    this.epicsService.list(this.id).subscribe({
      next: (p) => {
        this.epics = p.content ?? [];
        this.epicsLoading = false;
      },
      error: (err) => {
        this.epicsError = err.error?.message || err.message || 'Failed to load epics';
        this.epicsLoading = false;
      },
    });
  }

  private loadSprints(): void {
    this.sprintsLoading = true;
    this.sprintsError = '';
    this.sprintsService.list(this.id).subscribe({
      next: (s) => {
        this.sprints = s ?? [];
        this.sprintsLoading = false;
      },
      error: (err) => {
        this.sprintsError = err.error?.message || err.message || 'Failed to load sprints';
        this.sprintsLoading = false;
      },
    });
  }

  deleteProject(): void {
    if (!confirm('Delete this project? This cannot be undone.')) return;
    this.projectsService.delete(this.id).subscribe({
      next: () => this.router.navigate(['/projects']),
      error: (err) => { this.fail(err, 'Failed to delete project'); },
    });
  }

  editProject(): void {
    this.router.navigate(['/projects', this.id, 'edit']);
  }

  // ----- Epics -----
  createEpic(): void {
    if (!this.newEpicTitle.trim()) return;
    this.epicsService.create(this.id, { title: this.newEpicTitle.trim() }).subscribe({
      next: (epic) => {
        this.epics = [...this.epics, epic];
        this.newEpicTitle = '';
        this.showEpicForm = false;
      },
      error: (err) => { this.fail(err, 'Failed to create epic'); },
    });
  }

  deleteEpic(epic: Epic): void {
    if (!confirm('Delete this epic?')) return;
    this.epicsService.delete(this.id, epic.id).subscribe({
      next: () => (this.epics = this.epics.filter((e) => e.id !== epic.id)),
      error: (err) => { this.fail(err, 'Failed to delete epic'); },
    });
  }

  editEpicId: number | null = null;
  editEpicTitle = '';

  editEpic(epic: Epic): void {
    this.editEpicId = epic.id;
    this.editEpicTitle = epic.title;
  }

  saveEpicUpdate(): void {
    if (this.editEpicId === null || !this.editEpicTitle.trim()) return;
    this.epicsService.update(this.id, this.editEpicId, { title: this.editEpicTitle.trim() }).subscribe({
      next: (updated) => {
        this.epics = this.epics.map((e) => (e.id === updated.id ? updated : e));
        this.editEpicId = null;
        this.editEpicTitle = '';
      },
      error: (err) => { this.fail(err, 'Failed to update epic'); },
    });
  }

  cancelEpicEdit(): void {
    this.editEpicId = null;
    this.editEpicTitle = '';
  }

  epicDetail: EpicDetails | null = null;
  epicDetailTitle = '';
  epicError = '';

  openEpic(epic: Epic): void {
    this.epicError = '';
    this.epicsService.get(this.id, epic.id).subscribe({
      next: (d) => {
        this.epicDetail = d;
        this.epicDetailTitle = d.title;
      },
      error: (err) => (this.epicError = err.error?.message || err.message || 'Failed to load epic'),
    });
  }

  saveEpicDetail(): void {
    if (!this.epicDetail || !this.epicDetailTitle.trim()) return;
    this.epicsService.update(this.id, this.epicDetail.id, { title: this.epicDetailTitle.trim() }).subscribe({
      next: (u) => {
        this.epics = this.epics.map((e) => (e.id === u.id ? u : e));
        this.epicDetail = null;
        this.epicDetailTitle = '';
      },
      error: (err) => { this.fail(err, 'Failed to update epic'); },
    });
  }

  closeEpic(): void {
    this.epicDetail = null;
    this.epicDetailTitle = '';
  }

  // ----- User Stories -----
  private parseStory(description: string): { role: string; want: string; benefit: string } {
    const match = description.match(/^As a (.+) I want (.+) So that (.+)$/s);
    if (match) {
      return { role: match[1].trim(), want: match[2].trim(), benefit: match[3].trim() };
    }
    return { role: '', want: description, benefit: '' };
  }

  get storyPreview(): string {
    const role = this.newStoryRole.trim();
    const want = this.newStoryWant.trim();
    const benefit = this.newStoryBenefit.trim();
    if (!role && !want && !benefit) return '';
    return `As a ${role || '?'} I want ${want || '?'} So that ${benefit || '?'}`;
  }

  openStoryForm(): void {
    this.showStoryForm = true;
    this.editingStoryId = null;
    this.newStoryRole = '';
    this.newStoryWant = '';
    this.newStoryBenefit = '';
    this.newStoryPriority = this.priorityOptions[0];
    this.newStoryEpicId = null;
    this.storyError = '';
  }

  editStory(story: UserStory): void {
    this.showStoryForm = true;
    this.editingStoryId = story.id;
    const parsed = this.parseStory(story.description);
    this.newStoryRole = parsed.role;
    this.newStoryWant = parsed.want;
    this.newStoryBenefit = parsed.benefit;
    this.newStoryPriority = (story.priority as any) || this.priorityOptions[0];
    this.newStoryEpicId = story.epicId ?? null;
    this.storyError = '';
  }

  saveStory(): void {
    const role = this.newStoryRole.trim();
    const want = this.newStoryWant.trim();
    const benefit = this.newStoryBenefit.trim();
    if (!role || !want || !benefit) {
      this.storyError = 'Please fill in all three parts: role, what you want, and the benefit.';
      return;
    }
    const description = `As a ${role} I want ${want} So that ${benefit}`;
    const dto = {
      description,
      priority: this.newStoryPriority,
      epicId: this.newStoryEpicId ?? undefined,
    };
    const obs = this.editingStoryId
      ? this.userStoriesService.update(this.id, this.editingStoryId, dto)
      : this.userStoriesService.create(this.id, dto);
    obs.subscribe({
      next: (saved) => {
        if (this.editingStoryId) {
          this.stories = this.stories.map((s) => (s.id === saved.id ? saved : s));
        } else {
          this.stories = [...this.stories, saved];
        }
        this.showStoryForm = false;
      },
      error: (err) => { this.fail(err, 'Failed to save user story'); },
    });
  }

  deleteStory(story: UserStory): void {
    if (!confirm('Delete this user story?')) return;
    this.userStoriesService.delete(this.id, story.id).subscribe({
      next: () => (this.stories = this.stories.filter((s) => s.id !== story.id)),
      error: (err) => { this.fail(err, 'Failed to delete user story'); },
    });
  }

  // ----- Members -----
  toggleRole(role: string, event: Event): void {
    const checked = (event.target as HTMLInputElement).checked;
    if (checked) this.newMemberRoles = [...this.newMemberRoles, role];
    else this.newMemberRoles = this.newMemberRoles.filter((r) => r !== role);
  }

  addMember(): void {
    if (!this.newMemberUserId) return;
    this.projectsService
      .addMember(this.id, { userId: this.newMemberUserId, roles: this.newMemberRoles })
      .subscribe({
        next: () => {
          this.showMemberForm = false;
          this.newMemberRoles = [this.roleOptions[0]];
          this.projectsService.get(this.id).subscribe((p) => (this.project = p));
        },
        error: (err) => { this.fail(err, 'Failed to add member'); },
      });
  }

  editingMemberId: number | null = null;
  editMemberRoles: string[] = [];

  editMember(userId: number | undefined): void {
    if (userId === undefined) return;
    const member = this.project?.memberships?.find((m) => m.userId === userId);
    this.editingMemberId = userId;
    this.editMemberRoles = [...(member?.roles ?? [])];
  }

  toggleEditRole(role: string, event: Event): void {
    const checked = (event.target as HTMLInputElement).checked;
    if (checked) this.editMemberRoles = [...this.editMemberRoles, role];
    else this.editMemberRoles = this.editMemberRoles.filter((r) => r !== role);
  }

  saveMemberRoles(): void {
    if (this.editingMemberId === null) return;
    this.projectsService.updateMember(this.id, this.editingMemberId, this.editMemberRoles).subscribe({
      next: () => {
        this.editingMemberId = null;
        this.projectsService.get(this.id).subscribe((p) => (this.project = p));
      },
      error: (err) => { this.fail(err, 'Failed to update member'); },
    });
  }

  cancelMemberEdit(): void {
    this.editingMemberId = null;
  }

  removeMember(userId: number | undefined): void {
    if (userId === undefined) return;
    if (!confirm('Remove this member from the project?')) return;
    this.projectsService.removeMember(this.id, userId).subscribe({
      next: () => this.projectsService.get(this.id).subscribe((p) => (this.project = p)),
      error: (err) => { this.fail(err, 'Failed to remove member'); },
    });
  }

  // ----- Sprints -----
  openSprintForm(): void {
    this.showSprintForm = true;
    this.editingSprintId = null;
    this.newSprintGoal = '';
    this.newSprintStart = new Date().toISOString().split('T')[0];
    this.newSprintEnd = '';
    this.newSprintStatus = this.sprintStatusOptions[0];
  }

  editSprint(sprint: Sprint): void {
    this.showSprintForm = true;
    this.editingSprintId = sprint.id;
    this.newSprintGoal = sprint.goal;
    this.newSprintStart = sprint.startDate;
    this.newSprintEnd = sprint.endDate;
    this.newSprintStatus = (sprint.status as any) || this.sprintStatusOptions[0];
  }

  saveSprint(): void {
    if (!this.newSprintGoal.trim()) return;
    const dto = {
      goal: this.newSprintGoal.trim(),
      startDate: this.newSprintStart,
      endDate: this.newSprintEnd,
      status: this.newSprintStatus,
    };
    const obs = this.editingSprintId
      ? this.sprintsService.update(this.id, this.editingSprintId, dto)
      : this.sprintsService.create(this.id, dto);
    obs.subscribe({
      next: (saved) => {
        if (this.editingSprintId) {
          this.sprints = this.sprints.map((s) => (s.id === saved.id ? saved : s));
        } else {
          this.sprints = [...this.sprints, saved];
        }
        this.showSprintForm = false;
      },
      error: (err) => { this.fail(err, 'Failed to save sprint'); },
    });
  }

  startSprint(sprint: Sprint): void {
    this.sprintsService.start(this.id, sprint.id).subscribe({
      next: (updated) => (this.sprints = this.sprints.map((s) => (s.id === updated.id ? updated : s))),
      error: (err) => { this.fail(err, 'Failed to start sprint'); },
    });
  }

  completeSprint(sprint: Sprint): void {
    this.sprintsService.complete(this.id, sprint.id).subscribe({
      next: (updated) => (this.sprints = this.sprints.map((s) => (s.id === updated.id ? updated : s))),
      error: (err) => { this.fail(err, 'Failed to complete sprint'); },
    });
  }

  deleteSprint(sprint: Sprint): void {
    if (!confirm('Delete this sprint?')) return;
    this.sprintsService.delete(this.id, sprint.id).subscribe({
      next: () => {
        this.sprints = this.sprints.filter((s) => s.id !== sprint.id);
        delete this.sprintBacklogs[sprint.id];
      },
      error: (err) => { this.fail(err, 'Failed to delete sprint'); },
    });
  }

  // ----- Sprint Backlog -----
  toggleSprint(sprintId: number): void {
    if (this.expandedSprint === sprintId) {
      this.expandedSprint = null;
      return;
    }
    this.expandedSprint = sprintId;
    if (!this.sprintBacklogs[sprintId]) {
      this.sprintBacklogService.get(this.id, sprintId).subscribe({
        next: (sb) => (this.sprintBacklogs[sprintId] = sb),
        error: (err) => { this.fail(err, 'Failed to load sprint backlog'); },
      });
    }
  }

  availableStories(sprintId: number): UserStory[] {
    const sb = this.sprintBacklogs[sprintId];
    const inSprint = new Set((sb?.userStories ?? []).map((s) => s.id));
    return this.stories.filter((s) => !inSprint.has(s.id));
  }

  addStoryToSprint(sprintId: number, storyId: number | string | null): void {
    if (storyId === null || storyId === '' || storyId === undefined) return;
    const id = Number(storyId);
    this.sprintBacklogService.addStory(this.id, sprintId, id).subscribe({
      next: (sb) => {
        this.sprintBacklogs[sprintId] = sb;
        this.load();
      },
      error: (err) => { this.fail(err, 'Failed to add story to sprint'); },
    });
  }

  removeStoryFromSprint(sprintId: number, storyId: number): void {
    if (!confirm('Remove this story from the sprint?')) return;
    this.sprintBacklogService.removeStory(this.id, sprintId, storyId).subscribe({
      next: (sb) => {
        this.sprintBacklogs[sprintId] = sb;
        this.load();
      },
      error: (err) => { this.fail(err, 'Failed to remove story from sprint'); },
    });
  }

  // ----- Tasks -----
  toggleStory(storyId: number): void {
    if (this.expandedStory === storyId) {
      this.expandedStory = null;
      return;
    }
    this.expandedStory = storyId;
    this.newTaskDescription = '';
    this.newTaskStatus = this.statusOptions[0];
    this.newTaskAssignee = null;
    this.tasksService.list(this.id, storyId).subscribe({
      next: (tasks) => (this.tasksByStory[storyId] = tasks),
      error: (err) => { this.fail(err, 'Failed to load tasks'); },
    });
  }

  createTask(storyId: number): void {
    if (!this.newTaskDescription.trim()) return;
    this.tasksService
      .create(this.id, storyId, {
        description: this.newTaskDescription.trim(),
        status: this.newTaskStatus,
        assignedUserId: this.newTaskAssignee ?? undefined,
      })
      .subscribe({
        next: (task) => {
          this.tasksByStory[storyId] = [...(this.tasksByStory[storyId] ?? []), task];
          this.newTaskDescription = '';
          this.newTaskStatus = this.statusOptions[0];
          this.newTaskAssignee = null;
        },
        error: (err) => { this.fail(err, 'Failed to create task'); },
      });
  }

  deleteTask(storyId: number, task: Task): void {
    if (!confirm('Delete this task?')) return;
    this.tasksService.delete(this.id, storyId, task.id).subscribe({
      next: () => (this.tasksByStory[storyId] = (this.tasksByStory[storyId] ?? []).filter((t) => t.id !== task.id)),
      error: (err) => { this.fail(err, 'Failed to delete task'); },
    });
  }

  editingTaskId: number | null = null;
  editTaskDescription = '';
  editTaskStatus: string = this.statusOptions[0];
  editTaskAssignee: number | null = null;

  editTask(storyId: number, task: Task): void {
    this.editingTaskId = task.id;
    this.editTaskDescription = task.description;
    this.editTaskStatus = (task.status as any) || this.statusOptions[0];
    this.editTaskAssignee = task.assignedUserId ?? null;
  }

  saveTaskUpdate(storyId: number): void {
    if (this.editingTaskId === null || !this.editTaskDescription.trim()) return;
    this.tasksService
      .update(this.id, storyId, this.editingTaskId, {
        description: this.editTaskDescription.trim(),
        status: this.editTaskStatus,
        assignedUserId: this.editTaskAssignee ?? undefined,
      })
      .subscribe({
        next: (task) => {
          this.tasksByStory[storyId] = (this.tasksByStory[storyId] ?? []).map((t) =>
            t.id === task.id ? task : t
          );
          this.editingTaskId = null;
        },
        error: (err) => { this.fail(err, 'Failed to update task'); },
      });
  }

  cancelTaskEdit(): void {
    this.editingTaskId = null;
  }

  assigneeName(task: Task): string {
    if (task.assignedUserId === undefined) return '';
    const user = this.users.find((u) => u.id === task.assignedUserId);
    return user ? user.username : '#' + task.assignedUserId;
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
