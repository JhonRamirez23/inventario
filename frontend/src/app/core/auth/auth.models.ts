export type UserRole = 'SUPERADMIN' | 'COMPRAS' | 'NOMINA';

export interface Session {
  accessToken: string;
  username: string;
  roles: UserRole[];
}

export interface TokenResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
}

export interface ApiFieldError {
  field: string;
  message: string;
}

export interface ApiProblem {
  detail?: string;
  errors?: ApiFieldError[];
}
