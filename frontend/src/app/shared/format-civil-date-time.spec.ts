import {
  formatCivilDate,
  formatCivilDateTime,
  formatCivilTime,
  toApiDateTime,
  toDateTimeLocal,
} from './format-civil-date-time';

describe('formatCivilDateTime', () => {
  it('shows the civil date without shifting the clock', () => {
    expect(formatCivilDateTime('2026-12-20T14:30:00')).toBe('20/12/2026 às 14:30');
    expect(formatCivilDateTime('2026-12-20T14:30:00.2305021')).toBe('20/12/2026 às 14:30');
  });

  it('returns an empty string for missing values', () => {
    expect(formatCivilDateTime(null)).toBe('');
  });
});

describe('date payload helpers', () => {
  it('adds seconds when the input comes from datetime-local', () => {
    expect(toApiDateTime('2026-12-20T14:30')).toBe('2026-12-20T14:30:00');
  });

  it('keeps the first sixteen characters of an API date', () => {
    expect(toDateTimeLocal('2026-12-20T14:30:00.230')).toBe('2026-12-20T14:30');
  });

  it('formats the event date and time separately for the detail view', () => {
    expect(formatCivilDate('2026-12-16T19:55:00')).toBe('16 dez. 2026');
    expect(formatCivilTime('2026-12-16T19:55:00')).toBe('19:55');
  });
});
