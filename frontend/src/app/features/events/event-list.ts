import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatDialog } from '@angular/material/dialog';
import { PageEvent } from '@angular/material/paginator';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Title } from '@angular/platform-browser';
import { ActivatedRoute, Router } from '@angular/router';
import { EMPTY, Subject, combineLatest, startWith, switchMap } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { ApiProblemError } from '../../core/api-problem';
import { EventApiService } from '../../core/event-api.service';
import { EventItem } from '../../core/models/event.model';
import { ConfirmDialog, ConfirmDialogData } from '../../shared/confirm-dialog';

const PAGE_SIZES = [5, 10, 20, 50];

@Component({
  selector: 'app-event-list',
  standalone: false,
  templateUrl: './event-list.html',
  styleUrl: './event-list.scss',
})
export class EventList {
  private readonly api = inject(EventApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly refresh$ = new Subject<void>();

  protected readonly columns = ['when', 'title', 'location', 'status', 'actions'];
  protected readonly pageSizes = PAGE_SIZES;
  protected readonly events = signal<EventItem[]>([]);
  protected readonly total = signal(0);
  protected readonly page = signal(0);
  protected readonly size = signal(10);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  private lastLoadedPage = 0;
  private lastLoadedSize = 10;

  constructor() {
    inject(Title).setTitle('Eventos · Gestão de Eventos');
    combineLatest([this.route.queryParamMap, this.refresh$.pipe(startWith(undefined))])
      .pipe(
        switchMap(([params]) => {
          this.page.set(readPage(params.get('page')));
          this.size.set(readSize(params.get('size')));
          this.loading.set(true);
          this.error.set(null);
          return this.api.list(this.page(), this.size()).pipe(
            catchError((error: ApiProblemError) => {
              this.loading.set(false);
              this.error.set(error.problem.detail);
              if (this.page() !== this.lastLoadedPage || this.size() !== this.lastLoadedSize) {
                this.events.set([]);
                this.total.set(0);
              }
              return EMPTY;
            }),
          );
        }),
        takeUntilDestroyed(inject(DestroyRef)),
      )
      .subscribe((result) => {
        if (result.content.length === 0 && result.page > 0) {
          void this.router.navigate([], {
            relativeTo: this.route,
            queryParams: { page: result.page - 1, size: this.size() },
          });
          return;
        }
        this.events.set(result.content);
        this.total.set(result.totalElements);
        this.lastLoadedPage = result.page;
        this.lastLoadedSize = this.size();
        this.loading.set(false);
      });
  }

  protected countLabel(): string {
    return this.total() === 1 ? '1 evento' : `${this.total()} eventos`;
  }

  protected eventStatus(dateTime: string): 'Agendado' | 'Concluído' {
    return new Date(dateTime).getTime() >= Date.now() ? 'Agendado' : 'Concluído';
  }

  protected retry(): void {
    this.refresh$.next();
  }

  protected onPage(event: PageEvent): void {
    void this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { page: event.pageIndex, size: event.pageSize },
    });
  }

  protected confirmDelete(event: EventItem): void {
    const data: ConfirmDialogData = {
      title: 'Excluir evento',
      message: `“${event.title}” deixará de aparecer na sua agenda. Deseja continuar?`,
      confirmLabel: 'Excluir evento',
    };
    this.dialog
      .open(ConfirmDialog, { data, width: '28rem' })
      .afterClosed()
      .subscribe((confirmed: boolean) => {
        if (!confirmed) {
          return;
        }
        this.api.delete(event.id).subscribe({
          next: () => {
            this.snackBar.open('Evento excluído.', 'Fechar', { duration: 4000 });
            this.refresh$.next();
          },
          error: (error: ApiProblemError) => {
            this.snackBar.open(error.problem.detail, 'Fechar', { duration: 5000 });
          },
        });
      });
  }
}

function readPage(value: string | null): number {
  const parsed = Number(value);
  return Number.isInteger(parsed) && parsed >= 0 ? parsed : 0;
}

function readSize(value: string | null): number {
  const parsed = Number(value);
  return PAGE_SIZES.includes(parsed) ? parsed : 10;
}
