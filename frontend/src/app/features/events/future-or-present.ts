import { AbstractControl, ValidationErrors } from '@angular/forms';

export function futureOrPresent(control: AbstractControl): ValidationErrors | null {
  const value = control.value as string | null;
  if (!value) {
    return null;
  }
  const selected = new Date(value);
  if (Number.isNaN(selected.getTime())) {
    return { date: true };
  }
  const now = new Date();
  now.setSeconds(0, 0);
  return selected < now ? { past: true } : null;
}
