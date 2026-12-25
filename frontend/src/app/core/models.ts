export type Role = 'PATIENT' | 'ADMIN';
export type AppointmentStatus = 'HELD' | 'BOOKED' | 'CANCELLED' | 'RELEASED' | 'NO_SHOW';
export type DayOfWeek =
  'MONDAY' | 'TUESDAY' | 'WEDNESDAY' | 'THURSDAY' | 'FRIDAY' | 'SATURDAY' | 'SUNDAY';

export interface Session {
  token: string;
  expiresAt: string;
  fullName: string;
  role: Role;
}

export interface Treatment {
  id: number;
  name: string;
  durationMinutes: number;
  active: boolean;
}

export interface DentistSummary {
  id: number;
  fullName: string;
}

export interface Dentist extends DentistSummary {
  active: boolean;
  treatmentIds: number[];
}

export interface Slot {
  startsAt: string;
  endsAt: string;
}

export interface Appointment extends Slot {
  id: number;
  dentistName: string;
  patientName: string;
  treatmentName: string;
  status: AppointmentStatus;
}

export interface WorkingInterval {
  dayOfWeek: DayOfWeek;
  startTime: string;
  endTime: string;
}

export interface WorkingHours {
  intervals: WorkingInterval[];
  affectedAppointments: Appointment[];
}

export interface TimeOff extends Slot {
  id: number;
  reason: string | null;
}
