import { NgModule } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { SharedModule } from '../../shared/shared-module';
import { EventDetail } from './event-detail';
import { EventForm } from './event-form';
import { EventList } from './event-list';
import { EventsRoutingModule } from './events-routing-module';

@NgModule({
  declarations: [EventList, EventForm, EventDetail],
  imports: [SharedModule, ReactiveFormsModule, EventsRoutingModule],
})
export class EventsModule {}
