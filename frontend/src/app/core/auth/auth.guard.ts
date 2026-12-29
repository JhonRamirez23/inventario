import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.session() ? true : inject(Router).createUrlTree(['/login']);
};

export const roleGuard: CanActivateFn = (route) => {
  const auth = inject(AuthService);
  const allowed = route.data['roles'] as string[] | undefined;
  return !allowed || allowed.some((role) => auth.session()?.roles.includes(role as 'SUPERADMIN' | 'COMPRAS' | 'NOMINA'))
    ? true
    : inject(Router).createUrlTree(['/']);
};
