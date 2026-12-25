import { HttpClient, httpResource } from '@angular/common/http';
import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { ClinicPipe } from '../../core/clinic-time';
import { DayOfWeek, WorkingHours, WorkingInterval } from '../../core/models';
import { Notifier } from '../../core/notifier';
import { DentistSelect } from './dentist-select';

interface Day {
  id: DayOfWeek;
  name: string;
  intervals: WorkingInterval[];
}

const dayNames: [DayOfWeek, string][] = [
  ['MONDAY', 'Pazartesi'],
  ['TUESDAY', 'Salı'],
  ['WEDNESDAY', 'Çarşamba'],
  ['THURSDAY', 'Perşembe'],
  ['FRIDAY', 'Cuma'],
  ['SATURDAY', 'Cumartesi'],
  ['SUNDAY', 'Pazar'],
];

@Component({
  selector: 'app-admin-working-hours',
  imports: [
    ClinicPipe,
    DentistSelect,
    MatButtonModule,
    MatFormFieldModule,
    MatSelectModule,
    MatSlideToggleModule,
  ],
  templateUrl: './working-hours.html',
  styleUrl: './working-hours.scss',
})
export class AdminWorkingHours {
  private readonly http = inject(HttpClient);
  private readonly notifier = inject(Notifier);

  protected readonly times = Array.from({ length: 96 }, (_, i) => {
    const pad = (value: number) => String(value).padStart(2, '0');
    return `${pad(Math.floor(i / 4))}:${pad((i % 4) * 15)}`;
  });

  protected readonly dentistId = signal<number | null>(null);
  protected readonly saving = signal(false);
  protected readonly hours = httpResource<WorkingHours>(() =>
    this.dentistId() ? `/api/admin/dentists/${this.dentistId()}/working-hours` : undefined,
  );
  protected readonly affected = computed(() =>
    this.hours.hasValue() ? this.hours.value().affectedAppointments : [],
  );
  protected readonly days = linkedSignal<Day[]>(() => {
    const intervals = this.hours.hasValue() ? this.hours.value().intervals : [];
    return dayNames.map(([id, name]) => ({
      id,
      name,
      intervals: intervals
        .filter((interval) => interval.dayOfWeek === id)
        .map((interval) => ({
          ...interval,
          startTime: interval.startTime.slice(0, 5),
          endTime: interval.endTime.slice(0, 5),
        })),
    }));
  });

  protected toggle(day: Day, open: boolean): void {
    this.replace(
      day,
      open ? [newInterval(day, '09:00', '12:30'), newInterval(day, '13:30', '18:00')] : [],
    );
  }

  protected add(day: Day): void {
    const last = day.intervals.at(-1)?.endTime ?? '09:00';
    const start = Math.min(this.times.indexOf(last) + 2, this.times.length - 2);
    this.replace(day, [
      ...day.intervals,
      newInterval(day, this.times[start], this.times[Math.min(start + 8, this.times.length - 1)]),
    ]);
  }

  protected remove(day: Day, index: number): void {
    this.replace(
      day,
      day.intervals.filter((_, i) => i !== index),
    );
  }

  protected change(day: Day, index: number, field: 'startTime' | 'endTime', value: string): void {
    this.replace(
      day,
      day.intervals.map((interval, i) =>
        i === index ? { ...interval, [field]: value } : interval,
      ),
    );
  }

  protected save(): void {
    const intervals = this.days().flatMap((day) => day.intervals);
    if (this.days().some(hasInvalidIntervals)) {
      this.notifier.show(
        'Her aralık başladıktan sonra bitmeli ve aynı günün aralıkları çakışmamalı.',
      );
      return;
    }
    this.saving.set(true);
    this.http
      .put<WorkingHours>(`/api/admin/dentists/${this.dentistId()}/working-hours`, { intervals })
      .subscribe({
        next: (hours) => {
          this.saving.set(false);
          this.hours.set(hours);
          this.notifier.show('Çalışma saatleri kaydedildi.');
        },
        error: (error: unknown) => {
          this.saving.set(false);
          this.notifier.error(error);
        },
      });
  }

  private replace(day: Day, intervals: WorkingInterval[]): void {
    this.days.update((days) => days.map((d) => (d.id === day.id ? { ...d, intervals } : d)));
  }
}

function newInterval(day: Day, startTime: string, endTime: string): WorkingInterval {
  return { dayOfWeek: day.id, startTime, endTime };
}

function hasInvalidIntervals(day: Day): boolean {
  const sorted = [...day.intervals].sort((a, b) => a.startTime.localeCompare(b.startTime));
  return sorted.some(
    (interval, i) =>
      interval.startTime >= interval.endTime ||
      (i > 0 && interval.startTime < sorted[i - 1].endTime),
  );
}
