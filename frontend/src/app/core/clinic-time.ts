import { Pipe, PipeTransform } from '@angular/core';

/** The clinic's wall clock is shown whatever time zone the browser is in. */
const ZONE = 'Europe/Istanbul';
/** Turkey has stayed on UTC+3 all year since 2016. */
const OFFSET = '+03:00';

const formats = {
  time: { hour: '2-digit', minute: '2-digit' },
  day: { weekday: 'long', day: 'numeric', month: 'long' },
  full: {
    weekday: 'short',
    day: 'numeric',
    month: 'long',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  },
} satisfies Record<string, Intl.DateTimeFormatOptions>;

export type ClinicFormat = keyof typeof formats;

export function formatClinic(value: string | Date, format: ClinicFormat): string {
  return new Intl.DateTimeFormat('tr-TR', { ...formats[format], timeZone: ZONE }).format(
    new Date(value),
  );
}

@Pipe({ name: 'clinic' })
export class ClinicPipe implements PipeTransform {
  transform(value: string | Date, format: ClinicFormat = 'full'): string {
    return formatClinic(value, format);
  }
}

/** Calendar dates travel as yyyy-MM-dd strings. */
export function clinicToday(): string {
  return new Intl.DateTimeFormat('en-CA', { timeZone: ZONE }).format(new Date());
}

export function addDays(date: string, days: number): string {
  const result = new Date(`${date}T12:00:00Z`);
  result.setUTCDate(result.getUTCDate() + days);
  return result.toISOString().slice(0, 10);
}

export function toInstant(date: string, time: string): string {
  return `${date}T${time}:00${OFFSET}`;
}

/** Converts the local midnight a date picker produces, without shifting the day. */
export function fromPicker(date: Date): string {
  const pad = (value: number) => String(value).padStart(2, '0');
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
}

export function toPicker(date: string): Date {
  const [year, month, day] = date.split('-').map(Number);
  return new Date(year, month - 1, day);
}
