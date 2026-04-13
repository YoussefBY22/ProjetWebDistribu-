import { AfterViewInit, Component, OnInit, ViewChild } from '@angular/core';
import { Event as EventModel } from '../../../../../core/model/event.model';
import { EventService, InfrastructureAvailability } from '../../../../../core/services/event.service';
import { MatTableDataSource } from '@angular/material/table';
import { MatPaginator } from '@angular/material/paginator';
import { Router } from '@angular/router';

@Component({
  selector: 'app-event-list',
  standalone: false,
  templateUrl: './event-list.component.html',
  styleUrl: './event-list.component.scss'
})
export class EventListComponent implements OnInit, AfterViewInit {
  displayedColumns: string[] = ['image', 'name', 'description', 'startDate', 'endDate', 'location', 'rating', 'currentParticipants', 'actions'];
  dataSource = new MatTableDataSource<EventModel>();

  showDeleteModal = false;
  showStatsModal = false;
  showAssignmentModal = false;
  infrastructuresAvailability: InfrastructureAvailability[] = [];
  selectedEventForAssignmentId: number | null = null;
  assignmentLoading = false;
  assignmentMessage = '';
  assignmentError = '';
  selectedEventForAssignment: EventModel | null = null;
  selectedEventId!: number;
  selectedEventName = '';
  stats: any = null;

  @ViewChild(MatPaginator) paginator!: MatPaginator;

  constructor(
    private eventService: EventService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadEvents();

    this.dataSource.filterPredicate = (data: EventModel, filter: string) => {
      const term = filter.trim().toLowerCase();
      return (
        (data.name ?? '').toLowerCase().includes(term) ||
        (data.description ?? '').toLowerCase().includes(term) ||
        (data.location ?? '').toLowerCase().includes(term)
      );
    };
  }

  ngAfterViewInit(): void {
    this.dataSource.paginator = this.paginator;
  }

  get hasData(): boolean {
    return this.dataSource?.data?.length > 0;
  }

  loadEvents(): void {
    this.eventService.getAll().subscribe({
      next: (data) => {
        this.dataSource.data = data ?? [];
      },
      error: (err) => {
        console.error('API Gateway failed to load events', err);
        this.dataSource.data = [];
      }
    });
  }

  openStatsModal(): void {
    this.eventService.getStats().subscribe({
      next: (data) => {
        this.stats = data;
        this.showStatsModal = true;
      },
      error: (err) => {
        console.error('Error fetching stats', err);
      }
    });
  }

  closeStatsModal(): void {
    this.showStatsModal = false;
  }

  openAssignmentModal(): void {
    this.showAssignmentModal = true;
    this.assignmentError = '';
    this.assignmentMessage = '';
    this.selectedEventForAssignmentId = this.dataSource.data?.[0]?.id ?? null;
    if (this.selectedEventForAssignmentId) {
      this.selectedEventForAssignment = this.getEventById(this.selectedEventForAssignmentId);
      this.loadInfrastructuresAvailability(this.selectedEventForAssignmentId);
    }
  }

  closeAssignmentModal(): void {
    this.showAssignmentModal = false;
    this.assignmentLoading = false;
    this.assignmentError = '';
    this.assignmentMessage = '';
    this.infrastructuresAvailability = [];
    this.selectedEventForAssignment = null;
  }

  onEventSelectionChange(eventId: string): void {
    const parsedId = Number(eventId);
    if (!Number.isFinite(parsedId) || parsedId <= 0) {
      this.selectedEventForAssignmentId = null;
      this.infrastructuresAvailability = [];
      return;
    }
    this.selectedEventForAssignmentId = parsedId;
    this.selectedEventForAssignment = this.getEventById(parsedId);
    this.loadInfrastructuresAvailability(parsedId);
  }

  assignInfrastructure(infrastructureId: number): void {
    if (!this.selectedEventForAssignmentId) {
      return;
    }
    this.assignmentLoading = true;
    this.assignmentError = '';
    this.assignmentMessage = '';

    this.eventService.assignInfrastructure(this.selectedEventForAssignmentId, infrastructureId).subscribe({
      next: () => {
        this.assignmentMessage = 'Infrastructure affectée/modifiée avec succès.';
        this.refreshEventsAndAvailability(this.selectedEventForAssignmentId!);
        this.assignmentLoading = false;
      },
      error: (err) => {
        this.assignmentError = typeof err?.error === 'string'
          ? err.error
          : "Impossible d'affecter l'infrastructure.";
        this.assignmentLoading = false;
      }
    });
  }

