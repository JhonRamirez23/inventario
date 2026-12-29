import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { UserCreateRequest, UserResponse } from '../models/users.models';

@Injectable({ providedIn: 'root' })
export class UsersService {
  private readonly http = inject(HttpClient);

  create(request: UserCreateRequest): Observable<UserResponse> {
    return this.http.post<UserResponse>('/api/users', request);
  }
}
