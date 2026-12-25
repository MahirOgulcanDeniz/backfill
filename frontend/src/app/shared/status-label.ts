import { Component, computed, input } from '@angular/core';
import { AppointmentStatus } from '../core/models';

export const statusNames: Record<AppointmentStatus, string> = {
  HELD: 'Teklifte',
  BOOKED: 'Onaylı',
  CANCELLED: 'İptal edildi',
  RELEASED: 'Teklif sonuçsuz',
  NO_SHOW: 'Gelmedi',
};

@Component({
  selector: 'app-status-label',
  template: `<span class="status {{ status() }}">{{ name() }}</span>`,
})
export class StatusLabel {
  readonly status = input.required<AppointmentStatus>();
  protected readonly name = computed(() => statusNames[this.status()]);
}
