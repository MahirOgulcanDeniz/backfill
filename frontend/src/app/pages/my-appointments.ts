import { HttpClient, httpResource } from '@angular/common/http';
import { Component, computed, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { RouterLink } from '@angular/router';
import { switchMap } from 'rxjs';
import { ClinicPipe, formatClinic } from '../core/clinic-time';
import { errorMessage } from '../core/errors';
import { Appointment } from '../core/models';
import { Notifier } from '../core/notifier';
import { confirm } from '../shared/confirm-dialog';
import { StatusLabel } from '../shared/status-label';

@Component({
  selector: 'app-my-appointments',
  imports: [ClinicPipe, MatButtonModule, RouterLink, StatusLabel],
  templateUrl: './my-appointments.html',
})
export class MyAppointmentsPage {
  private readonly http = inject(HttpClient);
  private readonly dialog = inject(MatDialog);
  private readonly notifier = inject(Notifier);

  protected readonly appointments = httpResource<Appointment[]>(() => '/api/appointments/mine');
  protected readonly upcoming = computed(() => this.all().filter(isUpcoming).reverse());
  protected readonly past = computed(() => this.all().filter((a) => !isUpcoming(a)));
  protected readonly loadError = computed(() => {
    const error = this.appointments.error();
    return error ? errorMessage(error) : '';
  });

  protected cancel(appointment: Appointment): void {
    confirm(this.dialog, {
      title: 'Randevuyu iptal et',
      text: `${formatClinic(appointment.startsAt, 'full')} tarihli ${appointment.treatmentName} randevun iptal edilecek. Saat başka hastalara açılır.`,
      action: 'Randevuyu iptal et',
    })
      .pipe(switchMap(() => this.http.post(`/api/appointments/${appointment.id}/cancel`, null)))
      .subscribe({
        next: () => {
          this.notifier.show('Randevun iptal edildi.');
          this.appointments.reload();
        },
        error: (error: unknown) => {
          this.notifier.error(error);
          this.appointments.reload();
        },
      });
  }

  private all(): Appointment[] {
    return this.appointments.hasValue() ? this.appointments.value() : [];
  }
}

function isUpcoming(appointment: Appointment): boolean {
  return appointment.status === 'BOOKED' && new Date(appointment.startsAt) > new Date();
}
