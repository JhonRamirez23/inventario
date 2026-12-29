export type ManagedRole = 'COMPRAS' | 'NOMINA';

export interface UserCreateRequest {
  username: string;
  password: string;
  role: ManagedRole;
}

export interface UserResponse {
  id: string;
  username: string;
  role: ManagedRole;
}
