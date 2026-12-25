import { addDays, formatClinic, fromPicker, toInstant, toPicker } from './clinic-time';

describe('clinic time', () => {
  it('shows instants on the clinic clock', () => {
    expect(formatClinic('2030-01-07T11:00:00Z', 'time')).toBe('14:00');
    expect(formatClinic('2030-01-07T22:30:00Z', 'day')).toContain('8 Ocak');
  });

  it('moves dates across month and year ends', () => {
    expect(addDays('2030-12-31', 1)).toBe('2031-01-01');
    expect(addDays('2028-03-01', -1)).toBe('2028-02-29');
  });

  it('keeps the calendar day when talking to the date picker', () => {
    expect(fromPicker(toPicker('2030-03-31'))).toBe('2030-03-31');
  });

  it('sends clinic times with their offset', () => {
    expect(new Date(toInstant('2030-01-07', '00:00')).toISOString()).toBe(
      '2030-01-06T21:00:00.000Z',
    );
  });
});
