import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { EventItem, EventPage, EventUpdate, EventWrite } from './models/event.model';

@Injectable({ providedIn: 'root' })
export class EventApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api/events';

  list(page: number, size: number): Observable<EventPage> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<EventPage>(this.baseUrl, { params });
  }

  findById(id: number): Observable<EventItem> {
    return this.http.get<EventItem>(`${this.baseUrl}/${id}`);
  }

  create(request: EventWrite): Observable<EventItem> {
    return this.http.post<EventItem>(this.baseUrl, request);
  }

  update(id: number, request: EventUpdate): Observable<EventItem> {
    return this.http.put<EventItem>(`${this.baseUrl}/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
