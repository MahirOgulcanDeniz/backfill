import { Component, computed, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { SessionService } from './core/session.service';

const patientLinks = [
  { path: '/randevu-al', label: 'Randevu al' },
  { path: '/randevularim', label: 'Randevularım' },
];
const adminLinks = [{ path: '/yonetim', label: 'Yönetim' }];

@Component({
  selector: 'app-root',
  imports: [MatButtonModule, RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    @if (session.current(); as user) {
      <header>
        <a class="brand" routerLink="/">backfill</a>
        <nav aria-label="Ana menü">
          @for (link of links(); track link.path) {
            <a [routerLink]="link.path" routerLinkActive="active" ariaCurrentWhenActive="page">
              {{ link.label }}
            </a>
          }
        </nav>
        <span class="user">{{ user.fullName }}</span>
        <button matButton (click)="session.signOut()">Çıkış yap</button>
      </header>
    }
    <main><router-outlet /></main>
  `,
  styles: `
    header {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      gap: 0 1rem;
      padding: 0.5rem 1rem;
      background: var(--surface);
      border-bottom: 1px solid var(--line);
    }
    .brand {
      font: 750 1.35rem/1 var(--display);
      letter-spacing: -0.03em;
      color: var(--blue);
      text-decoration: none;
    }
    nav {
      display: flex;
      gap: 0.25rem;
      margin-right: auto;
    }
    nav a {
      padding: 0.7rem 0.6rem;
      color: var(--ink-soft);
      font-weight: 550;
      text-decoration: none;
      border-bottom: 3px solid transparent;
    }
    nav a.active {
      color: var(--ink);
      border-color: var(--blue);
    }
    .user {
      font-weight: 550;
    }
    @media (max-width: 40rem) {
      nav {
        order: 1;
        width: 100%;
      }
      .user {
        margin-left: auto;
      }
    }
  `,
})
export class App {
  protected readonly session = inject(SessionService);
  protected readonly links = computed(() => (this.session.isAdmin() ? adminLinks : patientLinks));
}
