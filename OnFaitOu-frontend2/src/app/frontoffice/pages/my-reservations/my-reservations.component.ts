import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../../../core/services/auth.service';
import { EventReservationService } from '../../../../core/services/event-reservation.service';
import { EventReservation } from '../../../../core/model/event-reservation.model';

@Component({
  selector: 'app-my-reservations',
  standalone: false,
  templateUrl: './my-reservations.component.html',
  styleUrl: './my-reservations.component.scss'
})
export class MyReservationsComponent implements OnInit {
  reservations: EventReservation[] = [];
  loading = false;
  error = '';

  constructor(
    private readonly authService: AuthService,
    private readonly reservationService: EventReservationService
  ) {}

  ngOnInit(): void {
    const user = this.authService.getCurrentUser();
    if (!user) return;
    this.loading = true;
    this.reservationService.getByUser(user.id).subscribe({
      next: (data) => { this.reservations = data; this.loading = false; },
      error: () => { this.error = 'Impossible de charger les réservations.'; this.loading = false; }
    });
  }

  statusClass(status?: string): string {
    if (status === 'CONFIRMER') return 'bg-success';
    if (status === 'REFUSER') return 'bg-danger';
    return 'bg-warning text-dark';
  }

  statusLabel(status?: string): string {
    if (status === 'CONFIRMER') return 'Confirmé';
    if (status === 'REFUSER') return 'Refusé';
    return 'En attente';
  }
}
