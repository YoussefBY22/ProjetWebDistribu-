import { Component } from '@angular/core';
import { RouterModule } from '@angular/router';
import { EventCatalogComponent } from '../../components/event-catalog/event-catalog.component';

@Component({
  selector: 'app-events-page',
  standalone: false,
  templateUrl: './events-page.component.html',
  styleUrl: './events-page.component.scss'
})
export class EventsPageComponent {}