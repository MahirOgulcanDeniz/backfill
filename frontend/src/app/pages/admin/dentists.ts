import { HttpClient, httpResource } from '@angular/common/http';
import { Component, computed, inject } from '@angular/core';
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
import { Dentist, Treatment } from '../../core/models';
import { Notifier } from '../../core/notifier';

interface DentistDialogData {
  dentist: Dentist | null;
  treatments: Treatment[];
}

@Component({
  selector: 'app-dentist-dialog',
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
    <h2 mat-dialog-title>{{ data.dentist ? 'Hekimi düzenle' : 'Hekim ekle' }}</h2>
    <form #form="ngForm" (ngSubmit)="form.valid && save()">
      <mat-dialog-content class="dialog-form">
        <mat-form-field>
          <mat-label>Ad soyad</mat-label>
          <input
            matInput
            name="fullName"
            required
            maxlength="100"
            pattern=".*\\S.*"
            [(ngModel)]="value.fullName"
          />
          <mat-error>Hekimin adını yaz.</mat-error>
        </mat-form-field>
        <mat-form-field>
          <mat-label>Verdiği hizmetler</mat-label>
          <mat-select multiple name="treatments" [(ngModel)]="value.treatmentIds">
            @for (treatment of data.treatments; track treatment.id) {
              <mat-option [value]="treatment.id">{{ treatment.name }}</mat-option>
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
class DentistDialog {
  private readonly http = inject(HttpClient);
  private readonly notifier = inject(Notifier);
  private readonly dialogRef = inject(MatDialogRef);
  protected readonly data = inject<DentistDialogData>(MAT_DIALOG_DATA);

  protected readonly value = {
    fullName: this.data.dentist?.fullName ?? '',
    active: this.data.dentist?.active ?? true,
    treatmentIds: this.data.dentist?.treatmentIds ?? [],
  };

  protected save(): void {
    const url = '/api/admin/dentists';
    const request = this.data.dentist
      ? this.http.put(`${url}/${this.data.dentist.id}`, this.value)
      : this.http.post(url, this.value);
    request.subscribe({
      next: () => this.dialogRef.close(true),
      error: (error: unknown) => this.notifier.error(error),
    });
  }
}

@Component({
  selector: 'app-admin-dentists',
  imports: [MatButtonModule],
  template: `
    <div class="page">
      <h1>Hekimler</h1>
      <div>
        <button matButton="filled" [disabled]="!treatments.hasValue()" (click)="edit(null)">
          Hekim ekle
        </button>
      </div>
      <ul class="rows">
        @for (dentist of rows(); track dentist.id) {
          <li class="row">
            <div>
              <strong>{{ dentist.fullName }}</strong>
              <p class="soft">{{ dentist.treatmentNames || 'Henüz hizmet tanımlı değil' }}</p>
            </div>
            <div class="actions">
              @if (!dentist.active) {
                <span class="status passive">Pasif</span>
              }
              <button matButton (click)="edit(dentist)">Düzenle</button>
            </div>
          </li>
        }
      </ul>
    </div>
  `,
})
export class AdminDentists {
  private readonly dialog = inject(MatDialog);
  private readonly dentists = httpResource<Dentist[]>(() => '/api/admin/dentists');
  protected readonly treatments = httpResource<Treatment[]>(() => '/api/admin/treatments');

  protected readonly rows = computed(() => {
    const treatments = this.treatments.hasValue() ? this.treatments.value() : [];
    const dentists = this.dentists.hasValue() ? this.dentists.value() : [];
    return dentists.map((dentist) => ({
      ...dentist,
      treatmentNames: treatments
        .filter((treatment) => dentist.treatmentIds.includes(treatment.id))
        .map((treatment) => treatment.name)
        .join(', '),
    }));
  });

  protected edit(dentist: Dentist | null): void {
    const treatments = this.treatments.hasValue() ? this.treatments.value() : [];
    this.dialog
      .open<DentistDialog, DentistDialogData>(DentistDialog, { data: { dentist, treatments } })
      .afterClosed()
      .subscribe((saved) => saved && this.dentists.reload());
  }
}
