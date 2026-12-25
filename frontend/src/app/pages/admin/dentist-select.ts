import { httpResource } from '@angular/common/http';
import { Component, linkedSignal, output, effect } from '@angular/core';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { Dentist } from '../../core/models';

/** Lets the admin pick whose schedule to edit, starting with the first dentist. */
@Component({
  selector: 'app-dentist-select',
  imports: [MatFormFieldModule, MatSelectModule],
  template: `
    <mat-form-field subscriptSizing="dynamic">
      <mat-label>Hekim</mat-label>
      <mat-select [value]="selected()" (valueChange)="selected.set($event)">
        @for (dentist of dentists.value(); track dentist.id) {
          <mat-option [value]="dentist.id">{{ dentist.fullName }}</mat-option>
        }
      </mat-select>
    </mat-form-field>
  `,
})
export class DentistSelect {
  readonly dentistId = output<number>();
  protected readonly dentists = httpResource<Dentist[]>(() => '/api/admin/dentists', {
    defaultValue: [],
  });
  protected readonly selected = linkedSignal<number | null>(() =>
    this.dentists.hasValue() ? (this.dentists.value()[0]?.id ?? null) : null,
  );

  constructor() {
    effect(() => {
      const id = this.selected();
      if (id !== null) {
        this.dentistId.emit(id);
      }
    });
  }
}
