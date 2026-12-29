import { HttpErrorResponse } from '@angular/common/http';
import { ApiFieldError, ApiProblem } from '../auth/auth.models';

export function apiDetail(error: unknown, fallback: string): string {
  if (!(error instanceof HttpErrorResponse)) return fallback;
  const problem = error.error as ApiProblem | null;
  return problem?.detail ?? fallback;
}

export function apiFieldErrors(error: unknown): Record<string, string> {
  if (!(error instanceof HttpErrorResponse)) return {};
  const problem = error.error as ApiProblem | null;
  return (problem?.errors ?? []).reduce<Record<string, string>>((result, item: ApiFieldError) => {
    if (item.field && !(item.field in result)) result[item.field] = item.message;
    return result;
  }, {});
}
