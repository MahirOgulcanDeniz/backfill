import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Role } from './models';
import { SessionService } from './session.service';

/** Only decides which screens to show; the backend enforces every permission itself. */
export function requireRole(role: Role): CanActivateFn {
  return () => {
    const session = inject(SessionService);
    const router = inject(Router);
    const current = session.current();
    if (!current) {
      return router.parseUrl('/giris');
    }
    return current.role === role || router.parseUrl(session.home());
  };
}

export const signedOutOnly: CanActivateFn = () => {
  const session = inject(SessionService);
  return !session.current() || inject(Router).parseUrl(session.home());
};
