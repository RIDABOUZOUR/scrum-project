export interface AuthResponse {
  token: string;
  type: string;
  userId: number;
  username: string;
  email: string;
  roles: string[];
}

export interface LoginRequest {
  username?: string;
  password?: string;
}

export interface RegisterRequest {
  username?: string;
  email?: string;
  password?: string;
}
