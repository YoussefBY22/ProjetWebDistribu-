import { Component, OnInit } from '@angular/core';
import { EventReservation } from '../../../../../core/model/event-reservation.model';
import { EventReservationService } from '../../../../../core/services/event-reservation.service';

interface EventStat {
  eventId: number;
  eventName: string;
  total: number;
}

@Component({
  selector: 'app-reservation-management',
  standalone: false,
  templateUrl: './reservation-management.component.html',
  styles: [`
    .progress { border-radius: 4px; background: #e9ecef; }
    .progress-bar { transition: width 0.4s ease; }
  `]
})
export class ReservationManagementComponent implements OnInit {
  reservations: EventReservation[] = [];
  stats: EventStat[] = [];
  loading = false;
  error = '';
  searchDate = '';

  readonly statuses = ['EN_ATTENTE', 'CONFIRMER', 'REFUSER'];

  constructor(private readonly service: EventReservationService) {}

  ngOnInit(): void {
    this.load();
    this.loadStats();
  }

  load(): void {
    this.loading = true;
    this.service.getAll().subscribe({
      next: (data) => { this.reservations = data; this.loading = false; },
      error: () => { this.error = 'Erreur de chargement.'; this.loading = false; }
    });
  }

  search(): void {
    if (!this.searchDate) { this.load(); return; }
    this.loading = true;
    this.service.searchByDate(this.searchDate).subscribe({
      next: (data) => { this.reservations = data; this.loading = false; },
      error: () => { this.error = 'Erreur de recherche.'; this.loading = false; }
    });
  }

  clearSearch(): void {
    this.searchDate = '';
    this.load();
  }

  loadStats(): void {
    this.service.getStatsByEvent().subscribe({
      next: (data) => {
        console.log('Stats reçues:', data);
        this.stats = data;
      },
      error: (err) => {
        console.error('Erreur stats:', err);
      }
    });
  }

  updateStatus(id: number, status: string): void {
    this.service.updateStatus(id, status).subscribe({
      next: (updated) => {
        const idx = this.reservations.findIndex(r => r.id === id);
        if (idx !== -1) this.reservations[idx] = updated;
        this.loadStats();
      }
    });
  }

  delete(id: number): void {
    if (!confirm('Supprimer cette réservation ?')) return;
    this.service.delete(id).subscribe({
      next: () => {
        this.reservations = this.reservations.filter(r => r.id !== id);
        this.loadStats();
      }
    });
  }

  statusClass(status?: string): string {
    if (status === 'CONFIRMER') return 'badge bg-success';
    if (status === 'REFUSER') return 'badge bg-danger';
    return 'badge bg-warning text-dark';
  }

  maxTotal(): number {
    return this.stats.length ? Math.max(...this.stats.map(s => s.total)) : 1;
  }

  barWidth(total: number): string {
    return `${Math.round((total / this.maxTotal()) * 100)}%`;
  }
}
