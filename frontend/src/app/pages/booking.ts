import { HttpClient, httpResource } from '@angular/common/http';
import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { Router } from '@angular/router';
import { ClinicPipe, addDays, clinicToday, formatClinic } from '../core/clinic-time';
import { errorCode, errorMessage } from '../core/errors';
import { Appointment, DentistSummary, Slot, Treatment } from '../core/models';
import { Notifier } from '../core/notifier';
import { DateField } from '../shared/date-field';

const DAYS_IN_STRIP = 14;

@Component({
  selector: 'app-booking',
  imports: [ClinicPipe, DateField, MatButtonModule, MatFormFieldModule, MatSelectModule],
  templateUrl: './booking.html',
  styleUrl: './booking.scss',
})
export class BookingPage {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly notifier = inject(Notifier);

  protected readonly today = clinicToday();
  protected readonly days = Array.from({ length: DAYS_IN_STRIP }, (_, i) => {
    const date = addDays(this.today, i);
    const noon = new Date(`${date}T12:00:00Z`);
    return {
      date,
      weekday: noon.toLocaleDateString('tr-TR', { weekday: 'short', timeZone: 'UTC' }),
      day: noon.toLocaleDateString('tr-TR', { day: 'numeric', month: 'short', timeZone: 'UTC' }),
    };
  });

  protected readonly treatmentId = signal<number | null>(null);
  protected readonly date = signal(addDays(this.today, 1));

  protected readonly treatments = httpResource<Treatment[]>(() => '/api/treatments', {
    defaultValue: [],
  });
  protected readonly dentists = httpResource<DentistSummary[]>(
    () => (this.treatmentId() ? `/api/dentists?treatmentId=${this.treatmentId()}` : undefined),
    { defaultValue: [] },
  );

  /** Keeps the chosen dentist when the new treatment is also theirs, else picks the first. */
  protected readonly dentistId = linkedSignal<DentistSummary[], number | null>({
    source: () => (this.dentists.hasValue() ? this.dentists.value() : []),
    computation: (dentists, previous) =>
      dentists.find((d) => d.id === previous?.value)?.id ?? dentists[0]?.id ?? null,
  });

  protected readonly slots = httpResource<Slot[]>(
    () => {
      const [treatmentId, dentistId] = [this.treatmentId(), this.dentistId()];
      return treatmentId && dentistId
        ? { url: '/api/availability', params: { treatmentId, dentistId, date: this.date() } }
        : undefined;
    },
    { defaultValue: [] },
  );
  protected readonly parts = computed(() => {
    const slots = this.slots.hasValue() ? this.slots.value() : [];
    const isMorning = (slot: Slot) => Number(formatClinic(slot.startsAt, 'time').slice(0, 2)) < 12;
    return [
      { name: 'Öğleden önce', slots: slots.filter(isMorning) },
      { name: 'Öğleden sonra', slots: slots.filter((slot) => !isMorning(slot)) },
    ].filter((part) => part.slots.length > 0);
  });

  /** Falls back to nothing whenever the list of slots changes. */
  protected readonly selected = linkedSignal<Slot[], Slot | null>({
    source: () => (this.slots.hasValue() ? this.slots.value() : []),
    computation: () => null,
  });
  protected readonly booking = signal(false);

  protected readonly slotsError = computed(() => {
    const error = this.slots.error() ?? this.dentists.error() ?? this.treatments.error();
    return error ? errorMessage(error) : '';
  });

  protected book(slot: Slot): void {
    if (this.booking()) {
      return;
    }
    this.booking.set(true);
    this.http
      .post<Appointment>('/api/appointments', {
        treatmentId: this.treatmentId(),
        dentistId: this.dentistId(),
        startsAt: slot.startsAt,
      })
      .subscribe({
        next: (appointment) => {
          this.notifier.show(`Randevun alındı: ${formatClinic(appointment.startsAt, 'full')}`);
          this.router.navigateByUrl('/randevularim');
        },
        error: (error: unknown) => {
          this.booking.set(false);
          this.notifier.error(error);
          if (errorCode(error) !== 'PATIENT_OVERLAP') {
            this.slots.reload();
          }
        },
      });
  }
}
