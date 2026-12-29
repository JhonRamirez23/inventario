import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { Session, TokenResponse, UserRole } from './auth.models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  readonly session = signal<Session | null>(null);

  login(username: string, password: string): Observable<TokenResponse> {
    return this.http.post<TokenResponse>('/api/auth/login', { username, password }, { withCredentials: true })
      .pipe(tap((tokens) => this.setSession(tokens)));
  }

  refresh(): Observable<TokenResponse> {
    return this.http.post<TokenResponse>('/api/auth/refresh', {}, { withCredentials: true })
      .pipe(tap((tokens) => this.setSession(tokens)));
  }

  restore(): Observable<TokenResponse> {
    return this.refresh();
  }

  logout(): Observable<void> {
    return this.http.post<void>('/api/auth/logout', {}, { withCredentials: true })
      .pipe(tap(() => this.clear()));
  }

  clear(): void {
    this.session.set(null);
  }

  private setSession(tokens: TokenResponse): void {
    const claims = this.decodeClaims(tokens.accessToken);
    const roles = Array.isArray(claims['roles'])
      ? claims['roles'].filter((role): role is UserRole => ['SUPERADMIN', 'COMPRAS', 'NOMINA'].includes(String(role)))
      : [];
    this.session.set({ accessToken: tokens.accessToken, username: String(claims['sub'] ?? ''), roles });
  }

  private decodeClaims(token: string): Record<string, unknown> {
    try {
      const payload = token.split('.')[1];
      const base64 = payload.replace(/-/g, '+').replace(/_/g, '/');
      return JSON.parse(atob(base64.padEnd(Math.ceil(base64.length / 4) * 4, '='))) as Record<string, unknown>;
    } catch {
      return {};
    }
  }
}