  onInfrastructureAction(item: InfrastructureAvailability): void {
    if (item.assignedToCurrentEvent) {
      const confirmed = window.confirm(
        `Êtes-vous sûr de vouloir désaffecter l'infrastructure "${item.infrastructure.name}" de cet événement ?`
      );
      if (!confirmed) {
        return;
      }
      this.removeInfrastructureAssignment();
      return;
    }

    this.assignInfrastructure(item.infrastructure.id);
  }

  removeInfrastructureAssignment(): void {
    if (!this.selectedEventForAssignmentId) {
      return;
    }

    this.assignmentLoading = true;
    this.assignmentError = '';
    this.assignmentMessage = '';
    this.eventService.removeInfrastructureAssignment(this.selectedEventForAssignmentId).subscribe({
      next: () => {
        this.assignmentMessage = 'Infrastructure désaffectée avec succès.';
        this.refreshEventsAndAvailability(this.selectedEventForAssignmentId!);
        this.assignmentLoading = false;
      },
      error: (err) => {
        this.assignmentError = typeof err?.error === 'string'
          ? err.error
          : "Impossible de désaffecter l'infrastructure.";
        this.assignmentLoading = false;
      }
    });
  }

  getActionLabel(item: InfrastructureAvailability): string {
    if (item.assignedToCurrentEvent) {
      return 'Désaffecter';
    }
    if (this.selectedEventForAssignment?.infrastructureId) {
      return 'Changer';
    }
    return 'Affecter';
  }

  canAssign(item: InfrastructureAvailability): boolean {
    if (this.assignmentLoading) {
      return false;
    }
    if (item.assignedToCurrentEvent) {
      return true;
    }
    return item.available;
  }

  private refreshEventsAndAvailability(eventId: number): void {
    this.eventService.getAll().subscribe({
      next: (data) => {
        this.dataSource.data = data ?? [];
        this.selectedEventForAssignment = this.getEventById(eventId);
        this.loadInfrastructuresAvailability(this.selectedEventForAssignmentId!);
      },
      error: () => {
        this.loadInfrastructuresAvailability(eventId);
      }
    });
  }

  private loadInfrastructuresAvailability(eventId: number): void {
    this.assignmentLoading = true;
    this.assignmentError = '';
    this.eventService.getInfrastructuresAvailability(eventId).subscribe({
      next: (data) => {
        this.infrastructuresAvailability = data ?? [];
        this.assignmentLoading = false;
      },
      error: () => {
        this.assignmentError = 'Impossible de récupérer les disponibilités des infrastructures.';
        this.infrastructuresAvailability = [];
        this.assignmentLoading = false;
      }
    });
  }

  applyFilter(event: any): void {
    const filterValue = (event.target as HTMLInputElement).value;
    this.dataSource.filter = filterValue.trim().toLowerCase();
    this.dataSource.paginator?.firstPage();
  }

  editEvent(id: number): void {
    this.router.navigate(['/admin/evenements/edit', id]);
  }

  openDeleteModal(event: EventModel): void {
    this.selectedEventId = event.id!;
    this.selectedEventName = event.name ?? '';
    this.showDeleteModal = true;
  }

  cancelDelete(): void {
    this.showDeleteModal = false;
  }

  confirmDelete(): void {
    this.eventService.delete(this.selectedEventId).subscribe({
      next: () => {
        this.loadEvents();
        this.showDeleteModal = false;
      },
      error: (err) => console.error('Error deleting event', err)
    });
  }

  getImageUrl(url?: string | Date): string {
    return this.eventService.resolveImageUrl(url);
  }

  onImageError(event: ErrorEvent): void {
    const img = event.target as HTMLImageElement;
    img.src = this.eventService.resolveImageUrl('');
  }

  getInfrastructureImage(url?: string): string {
    return this.eventService.resolveImageUrl(url || '');
  }

  private getEventById(eventId: number): EventModel | null {
    return this.dataSource.data.find((event) => event.id === eventId) ?? null;
  }
}
