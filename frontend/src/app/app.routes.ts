import { inject } from '@angular/core';
import { Routes } from '@angular/router';
import { requireRole, signedOutOnly } from './core/guards';
import { SessionService } from './core/session.service';

export const routes: Routes = [
  {
    path: 'giris',
    title: 'Giriş | backfill',
    canActivate: [signedOutOnly],
    loadComponent: () => import('./pages/login').then((m) => m.LoginPage),
  },
  {
    path: 'randevu-al',
    title: 'Randevu al | backfill',
    canActivate: [requireRole('PATIENT')],
    loadComponent: () => import('./pages/booking').then((m) => m.BookingPage),
  },
  {
    path: 'randevularim',
    title: 'Randevularım | backfill',
    canActivate: [requireRole('PATIENT')],
    loadComponent: () => import('./pages/my-appointments').then((m) => m.MyAppointmentsPage),
  },
  {
    path: 'yonetim',
    title: 'Yönetim | backfill',
    canActivate: [requireRole('ADMIN')],
    loadComponent: () => import('./pages/admin/admin-shell').then((m) => m.AdminShell),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'randevular' },
      {
        path: 'randevular',
        loadComponent: () => import('./pages/admin/appointments').then((m) => m.AdminAppointments),
      },
      {
        path: 'hekimler',
        loadComponent: () => import('./pages/admin/dentists').then((m) => m.AdminDentists),
      },
      {
        path: 'hizmetler',
        loadComponent: () => import('./pages/admin/treatments').then((m) => m.AdminTreatments),
      },
      {
        path: 'saatler',
        loadComponent: () => import('./pages/admin/working-hours').then((m) => m.AdminWorkingHours),
      },
      {
        path: 'izinler',
        loadComponent: () => import('./pages/admin/time-off').then((m) => m.AdminTimeOff),
      },
    ],
  },
  { path: '**', redirectTo: () => inject(SessionService).home() },
];
