export interface Page<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface Project {
  id: number;
  name: string;
  description: string;
  startDate: string;
  endDate: string;
  memberships?: Membership[];
}

export interface ProjectRequest {
  name: string;
  description: string;
  startDate: string;
  endDate: string;
}

export interface Membership {
  userId?: number;
  username?: string;
  email?: string;
  roles?: string[];
}

export interface ProjectDetails {
  id: number;
  name: string;
  description: string;
  startDate: string;
  endDate: string;
  totalSprints: number;
  totalMembers: number;
  memberships?: Membership[];
}

export interface ProductBacklog {
  id: number;
  projectId: number;
  userStoriesCount: number;
}

export interface UserStory {
  id: number;
  description: string;
  priority: string;
  status: string;
  productBacklogId?: number;
  epicId?: number;
}

export interface Epic {
  id: number;
  title: string;
  productBacklogId?: number;
}

export interface Task {
  id: number;
  description: string;
  status: string;
  userStoryId?: number;
  assignedUserId?: number;
}

export interface Sprint {
  id: number;
  goal: string;
  startDate: string;
  endDate: string;
  status: string;
  projectId?: number;
  sprintBacklogId?: number;
}
