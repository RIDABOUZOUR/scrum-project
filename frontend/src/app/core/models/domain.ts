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

export interface ProductBacklogDetails {
  id: number;
  projectId: number;
  userStories: UserStory[];
}

export interface UserStory {
  id: number;
  description: string;
  priority: string;
  status: string;
  productBacklogId?: number;
  epicId?: number;
  epicTitle?: string;
}

export interface Epic {
  id: number;
  title: string;
  productBacklogId?: number;
}

export interface EpicDetails extends Epic {
  userStories?: UserStory[];
}

export interface Task {
  id: number;
  description: string;
  status: string;
  userStoryId?: number;
  assignedUserId?: number;
  assignedUsername?: string;
  userStoryDescription?: string;
  projectId?: number;
  projectName?: string;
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

export interface SprintBacklog {
  id: number;
  sprintId: number;
  userStories?: UserStory[];
}

/** Public id + username only, returned by GET /api/users/directory. */
export interface UserSummary {
  id: number;
  username: string;
}

export interface User {
  id: number;
  username: string;
  email: string;
}

export interface UserDetails extends User {
  memberships?: Membership[];
}

export interface UserRequest {
  username: string;
  email: string;
  password?: string;
}

export interface EpicRequest {
  title: string;
}

export interface UserStoryRequest {
  description: string;
  priority: string;
  status?: string;
  epicId?: number;
}

export interface TaskRequest {
  description: string;
  status: string;
  assignedUserId?: number;
}

export interface SprintRequest {
  goal: string;
  startDate: string;
  endDate: string;
  status?: string;
}

export interface AddMemberRequest {
  userId: number;
  roles: string[];
}
