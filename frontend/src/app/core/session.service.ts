import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { Session } from './models';

const STORAGE_KEY = 'backfill.session';

export type DemoAccount = 'ADMIN' | 'AYSE' | 'CAN';

@Injectable({ providedIn: 'root' })
export class SessionService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly state = signal<Session | null>(restore());

  readonly current = this.state.asReadonly();
  readonly isAdmin = computed(() => this.state()?.role === 'ADMIN');
  readonly home = computed(() => (this.isAdmin() ? '/yonetim' : '/randevu-al'));

  login(email: string, password: string): Observable<Session> {
    return this.open('/api/auth/login', { email, password });
  }

  register(fullName: string, email: string, password: string): Observable<Session> {
    return this.open('/api/auth/register', { fullName, email, password });
  }

  enterDemo(account: DemoAccount): Observable<Session> {
    return this.open('/api/auth/demo', { account });
  }

  signOut(): void {
    sessionStorage.removeItem(STORAGE_KEY);
    this.state.set(null);
    this.router.navigateByUrl('/giris');
  }

  private open(url: string, body: object): Observable<Session> {
    return this.http.post<Session>(url, body).pipe(
      tap((session) => {
        sessionStorage.setItem(STORAGE_KEY, JSON.stringify(session));
        this.state.set(session);
      }),
    );
  }
}

function restore(): Session | null {
  try {
    const session: Session | null = JSON.parse(sessionStorage.getItem(STORAGE_KEY) ?? 'null');
    return session && new Date(session.expiresAt) > new Date() ? session : null;
  } catch {
    return null;
  }
}
