import { Routes } from '@angular/router';
import { authGuard, roleGuard } from './core/auth/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./features/login/login.page').then((m) => m.LoginPage),
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./core/layout/shell').then((m) => m.Shell),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'productos' },
      {
        path: 'productos',
        canActivate: [roleGuard],
        data: { roles: ['SUPERADMIN', 'COMPRAS'] },
        loadChildren: () => import('./features/products/products.routes').then((m) => m.PRODUCT_ROUTES),
      },
      {
        path: 'compras/nueva',
        canActivate: [roleGuard],
        data: { roles: ['SUPERADMIN', 'COMPRAS'] },
        loadChildren: () => import('./features/purchases/purchases.routes').then((m) => m.PURCHASE_ROUTES),
      },
      {
        path: 'nomina',
        canActivate: [roleGuard],
        data: { roles: ['SUPERADMIN', 'NOMINA'] },
        loadChildren: () => import('./features/payroll/payroll.routes').then((m) => m.PAYROLL_ROUTES),
      },
      {
        path: 'usuarios',
        canActivate: [roleGuard],
        data: { roles: ['SUPERADMIN'] },
        loadChildren: () => import('./features/users/users.routes').then((m) => m.USER_ROUTES),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
