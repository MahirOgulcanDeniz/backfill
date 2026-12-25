import { HttpClient, httpResource } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { switchMap } from 'rxjs';
import { ClinicPipe, addDays, clinicToday, formatClinic } from '../../core/clinic-time';
import { errorMessage } from '../../core/errors';
import { Appointment, AppointmentStatus, Dentist } from '../../core/models';
import { Notifier } from '../../core/notifier';
import { confirm } from '../../shared/confirm-dialog';
import { DateField } from '../../shared/date-field';
import { StatusLabel, statusNames } from '../../shared/status-label';

@Component({
  selector: 'app-admin-appointments',
  imports: [
    ClinicPipe,
    DateField,
    MatButtonModule,
    MatFormFieldModule,
    MatSelectModule,
    StatusLabel,
  ],
  templateUrl: './appointments.html',
})
export class AdminAppointments {
  private readonly http = inject(HttpClient);
  private readonly dialog = inject(MatDialog);
  private readonly notifier = inject(Notifier);

  protected readonly from = signal(clinicToday());
  protected readonly to = signal(addDays(clinicToday(), 7));
  protected readonly dentistId = signal<number | null>(null);
  protected readonly status = signal<AppointmentStatus | null>(null);
  protected readonly statuses = Object.entries(statusNames);

  protected readonly dentists = httpResource<Dentist[]>(() => '/api/admin/dentists', {
    defaultValue: [],
  });
  protected readonly appointments = httpResource<Appointment[]>(() => {
    const params: Record<string, string | number> = { from: this.from(), to: this.to() };
    const [dentistId, status] = [this.dentistId(), this.status()];
    if (dentistId) {
      params['dentistId'] = dentistId;
    }
    if (status) {
      params['status'] = status;
    }
    return this.from() <= this.to() ? { url: '/api/admin/appointments', params } : undefined;
  });
  protected readonly loadError = computed(() => {
    if (this.from() > this.to()) {
      return 'Başlangıç günü bitiş gününden sonra olamaz.';
    }
    const error = this.appointments.error();
    return error ? errorMessage(error) : '';
  });

  protected canCancel(appointment: Appointment): boolean {
    return appointment.status === 'BOOKED' && new Date(appointment.startsAt) > new Date();
  }

  protected canMarkNoShow(appointment: Appointment): boolean {
    return appointment.status === 'BOOKED' && new Date(appointment.startsAt) <= new Date();
  }

  protected cancel(appointment: Appointment): void {
    this.act(appointment, 'cancel', 'Randevuyu iptal et', 'Randevu iptal edildi.');
  }

  protected markNoShow(appointment: Appointment): void {
    this.act(appointment, 'no-show', 'Gelmedi olarak işaretle', 'Gelmedi olarak işaretlendi.');
  }

  private act(appointment: Appointment, path: string, action: string, done: string): void {
    confirm(this.dialog, {
      title: action,
      text: `${appointment.patientName}, ${formatClinic(appointment.startsAt, 'full')}, ${appointment.dentistName}`,
      action,
    })
      .pipe(
        switchMap(() => this.http.post(`/api/admin/appointments/${appointment.id}/${path}`, null)),
      )
      .subscribe({
        next: () => {
          this.notifier.show(done);
          this.appointments.reload();
        },
        error: (error: unknown) => {
          this.notifier.error(error);
          this.appointments.reload();
        },
      });
  }
}
