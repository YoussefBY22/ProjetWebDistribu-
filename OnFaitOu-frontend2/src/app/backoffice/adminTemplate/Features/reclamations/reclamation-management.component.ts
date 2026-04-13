import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import {
  ReclamationPriority,
  ReclamationResponse,
  ReclamationStatus
} from '../../../../../core/model/reclamation.model';
import { ReclamationService } from '../../../../../core/services/reclamation.service';

@Component({
  selector: 'app-reclamation-management',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reclamation-management.component.html',
  styleUrl: './reclamation-management.component.scss'
})
export class ReclamationManagementComponent implements OnInit {
  reclamations: ReclamationResponse[] = [];
  filteredReclamations: ReclamationResponse[] = [];
  selectedReclamation: ReclamationResponse | null = null;
  searchTerm = '';
  statusFilter: ReclamationStatus | 'ALL' = 'ALL';
  priorityFilter: ReclamationPriority | 'ALL' = 'ALL';
  loading = false;
  errorMessage = '';
  successMessage = '';
  updatingStatusId: number | null = null;
  assigningAgentId: number | null = null;
  deletingId: number | null = null;

  readonly statusOptions: Array<ReclamationStatus | 'ALL'> = [
    'ALL',
    ...Object.values(ReclamationStatus)
  ];

  readonly priorityOptions: Array<ReclamationPriority | 'ALL'> = [
    'ALL',
    ...Object.values(ReclamationPriority)
  ];

  readonly statusDrafts: Record<number, ReclamationStatus> = {};
  readonly agentDrafts: Record<number, string> = {};

  constructor(private readonly reclamationService: ReclamationService) {}

  ngOnInit(): void {
    this.loadReclamations();
  }

  loadReclamations(): void {
    this.loading = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.reclamationService.getAll().subscribe({
      next: (data) => {
        this.reclamations = (data || []).sort(
          (left, right) => new Date(right.createdAt).getTime() - new Date(left.createdAt).getTime()
        );
        this.initializeDrafts();
        this.applyFilters();
        this.loading = false;

        if (this.selectedReclamation) {
          const refreshed = this.reclamations.find((item) => item.id === this.selectedReclamation?.id);
          this.selectedReclamation = refreshed || this.filteredReclamations[0] || null;
        } else {
          this.selectedReclamation = this.filteredReclamations[0] || null;
        }
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = 'Unable to load reclamations.';
        this.reclamations = [];
        this.filteredReclamations = [];
        this.selectedReclamation = null;
        console.error('Error loading reclamations:', error);
      }
    });
  }

  private initializeDrafts(): void {
    this.reclamations.forEach((reclamation) => {
      this.statusDrafts[reclamation.id] = reclamation.status as ReclamationStatus;
      this.agentDrafts[reclamation.id] = reclamation.assignedAgent || '';
    });
  }

  applyFilters(): void {
    const term = this.searchTerm.trim().toLowerCase();

    this.filteredReclamations = this.reclamations.filter((reclamation) => {
      const matchesTerm =
        !term ||
        reclamation.title.toLowerCase().includes(term) ||
        reclamation.description.toLowerCase().includes(term) ||
        reclamation.status.toLowerCase().includes(term) ||
        reclamation.priority.toLowerCase().includes(term) ||
        String(reclamation.clientId).includes(term) ||
        String(reclamation.id).includes(term) ||
        (reclamation.assignedAgent || '').toLowerCase().includes(term);

      const matchesStatus = this.statusFilter === 'ALL' || reclamation.status === this.statusFilter;
      const matchesPriority = this.priorityFilter === 'ALL' || reclamation.priority === this.priorityFilter;

      return matchesTerm && matchesStatus && matchesPriority;
    });

    if (this.selectedReclamation) {
      const stillVisible = this.filteredReclamations.find((item) => item.id === this.selectedReclamation?.id);
      this.selectedReclamation = stillVisible || this.filteredReclamations[0] || null;
    }
  }

  clearFilters(): void {
    this.searchTerm = '';
    this.statusFilter = 'ALL';
    this.priorityFilter = 'ALL';
    this.applyFilters();
  }

  selectReclamation(reclamation: ReclamationResponse): void {
    this.selectedReclamation = reclamation;
    this.statusDrafts[reclamation.id] = this.statusDrafts[reclamation.id] || (reclamation.status as ReclamationStatus);
    this.agentDrafts[reclamation.id] = this.agentDrafts[reclamation.id] || reclamation.assignedAgent || '';
  }

  updateSelectedStatus(): void {
    if (!this.selectedReclamation) {
      return;
    }

    const nextStatus = this.statusDrafts[this.selectedReclamation.id];

    if (!nextStatus || nextStatus === this.selectedReclamation.status) {
      return;
    }

    this.updatingStatusId = this.selectedReclamation.id;
    this.errorMessage = '';
    this.successMessage = '';

    this.reclamationService.changeStatus(this.selectedReclamation.id, nextStatus).subscribe({
      next: (updated) => {
        this.updatingStatusId = null;
        this.successMessage = 'Reclamation status updated.';
        this.replaceReclamation(updated);
      },
      error: (error) => {
        this.updatingStatusId = null;
        this.errorMessage = 'Unable to update the reclamation status.';
        console.error('Error updating reclamation status:', error);
      }
    });
  }

