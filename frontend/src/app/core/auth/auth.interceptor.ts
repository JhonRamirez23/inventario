import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, finalize, Observable, shareReplay, switchMap, throwError } from 'rxjs';
import { AuthService } from './auth.service';
import { TokenResponse } from './auth.models';

let refreshInFlight: Observable<TokenResponse> | null = null;

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const isAuthEndpoint = request.url.startsWith('/api/auth/');
  const withToken = (token: string | null) => request.clone({
    withCredentials: true,
    ...(token ? { setHeaders: { Authorization: `Bearer ${token}` } } : {}),
  });

  return next(withToken(isAuthEndpoint ? null : auth.session()?.accessToken ?? null)).pipe(
    catchError((error: unknown) => {
      if (!(error instanceof HttpErrorResponse) || error.status !== 401 || isAuthEndpoint || !auth.session()) {
        return throwError(() => error);
      }
      if (!refreshInFlight) {
        refreshInFlight = auth.refresh().pipe(
          finalize(() => (refreshInFlight = null)),
          shareReplay({ bufferSize: 1, refCount: false }),
        );
      }
      return refreshInFlight.pipe(
        switchMap((tokens) => next(withToken(tokens.accessToken))),
        catchError((refreshError: unknown) => {
          auth.clear();
          void router.navigate(['/login']);
          return throwError(() => refreshError);
        }),
      );
    }),
  );
};
