import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-admin-shell',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <nav aria-label="Yönetim">
      @for (tab of tabs; track tab.path) {
        <a [routerLink]="tab.path" routerLinkActive="active" ariaCurrentWhenActive="page">
          {{ tab.label }}
        </a>
      }
    </nav>
    <router-outlet />
  `,
  styles: `
    nav {
      display: flex;
      gap: 0.35rem;
      max-width: 64rem;
      margin: 0 auto;
      padding: 1rem 1rem 0;
      overflow-x: auto;
      scrollbar-width: none;
    }
    a {
      padding: 0.5rem 0.9rem;
      border-radius: 6px;
      color: var(--ink);
      font-weight: 550;
      text-decoration: none;
    }
    @media (max-width: 40rem) {
      nav {
        gap: 0;
      }
      a {
        padding: 0.5rem 0.6rem;
        font-size: 0.93rem;
      }
    }
    a.active {
      background: var(--ink);
      color: #fff;
    }
  `,
})
export class AdminShell {
  protected readonly tabs = [
    { path: 'randevular', label: 'Randevular' },
    { path: 'hekimler', label: 'Hekimler' },
    { path: 'hizmetler', label: 'Hizmetler' },
    { path: 'saatler', label: 'Saatler' },
    { path: 'izinler', label: 'İzinler' },
  ];
}