  assignAgentToSelected(): void {
    if (!this.selectedReclamation) {
      return;
    }

    const agent = (this.agentDrafts[this.selectedReclamation.id] || '').trim();

    if (!agent) {
      this.errorMessage = 'Enter an agent name before assigning.';
      return;
    }

    this.assigningAgentId = this.selectedReclamation.id;
    this.errorMessage = '';
    this.successMessage = '';

    this.reclamationService.assignAgent(this.selectedReclamation.id, agent).subscribe({
      next: (updated) => {
        this.assigningAgentId = null;
        this.successMessage = 'Agent assigned successfully.';
        this.replaceReclamation(updated);
      },
      error: (error) => {
        this.assigningAgentId = null;
        this.errorMessage = 'Unable to assign the agent.';
        console.error('Error assigning agent:', error);
      }
    });
  }

  escalateSelected(): void {
    if (!this.selectedReclamation) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    this.reclamationService.escalate(this.selectedReclamation.id).subscribe({
      next: (updated) => {
        this.successMessage = 'Reclamation escalated.';
        this.replaceReclamation(updated);
      },
      error: (error) => {
        this.errorMessage = 'Unable to escalate the reclamation.';
        console.error('Error escalating reclamation:', error);
      }
    });
  }

  deleteSelected(): void {
    if (!this.selectedReclamation) {
      return;
    }

    const confirmed = window.confirm(
      `Delete reclamation #${this.selectedReclamation.id}? This action cannot be undone.`
    );

    if (!confirmed) {
      return;
    }

    this.deletingId = this.selectedReclamation.id;
    this.errorMessage = '';
    this.successMessage = '';

    this.reclamationService.delete(this.selectedReclamation.id).subscribe({
      next: () => {
        this.deletingId = null;
        this.successMessage = 'Reclamation deleted.';
        this.loadReclamations();
      },
      error: (error) => {
        this.deletingId = null;
        this.errorMessage = 'Unable to delete the reclamation.';
        console.error('Error deleting reclamation:', error);
      }
    });
  }

  refreshSelected(): void {
    if (!this.selectedReclamation) {
      return;
    }

    this.reclamationService.getById(this.selectedReclamation.id).subscribe({
      next: (updated) => {
        this.replaceReclamation(updated);
        this.successMessage = 'Reclamation refreshed.';
      },
      error: (error) => {
        this.errorMessage = 'Unable to refresh the reclamation.';
        console.error('Error refreshing reclamation:', error);
      }
    });
  }

  get totalCount(): number {
    return this.reclamations.length;
  }

  get openCount(): number {
    return this.reclamations.filter((reclamation) => reclamation.status === ReclamationStatus.OPEN).length;
  }

  get progressCount(): number {
    return this.reclamations.filter((reclamation) => reclamation.status === ReclamationStatus.IN_PROGRESS).length;
  }

  get resolvedCount(): number {
    return this.reclamations.filter((reclamation) => reclamation.status === ReclamationStatus.RESOLVED).length;
  }

  get rejectedCount(): number {
    return this.reclamations.filter((reclamation) => reclamation.status === ReclamationStatus.REJECTED).length;
  }

  getPriorityClass(priority: string): string {
    switch (priority) {
      case ReclamationPriority.LOW:
        return 'priority-low';
      case ReclamationPriority.MEDIUM:
        return 'priority-medium';
      case ReclamationPriority.HIGH:
        return 'priority-high';
      case ReclamationPriority.CRITICAL:
        return 'priority-critical';
      default:
        return 'priority-default';
    }
  }

  getStatusClass(status: string): string {
    switch (status) {
      case ReclamationStatus.OPEN:
        return 'status-open';
      case ReclamationStatus.IN_PROGRESS:
        return 'status-progress';
      case ReclamationStatus.RESOLVED:
        return 'status-resolved';
      case ReclamationStatus.REJECTED:
        return 'status-rejected';
      default:
        return 'status-default';
    }
  }

  formatDate(value?: string): string {
    return value ? new Date(value).toLocaleString('en-GB') : 'Pending';
  }

  excerpt(value: string, limit = 72): string {
    if (!value) {
      return '';
    }

    return value.length > limit ? `${value.slice(0, limit)}...` : value;
  }

  trackByReclamationId(_: number, reclamation: ReclamationResponse): number {
    return reclamation.id;
  }

  private replaceReclamation(updated: ReclamationResponse): void {
    this.reclamations = this.reclamations.map((item) => (item.id === updated.id ? updated : item));
    this.statusDrafts[updated.id] = updated.status as ReclamationStatus;
    this.agentDrafts[updated.id] = updated.assignedAgent || '';
    this.applyFilters();
    this.selectedReclamation = this.reclamations.find((item) => item.id === updated.id) || this.selectedReclamation;
  }
}