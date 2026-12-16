import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { EventApiService } from './event-api.service';
import { EventItem } from './models/event.model';

describe('EventApiService', () => {
  let service: EventApiService;
  let http: HttpTestingController;

  const event: EventItem = {
    id: 7,
    title: 'Oficina',
    description: null,
    eventDateTime: '2026-12-20T14:30:00',
    location: 'Auditório',
    createdAt: '2026-12-15T11:00:00',
    updatedAt: '2026-12-15T11:00:00',
    version: 0,
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(EventApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('requests a page of events', () => {
    service.list(1, 5).subscribe((page) => {
      expect(page.totalElements).toBe(1);
      expect(page.content[0].title).toBe('Oficina');
    });

    const request = http.expectOne((call) => call.url === '/api/events');
    expect(request.request.method).toBe('GET');
    expect(request.request.params.get('page')).toBe('1');
    expect(request.request.params.get('size')).toBe('5');
    request.flush({ content: [event], page: 1, size: 5, totalElements: 1, totalPages: 1 });
  });

  it('creates an event', () => {
    service.create({
      title: 'Oficina',
      description: null,
      eventDateTime: '2026-12-20T14:30:00',
      location: 'Auditório',
    }).subscribe((created) => expect(created.id).toBe(7));

    const request = http.expectOne('/api/events');
    expect(request.request.method).toBe('POST');
    request.flush(event);
  });

  it('updates and deletes by id', () => {
    service.update(7, {
      title: 'Palestra',
      description: 'Agenda',
      eventDateTime: '2026-12-20T14:30:00',
      location: 'Sala',
      version: 0,
    }).subscribe((updated) => expect(updated.version).toBe(0));
    http.expectOne('/api/events/7').flush(event);

    service.delete(7).subscribe();
    const deletion = http.expectOne('/api/events/7');
    expect(deletion.request.method).toBe('DELETE');
    deletion.flush(null);
  });
});
