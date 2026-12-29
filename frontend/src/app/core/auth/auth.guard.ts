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
  if (!allowed || allowed.some((role) => auth.session()?.roles.includes(role as 'SUPERADMIN' | 'COMPRAS' | 'NOMINA'))) {
    return true;
  }

  const attemptedRoute = route.routeConfig?.path ?? route.url.map((segment) => segment.path).join('/');
  const roles = auth.session()?.roles ?? [];
  const fallback = roles.includes('NOMINA') && !roles.includes('COMPRAS') ? '/nomina' : '/productos';
  return inject(Router).createUrlTree([fallback], { queryParams: { accesoDenegado: attemptedRoute } });
};
