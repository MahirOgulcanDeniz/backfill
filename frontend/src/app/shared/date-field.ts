import { Component, computed, input, model } from '@angular/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { fromPicker, toPicker } from '../core/clinic-time';

/** A date picker that speaks yyyy-MM-dd strings. */
@Component({
  selector: 'app-date-field',
  imports: [MatDatepickerModule, MatFormFieldModule, MatInputModule],
  template: `
    <mat-form-field subscriptSizing="dynamic">
      <mat-label>{{ label() }}</mat-label>
      <input
        matInput
        readonly
        [matDatepicker]="picker"
        [value]="pickerValue()"
        [min]="pickerMin()"
        (dateChange)="$event.value && value.set(toText($event.value))"
        (click)="picker.open()"
      />
      <mat-datepicker-toggle matIconSuffix [for]="picker" />
      <mat-datepicker #picker />
    </mat-form-field>
  `,
  styles: `
    :host {
      display: block;
    }
    mat-form-field {
      width: 100%;
    }
  `,
})
export class DateField {
  readonly label = input.required<string>();
  readonly value = model.required<string>();
  readonly min = input<string>();

  protected readonly pickerValue = computed(() => toPicker(this.value()));
  protected readonly pickerMin = computed(() => {
    const min = this.min();
    return min ? toPicker(min) : null;
  });
  protected readonly toText = fromPicker;
}
