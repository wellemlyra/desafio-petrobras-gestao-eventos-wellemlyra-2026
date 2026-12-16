import { Pipe, PipeTransform } from '@angular/core';
import { formatCivilDateTime } from './format-civil-date-time';

@Pipe({
  name: 'eventDate',
  standalone: false,
})
export class EventDatePipe implements PipeTransform {
  transform(value: string | null | undefined): string {
    return formatCivilDateTime(value);
  }
}
