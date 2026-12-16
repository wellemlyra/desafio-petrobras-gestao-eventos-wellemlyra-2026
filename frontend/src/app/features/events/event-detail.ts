import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Title } from '@angular/platform-browser';
import { ActivatedRoute, Router } from '@angular/router';
import { Subject, catchError, combineLatest, of, startWith, switchMap } from 'rxjs';
import { ApiProblemError } from '../../core/api-problem';
import { EventApiService } from '../../core/event-api.service';
import { EventItem } from '../../core/models/event.model';
import { ConfirmDialog, ConfirmDialogData } from '../../shared/confirm-dialog';
import { formatCivilDate, formatCivilTime } from '../../shared/format-civil-date-time';

@Component({
  selector: 'app-event-detail',
  standalone: false,
  templateUrl: './event-detail.html',
  styleUrl: './event-detail.scss',
})
export class EventDetail {
  private readonly api = inject(EventApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly title = inject(Title);
  private readonly retry$ = new Subject<void>();

  protected readonly event = signal<EventItem | null>(null);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly missing = signal(false);
  protected readonly formatDate = formatCivilDate;
  protected readonly formatTime = formatCivilTime;

  protected eventStatus(dateTime: string): 'Agendado' | 'Data passada' {
    return new Date(dateTime).getTime() >= Date.now() ? 'Agendado' : 'Data passada';
  }

  constructor() {
    combineLatest([this.route.paramMap, this.retry$.pipe(startWith(undefined))])
      .pipe(
        switchMap(([params]) => {
          const id = Number(params.get('id'));
          this.loading.set(true);
          this.error.set(null);
          this.missing.set(false);
          this.event.set(null);
          if (!Number.isInteger(id) || id < 1) {
            this.loading.set(false);
            this.missing.set(true);
            this.error.set('Evento não encontrado.');
            return of(null);
          }
          return this.api.findById(id).pipe(
            catchError((failure: ApiProblemError) => {
              this.loading.set(false);
              this.missing.set(failure.problem.status === 404);
              this.error.set(failure.problem.detail);
              this.title.setTitle('Evento · Gestão de Eventos');
              return of(null);
            }),
          );
        }),
        takeUntilDestroyed(inject(DestroyRef)),
      )
      .subscribe({
        next: (event) => {
          if (!event) {
            this.title.setTitle('Evento · Gestão de Eventos');
            return;
          }
          this.event.set(event);
          this.loading.set(false);
          this.title.setTitle(`${event.title} · Gestão de Eventos`);
        },
        error: (failure: ApiProblemError) => {
          this.loading.set(false);
          this.event.set(null);
          this.missing.set(failure.problem.status === 404);
          this.error.set(failure.problem.detail);
          this.title.setTitle('Evento · Gestão de Eventos');
        },
      });
  }

  protected retry(): void {
    this.retry$.next();
  }

  protected confirmDelete(): void {
    const current = this.event();
    if (!current) {
      return;
    }
    const data: ConfirmDialogData = {
      title: 'Excluir evento',
      message: `“${current.title}” deixará de aparecer na sua agenda. Deseja continuar?`,
      confirmLabel: 'Excluir evento',
    };
    this.dialog
      .open(ConfirmDialog, { data, width: '28rem' })
      .afterClosed()
      .subscribe((confirmed: boolean) => {
        if (!confirmed) {
          return;
        }
        this.api.delete(current.id).subscribe({
          next: () => {
            this.snackBar.open('Evento excluído.', 'Fechar', { duration: 4000 });
            void this.router.navigate(['/events']);
          },
          error: (failure: ApiProblemError) => {
            this.snackBar.open(failure.problem.detail, 'Fechar', { duration: 5000 });
          },
        });
      });
  }
}
