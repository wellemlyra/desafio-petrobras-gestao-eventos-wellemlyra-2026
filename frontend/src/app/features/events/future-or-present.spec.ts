import { FormControl } from '@angular/forms';
import { futureOrPresent } from './future-or-present';

describe('futureOrPresent', () => {
  it('accepts a future date and rejects a past one', () => {
    const future = new FormControl('2099-01-01T10:00', futureOrPresent);
    const past = new FormControl('2000-01-01T10:00', futureOrPresent);

    expect(future.errors).toBeNull();
    expect(past.errors).toEqual({ past: true });
  });

  it('ignores an empty value', () => {
    expect(futureOrPresent(new FormControl(''))).toBeNull();
  });
});
