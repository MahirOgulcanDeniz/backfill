import { HttpClient, httpResource } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import {
  MAT_DIALOG_DATA,
  MatDialog,
  MatDialogModule,
  MatDialogRef,
} from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { Treatment } from '../../core/models';
import { Notifier } from '../../core/notifier';

@Component({
  selector: 'app-treatment-dialog',
  imports: [
    FormsModule,
    MatButtonModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatSlideToggleModule,
  ],
  template: `
    <h2 mat-dialog-title>{{ treatment ? 'Hizmeti düzenle' : 'Hizmet ekle' }}</h2>
    <form #form="ngForm" (ngSubmit)="form.valid && save()">
      <mat-dialog-content class="dialog-form">
        <mat-form-field>
          <mat-label>Ad</mat-label>
          <input
            matInput
            name="name"
            required
            maxlength="100"
            pattern=".*\\S.*"
            [(ngModel)]="value.name"
          />
          <mat-error>Hizmetin adını yaz.</mat-error>
        </mat-form-field>
        <mat-form-field>
          <mat-label>Süre</mat-label>
          <mat-select name="duration" [(ngModel)]="value.durationMinutes">
            @for (minutes of durations; track minutes) {
              <mat-option [value]="minutes">{{ minutes }} dakika</mat-option>
            }
          </mat-select>
        </mat-form-field>
        <mat-slide-toggle name="active" [(ngModel)]="value.active">Randevuya açık</mat-slide-toggle>
      </mat-dialog-content>
      <mat-dialog-actions align="end">
        <button matButton type="button" mat-dialog-close>Vazgeç</button>
        <button matButton="filled">Kaydet</button>
      </mat-dialog-actions>
    </form>
  `,
})
class TreatmentDialog {
  private readonly http = inject(HttpClient);
  private readonly notifier = inject(Notifier);
  private readonly dialogRef = inject(MatDialogRef);
  protected readonly treatment = inject<Treatment | null>(MAT_DIALOG_DATA);

  protected readonly value = {
    name: this.treatment?.name ?? '',
    durationMinutes: this.treatment?.durationMinutes ?? 30,
    active: this.treatment?.active ?? true,
  };
  protected readonly durations = [
    ...new Set([15, 30, 45, 60, 75, 90, 120, 150, 180, this.value.durationMinutes]),
  ].sort((a, b) => a - b);

  protected save(): void {
    const url = '/api/admin/treatments';
    const request = this.treatment
      ? this.http.put(`${url}/${this.treatment.id}`, this.value)
      : this.http.post(url, this.value);
    request.subscribe({
      next: () => this.dialogRef.close(true),
      error: (error: unknown) => this.notifier.error(error),
    });
  }
}

@Component({
  selector: 'app-admin-treatments',
  imports: [MatButtonModule],
  template: `
    <div class="page">
      <h1>Hizmetler</h1>
      <div><button matButton="filled" (click)="edit(null)">Hizmet ekle</button></div>
      <ul class="rows">
        @for (treatment of treatments.hasValue() ? treatments.value() : []; track treatment.id) {
          <li class="row">
            <div>
              <strong>{{ treatment.name }}</strong>
              <p class="soft">{{ treatment.durationMinutes }} dakika</p>
            </div>
            <div class="actions">
              @if (!treatment.active) {
                <span class="status passive">Pasif</span>
              }
              <button matButton (click)="edit(treatment)">Düzenle</button>
            </div>
          </li>
        }
      </ul>
    </div>
  `,
})
export class AdminTreatments {
  private readonly dialog = inject(MatDialog);
  protected readonly treatments = httpResource<Treatment[]>(() => '/api/admin/treatments');

  protected edit(treatment: Treatment | null): void {
    this.dialog
      .open(TreatmentDialog, { data: treatment })
      .afterClosed()
      .subscribe((saved) => saved && this.treatments.reload());
  }
}
