import { Component, Input, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Event as EventModel } from '../../../../core/model/event.model';
import { EventService } from '../../../../core/services/event.service';
import { AuthService } from '../../../../core/services/auth.service';
import { EventReservationService } from '../../../../core/services/event-reservation.service';

@Component({
  selector: 'app-event-catalog',
  standalone: false,
  templateUrl: './event-catalog.component.html',
  styleUrl: './event-catalog.component.scss'
})
export class EventCatalogComponent implements OnInit {
  @Input() title = 'Featured Events';
  @Input() subtitle = 'Browse the latest public events and featured experiences on OnFaitOu.';
  @Input() limit = 4;
  @Input() showBrowseAll = true;
  @Input() browseLink = '/events';

  events: EventModel[] = [];
  loading = false;
  error = '';
  // eventId -> already reserved by current user
  alreadyReserved: Set<number> = new Set();
  joinSuccess: { [eventId: number]: boolean } = {};
  joinError: { [eventId: number]: string } = {};

  constructor(
    private readonly eventService: EventService,
    private readonly authService: AuthService,
    private readonly reservationService: EventReservationService,
    private readonly router: Router
  ) {}

  ngOnInit(): void {
    this.loadEvents();
    this.loadUserReservations();
  }

  loadEvents(): void {
    this.loading = true;
    this.error = '';
    this.eventService.getAll().subscribe({
      next: (events) => {
        const sorted = [...(events ?? [])].sort(
          (a, b) => this.toTime(a.startDate) - this.toTime(b.startDate)
        );
        this.events = this.limit > 0 ? sorted.slice(0, this.limit) : sorted;
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading events:', err);
        this.events = [];
        this.error = 'Unable to load events right now.';
        this.loading = false;
      }
    });
  }

  private loadUserReservations(): void {
    const user = this.authService.getCurrentUser();
    if (!user) return;
    this.reservationService.getByUser(user.id).subscribe({
      next: (reservations) => {
        this.alreadyReserved = new Set(reservations.map(r => r.eventId));
      }
    });
  }

  isAlreadyReserved(event: EventModel): boolean {
    return this.alreadyReserved.has(event.id!) || !!this.joinSuccess[event.id!];
  }

  join(event: EventModel): void {
    const user = this.authService.getCurrentUser();
    if (!user) {
      this.router.navigate(['/sign-in']);
      return;
    }
    const eventId = event.id!;
    this.reservationService.create({
      eventId,
      eventName: event.name,
      userId: user.id,
      firstName: user.firstName,
      lastName: user.lastName,
      email: user.email
    }).subscribe({
      next: () => {
        this.joinSuccess[eventId] = true;
        this.alreadyReserved.add(eventId);
        this.joinError[eventId] = '';
      },
      error: (err) => {
        if (err?.status === 409) {
          this.joinError[eventId] = 'Vous avez déjà réservé cet événement.';
          this.alreadyReserved.add(eventId);
        } else {
          this.joinError[eventId] = 'Erreur lors de la réservation.';
        }
      }
    });
  }

  trackByEventId(_: number, event: EventModel): number {
    return event.id ?? 0;
  }

  getImageUrl(event: EventModel): string {
    return this.eventService.resolveImageUrl(event.image);
  }

  getStatusLabel(event: EventModel): string {
    const status = (event.status ?? '').trim();
    return status ? status : 'Upcoming';
  }

  getOccupancyLabel(event: EventModel): string {
    const current = Number(event.currentParticipants ?? 0);
    const max = Number(event.maxParticipants ?? 0);
    return max ? `${current} / ${max} participants` : `${current} participants`;
  }

  private toTime(value: string | Date): number {
    const t = new Date(value).getTime();
    return Number.isNaN(t) ? 0 : t;
  }
}
