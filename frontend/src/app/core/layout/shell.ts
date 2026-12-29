import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink, RouterOutlet } from '@angular/router';
import { catchError, of } from 'rxjs';
import { AuthService } from '../auth/auth.service';

@Component({
  standalone: true,
  imports: [RouterLink, RouterOutlet],
  template: `
    <div class="app-frame">
      <aside class="sidebar">
        <a class="brand" routerLink="/productos"><span class="brand-mark">I</span><span>Inventario<br><small>Gestión operativa</small></span></a>
        <div class="nav-label">MENÚ PRINCIPAL</div>
        <nav class="nav-links">
          @if (can('COMPRAS')) {
            <a routerLink="/productos" routerLinkActive="active"><span class="nav-icon">▦</span>Productos</a>
            <a routerLink="/compras/nueva" routerLinkActive="active"><span class="nav-icon">↙</span>Nueva compra</a>
          }
          @if (can('NOMINA')) {
            <a routerLink="/nomina" routerLinkActive="active"><span class="nav-icon">♙</span>Empleados y nómina</a>
          }
          @if (isSuperadmin) {
            <a routerLink="/usuarios" routerLinkActive="active"><span class="nav-icon">＋</span>Usuarios</a>
          }
        </nav>
        <div class="sidebar-foot"><span class="status-dot"></span> Sistema conectado</div>
      </aside>
      <main class="main-area">
        <header class="topbar">
          <div><span class="eyebrow">SISTEMA DE GESTIÓN</span><strong>Inventario y nómina</strong></div>
          <div class="user-menu"><span class="avatar">{{ initials }}</span><div class="user-text"><strong>{{ auth.session()?.username }}</strong><small>{{ roleLabel }}</small></div><button class="button button-quiet" type="button" (click)="logout()">Salir</button></div>
        </header>
        <section class="page-content">
          @if (accessMessage()) {
            <div class="notice notice-error" role="alert">
              {{ accessMessage() }}
              <button class="text-button" type="button" (click)="dismissAccessMessage()">Entendido</button>
            </div>
          }
          <router-outlet />
        </section>
      </main>
    </div>
  `,
})
export class Shell {
  protected readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  protected readonly accessMessage = signal('');

  constructor() {
    this.route.queryParamMap.subscribe((params) => {
      const attemptedRoute = params.get('accesoDenegado');
      this.accessMessage.set(attemptedRoute ? this.deniedRouteMessage(attemptedRoute) : '');
    });
  }

  private deniedRouteMessage(path: string): string {
    const pageNames: Record<string, string> = {
      productos: 'Productos',
      'compras/nueva': 'Nueva compra',
      nomina: 'Empleados y nómina',
      usuarios: 'Usuarios',
    };
    return `Tu perfil no tiene permiso para acceder a ${pageNames[path] ?? 'esa sección'}.`;
  }

  dismissAccessMessage(): void {
    this.accessMessage.set('');
    void this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { accesoDenegado: null },
      queryParamsHandling: 'merge',
      replaceUrl: true,
    });
  }

  get isSuperadmin(): boolean {
    return this.auth.session()?.roles.includes('SUPERADMIN') ?? false;
  }

  can(role: 'COMPRAS' | 'NOMINA'): boolean {
    const roles = this.auth.session()?.roles ?? [];
    return roles.includes('SUPERADMIN') || roles.includes(role);
  }

  get initials(): string {
    return (this.auth.session()?.username ?? 'U').slice(0, 1).toUpperCase();
  }

  get roleLabel(): string {
    return this.auth.session()?.roles.join(' · ') ?? '';
  }

  logout(): void {
    this.auth.logout().pipe(catchError(() => { this.auth.clear(); return of(undefined); }))
      .subscribe(() => void this.router.navigate(['/login']));
  }
}
