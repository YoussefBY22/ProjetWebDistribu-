import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Event as EventModel } from '../../../../core/model/event.model';
import { Infrastructure } from '../../../../core/model/infrastructure.model';
import { EventService } from '../../../../core/services/event.service';

@Component({
  selector: 'app-event-details-page',
  standalone: false,
  templateUrl: './event-details-page.component.html',
  styleUrl: './event-details-page.component.scss'
})
export class EventDetailsPageComponent implements OnInit {
  eventData: EventModel | null = null;
  infrastructure: Infrastructure | null = null;
  loading = true;
  error = '';
  showInfrastructurePopup = false;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly eventService: EventService
  ) {}

  ngOnInit(): void {
    const eventId = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isFinite(eventId) || eventId <= 0) {
      this.error = 'Événement invalide.';
      this.loading = false;
      return;
    }
    this.loadEvent(eventId);
  }

  loadEvent(eventId: number): void {
    this.loading = true;
    this.error = '';

    this.eventService.getById(eventId).subscribe({
      next: (event) => {
        this.eventData = event;
        this.loading = false;
        if (event.infrastructureId) {
          this.loadInfrastructure(event.infrastructureId);
        }
      },
      error: () => {
        this.error = "Impossible de charger l'événement.";
        this.loading = false;
      }
    });
  }

  loadInfrastructure(infrastructureId: number): void {
    this.eventService.getInfrastructureById(infrastructureId).subscribe({
      next: (infra) => {
        this.infrastructure = infra;
      },
      error: () => {
        this.infrastructure = null;
      }
    });
  }

  openInfrastructurePopup(): void {
    if (!this.infrastructure) {
      return;
    }
    this.showInfrastructurePopup = true;
  }

  closeInfrastructurePopup(): void {
    this.showInfrastructurePopup = false;
  }

  getEventImage(): string {
    return this.eventService.resolveImageUrl(this.eventData?.image);
  }

  getInfrastructureImage(): string {
    return this.eventService.resolveImageUrl(this.infrastructure?.images?.[0]?.url || this.eventData?.infrastructureImageUrl || '');
  }
}
