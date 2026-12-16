import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { EventDetail } from './event-detail';
import { EventForm } from './event-form';
import { EventList } from './event-list';

const routes: Routes = [
  { path: '', component: EventList },
  { path: 'new', component: EventForm },
  { path: ':id/edit', component: EventForm },
  { path: ':id', component: EventDetail },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class EventsRoutingModule {}
