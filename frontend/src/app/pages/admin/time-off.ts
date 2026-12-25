import { HttpClient, httpResource } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { switchMap } from 'rxjs';
import { ClinicPipe, addDays, clinicToday, formatClinic, toInstant } from '../../core/clinic-time';
import { TimeOff } from '../../core/models';
import { Notifier } from '../../core/notifier';
import { confirm } from '../../shared/confirm-dialog';
import { DateField } from '../../shared/date-field';
import { DentistSelect } from './dentist-select';

@Component({
  selector: 'app-admin-time-off',
  imports: [
    ClinicPipe,
    DateField,
    DentistSelect,
    FormsModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
  ],
  template: `
    <div class="page">
      <h1>İzin günleri</h1>
      <div class="filters"><app-dentist-select (dentistId)="dentistId.set($event)" /></div>

      <section>
        <h2>İzin ekle</h2>
        <div class="filters">
          <app-date-field label="İlk gün" [(value)]="from" [min]="today" />
          <app-date-field label="Son gün (dahil)" [(value)]="to" [min]="from()" />
          <mat-form-field subscriptSizing="dynamic">
            <mat-label>Açıklama (isteğe bağlı)</mat-label>
            <input matInput maxlength="200" [(ngModel)]="reason" />
          </mat-form-field>
          <button matButton="filled" [disabled]="!dentistId() || from() > to()" (click)="add()">
            İzin ekle
          </button>
        </div>
      </section>

      <section>
        <h2>Yaklaşan izinler</h2>
        @if (rows().length > 0) {
          <ul class="rows">
            @for (item of rows(); track item.id) {
              <li class="row">
                <div>
                  <strong>{{ item.startsAt | clinic }}</strong>
                  <p>Dönüş: {{ item.endsAt | clinic }}</p>
                  <p class="soft">{{ item.reason }}</p>
                </div>
                <button matButton (click)="remove(item)">Sil</button>
              </li>
            }
          </ul>
        } @else if (!timeOff.isLoading()) {
          <p class="empty">Bu hekimin yaklaşan izni yok.</p>
        }
      </section>
    </div>
  `,
  styles: `
    .filters {
      align-items: center;
    }
  `,
})
export class AdminTimeOff {
  private readonly http = inject(HttpClient);
  private readonly dialog = inject(MatDialog);
  private readonly notifier = inject(Notifier);

  protected readonly today = clinicToday();
  protected readonly dentistId = signal<number | null>(null);
  protected readonly from = signal(addDays(this.today, 1));
  protected readonly to = signal(addDays(this.today, 1));
  protected readonly reason = signal('');

  private readonly url = computed(() => `/api/admin/dentists/${this.dentistId()}/time-off`);
  protected readonly timeOff = httpResource<TimeOff[]>(() =>
    this.dentistId() ? this.url() : undefined,
  );
  protected readonly rows = computed(() => (this.timeOff.hasValue() ? this.timeOff.value() : []));

  protected add(): void {
    this.http
      .post(this.url(), {
        startsAt: toInstant(this.from(), '00:00'),
        endsAt: toInstant(addDays(this.to(), 1), '00:00'),
        reason: this.reason().trim() || null,
      })
      .subscribe({
        next: () => {
          this.reason.set('');
          this.notifier.show('İzin eklendi.');
          this.timeOff.reload();
        },
        error: (error: unknown) => this.notifier.error(error),
      });
  }

  protected remove(item: TimeOff): void {
    confirm(this.dialog, {
      title: 'İzni sil',
      text: `${formatClinic(item.startsAt, 'full')} tarihinde başlayan izin silinecek ve saatler randevuya açılacak.`,
      action: 'İzni sil',
    })
      .pipe(switchMap(() => this.http.delete(`${this.url()}/${item.id}`)))
      .subscribe({
        next: () => this.timeOff.reload(),
        error: (error: unknown) => this.notifier.error(error),
      });
  }
}
