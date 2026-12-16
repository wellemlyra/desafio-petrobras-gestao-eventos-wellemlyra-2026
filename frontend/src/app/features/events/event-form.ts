import { Component, DestroyRef, ElementRef, inject, signal, ViewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, Validators } from '@angular/forms';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Title } from '@angular/platform-browser';
import { ActivatedRoute, Router } from '@angular/router';
import { ApiProblemError } from '../../core/api-problem';
import { EventApiService } from '../../core/event-api.service';
import { ApiProblem, EventWrite } from '../../core/models/event.model';
import { toApiDateTime, toDateTimeLocal } from '../../shared/format-civil-date-time';
import { futureOrPresent } from './future-or-present';

@Component({
  selector: 'app-event-form',
  standalone: false,
  templateUrl: './event-form.html',
  styleUrl: './event-form.scss',
})
export class EventForm {
  @ViewChild('eventDateTimeInput') private dateTimeInput?: ElementRef<HTMLInputElement>;

  private readonly api = inject(EventApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly snackBar = inject(MatSnackBar);
  private readonly formBuilder = inject(FormBuilder);

  protected readonly minDateTime = toDateTimeLocal(new Date());
  readonly form = this.formBuilder.nonNullable.group({
    title: ['', [Validators.required, Validators.maxLength(100)]],
    description: ['', [Validators.maxLength(1000)]],
    eventDateTime: ['', [Validators.required, futureOrPresent]],
    location: ['', [Validators.required, Validators.maxLength(200)]],
  });

  protected eventId: number | null = null;
  protected version = 0;
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly missing = signal(false);
  protected readonly banner = signal<string | null>(null);
  protected readonly submitAttempted = signal(false);

  constructor() {
    const rawId = this.route.snapshot.paramMap.get('id');
    const parsedId = rawId == null ? null : Number(rawId);
    this.eventId = parsedId != null && Number.isInteger(parsedId) && parsedId > 0 ? parsedId : null;
    this.missing.set(rawId != null && this.eventId == null);
    inject(Title).setTitle(
      this.eventId == null ? 'Novo evento · Gestão de Eventos' : 'Editar evento · Gestão de Eventos',
    );
    if (this.eventId != null) {
      this.loading.set(true);
      this.api
        .findById(this.eventId)
        .pipe(takeUntilDestroyed(inject(DestroyRef)))
        .subscribe({
          next: (event) => {
            this.version = event.version;
            this.form.setValue({
              title: event.title,
              description: event.description ?? '',
              eventDateTime: toDateTimeLocal(event.eventDateTime),
              location: event.location,
            });
            this.loading.set(false);
          },
          error: (error: ApiProblemError) => {
            this.loading.set(false);
            this.missing.set(error.problem.status === 404);
            this.banner.set(error.problem.detail);
          },
        });
    }
  }

  protected fieldMessage(name: 'title' | 'description' | 'eventDateTime' | 'location'): string | null {
    const control = this.form.controls[name];
    if (!this.submitAttempted() && !control.touched && !control.dirty) {
      return null;
    }
    if (control.hasError('required')) {
      if (name === 'eventDateTime') {
        return 'Informe a data e a hora.';
      }
      return name === 'location' ? 'Informe o local.' : 'Informe o título.';
    }
    if (control.hasError('maxlength')) {
      const limit = name === 'description' ? 1000 : name === 'location' ? 200 : 100;
      return `Use no máximo ${limit} caracteres.`;
    }
    if (control.hasError('past')) {
      return 'A data do evento não pode estar no passado.';
    }
    if (control.hasError('server')) {
      return String(control.getError('server'));
    }
    return null;
  }

  protected openDateTimePicker(): void {
    const input = this.dateTimeInput?.nativeElement;
    if (!input) {
      return;
    }
    input.focus();
    if (typeof input.showPicker === 'function') {
      input.showPicker();
    } else {
      input.click();
    }
  }

  submit(): void {
    this.banner.set(null);
    this.submitAttempted.set(true);
    this.form.markAllAsTouched();
    if (this.form.invalid || this.saving()) {
      return;
    }
    this.saving.set(true);
    const request = this.payload();
    const save = this.eventId == null
      ? this.api.create(request)
      : this.api.update(this.eventId, { ...request, version: this.version });

    save.subscribe({
      next: (event) => {
        this.snackBar.open(this.eventId == null ? 'Evento criado.' : 'Evento atualizado.', 'Fechar', {
          duration: 4000,
        });
        void this.router.navigate(['/events', event.id]);
      },
      error: (error: ApiProblemError) => {
        this.saving.set(false);
        this.applyProblem(error.problem);
      },
    });
  }

  private payload(): EventWrite {
    const value = this.form.getRawValue();
    const description = value.description.trim();
    return {
      title: value.title.trim(),
      description: description.length === 0 ? null : description,
      eventDateTime: toApiDateTime(value.eventDateTime),
      location: value.location.trim(),
    };
  }

  private applyProblem(problem: ApiProblem): void {
    this.banner.set(problem.detail);
    for (const violation of problem.errors ?? []) {
      const control = this.form.get(violation.field);
      control?.setErrors({ server: violation.message });
      control?.markAsTouched();
    }
  }
}
