import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Salle, Category } from '../../../../../core/model/salle.model';
import { CategoryUtils } from '../../../../../core/utils/category.utils';
import { SalleService } from '../../../../../core/services/salle.service';
import { EquipementService } from '../../../../../core/services/equipement.service';
import {
  ReclamationPriority,
  ReclamationRequest,
  ReclamationResponse
} from '../../../../../core/model/reclamation.model';
import { ReclamationService } from '../../../../../core/services/reclamation.service';
import { Subject, debounceTime } from 'rxjs';

interface EquipementDTO {
  idEquipement: number;
  nom: string;
  type: string;
  description: string;
  quantite: number;
  etat: string;
  dateAjout?: string;
  imageUrl?: string;
}

@Component({
  selector: 'app-salle-list',
  standalone: false,
  templateUrl: './salle-list.component.html',
  styleUrls: ['./salle-list.component.scss']
})
export class SalleListComponent implements OnInit {
  salles: Salle[] = [];
  filteredSalles: Salle[] = [];

  searchTerm: string = '';
  selectedCategory: string = '';
  locationFilter: string = '';
  minCapacity: number | undefined;
  maxCapacity: number | undefined;

  loading: boolean = false;
  error: string = '';

  showDeleteModal: boolean = false;
  salleToDelete: Salle | null = null;

  showEquipementsModal: boolean = false;
  selectedSalleForEquipements: Salle | null = null;
  equipementsDeSalle: EquipementDTO[] = [];
  equipementsDisponibles: EquipementDTO[] = [];
  selectedEquipementId: number | null = null;
  equipementsLoading: boolean = false;
  equipementsError: string = '';
  assigningEquipement: boolean = false;
  removingEquipementId: number | null = null;

  showReclamationModal: boolean = false;
  selectedSalleForReclamations: Salle | null = null;
  reclamations: ReclamationResponse[] = [];
  newReclamation: ReclamationRequest = {
    title: '',
    description: '',
    priority: ReclamationPriority.MEDIUM,
    clientId: 1
  };

  private searchSubject = new Subject<void>();

  categories = CategoryUtils.getAllFormattedCategories();
  priorities = Object.values(ReclamationPriority);

  constructor(
    private salleService: SalleService,
    private equipementService: EquipementService,
    private reclamationService: ReclamationService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadSalles();
    this.setupRealTimeSearch();
  }

  setupRealTimeSearch(): void {
    this.searchSubject.pipe(debounceTime(300)).subscribe(() => {
      this.performSearch();
    });
  }

  navigateToCreate(): void {
    this.router.navigate(['/admin/salle/create']);
  }

  loadSalles(): void {
    this.loading = true;
    this.error = '';

    this.salleService.getAll().subscribe({
      next: (data) => {
        this.salles = data;
        this.filteredSalles = data;
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Error loading rooms';
        this.loading = false;
        console.error('Error loading salles:', err);
      }
    });
  }

  onSearchInput(): void {
    this.searchSubject.next();
  }

  onFilterChange(): void {
    this.performSearch();
  }

  onSearch(): void {
    this.performSearch();
  }

  performSearch(): void {
    const name = this.searchTerm.trim().toLowerCase();
    const category = this.selectedCategory;
    const location = this.locationFilter.trim().toLowerCase();

    this.filteredSalles = this.salles.filter((salle) => {
      const matchesName = !name || salle.name.toLowerCase().includes(name);
      const matchesCategory = !category || salle.category === category;
      const matchesLocation = !location || salle.location.toLowerCase().includes(location);
      const matchesMinCapacity = this.minCapacity === undefined || salle.capacity >= this.minCapacity;
      const matchesMaxCapacity = this.maxCapacity === undefined || salle.capacity <= this.maxCapacity;

      return (
        matchesName &&
        matchesCategory &&
        matchesLocation &&
        matchesMinCapacity &&
        matchesMaxCapacity
      );
    });
  }

  onCategoryFilter(): void {
    this.performSearch();
  }

  onCapacityFilter(): void {
    this.performSearch();
  }

  clearFilters(): void {
    this.searchTerm = '';
    this.selectedCategory = '';
    this.locationFilter = '';
    this.minCapacity = undefined;
    this.maxCapacity = undefined;
    this.performSearch();
  }

  formatCategoryName(category: Category): string {
    return CategoryUtils.formatCategoryName(category);
  }

  openDeleteModal(salle: Salle): void {
    this.salleToDelete = salle;
    this.showDeleteModal = true;
  }

  closeDeleteModal(): void {
    this.showDeleteModal = false;
    this.salleToDelete = null;
  }

  confirmDelete(): void {
    if (this.salleToDelete?.id) {
      this.salleService.delete(this.salleToDelete.id).subscribe({
        next: () => {
          this.loadSalles();
          this.closeDeleteModal();
        },
        error: (err) => {
          this.error = 'Delete error';
          console.error('Delete error:', err);
          this.closeDeleteModal();
        }
      });
    }
  }

  openEquipementsModal(salle: Salle): void {
    this.selectedSalleForEquipements = salle;
    this.showEquipementsModal = true;
    this.selectedEquipementId = null;
    this.equipementsError = '';
    this.loadEquipementsDeSalle(salle.id!);
    this.loadEquipementsDisponibles();
  }

  closeEquipementsModal(): void {
    this.showEquipementsModal = false;
    this.selectedSalleForEquipements = null;
    this.equipementsDeSalle = [];
    this.equipementsDisponibles = [];
    this.selectedEquipementId = null;
    this.equipementsError = '';
    this.assigningEquipement = false;
    this.removingEquipementId = null;
  }

  loadEquipementsDeSalle(salleId: number): void {
    this.equipementsLoading = true;
    this.equipementsError = '';

    this.salleService.getEquipementsDeSalle(salleId).subscribe({
      next: (data: EquipementDTO[]) => {
        this.equipementsDeSalle = data || [];
        this.equipementsLoading = false;
      },
      error: (err) => {
        this.equipementsError = 'Error loading room equipments';
        this.equipementsLoading = false;
        console.error('Error loading equipements de salle:', err);
      }
    });
  }

  loadEquipementsDisponibles(): void {
    this.equipementService.getDisponibles().subscribe({
      next: (data: EquipementDTO[]) => {
        this.equipementsDisponibles = data || [];
      },
      error: (err) => {
        this.equipementsError = 'Error loading available equipments';
        console.error('Error loading available equipments:', err);
      }
    });
  }

  get availableEquipementsToAssign(): EquipementDTO[] {
    const assignedIds = new Set(this.equipementsDeSalle.map(e => e.idEquipement));
    return this.equipementsDisponibles.filter(e => !assignedIds.has(e.idEquipement));
  }

  affecterEquipement(): void {
    if (!this.selectedSalleForEquipements?.id || !this.selectedEquipementId) {
      return;
    }

    this.assigningEquipement = true;
    this.equipementsError = '';

    this.salleService.affecterEquipement(this.selectedSalleForEquipements.id, this.selectedEquipementId).subscribe({
      next: () => {
        this.selectedEquipementId = null;
        this.assigningEquipement = false;
        this.loadEquipementsDeSalle(this.selectedSalleForEquipements!.id!);
        this.loadEquipementsDisponibles();
        this.loadSalles();
      },
      error: (err) => {
        this.assigningEquipement = false;
        this.equipementsError = 'Unable to assign equipment';
        console.error('Assign equipment error:', err);
      }
    });
  }

  retirerEquipement(idEquipement: number): void {
    if (!this.selectedSalleForEquipements?.id) {
      return;
    }

    this.removingEquipementId = idEquipement;
    this.equipementsError = '';

    this.salleService.retirerEquipement(this.selectedSalleForEquipements.id, idEquipement).subscribe({
      next: () => {
        this.removingEquipementId = null;
        this.loadEquipementsDeSalle(this.selectedSalleForEquipements!.id!);
        this.loadEquipementsDisponibles();
        this.loadSalles();
      },
      error: (err) => {
        this.removingEquipementId = null;
        this.equipementsError = 'Unable to remove equipment';
        console.error('Remove equipment error:', err);
      }
    });
  }

  getEtatBadgeClass(etat: string | undefined): string {
    const value = (etat || '').toUpperCase();

    switch (value) {
      case 'DISPONIBLE':
        return 'badge badge-success';
      case 'MAINTENANCE':
        return 'badge badge-warning';
      case 'PANNE':
        return 'badge badge-danger';
      default:
        return 'badge badge-secondary';
    }
  }

  openReclamationModal(salle: Salle): void {
    this.selectedSalleForReclamations = salle;
    this.showReclamationModal = true;
    this.error = '';
    this.loadReclamations(salle.id!);
  }

  closeReclamationModal(): void {
    this.showReclamationModal = false;
    this.selectedSalleForReclamations = null;
    this.reclamations = [];
    this.resetReclamationForm();
  }

  resetReclamationForm(): void {
    this.newReclamation = {
      title: '',
      description: '',
      priority: ReclamationPriority.MEDIUM,
      clientId: 1
    };
  }

  loadReclamations(salleId: number): void {
    this.reclamationService.getBySalleId(salleId).subscribe({
      next: (data) => {
        this.reclamations = data || [];
      },
      error: (err) => {
        console.error('Error loading reclamations:', err);
        this.error = 'Error loading reclamations';
        this.reclamations = [];
      }
    });
  }

  createReclamation(): void {
    if (
      !this.selectedSalleForReclamations ||
      !this.newReclamation.title.trim() ||
      !this.newReclamation.description.trim()
    ) {
      this.error = 'Please fill in all required fields';
      return;
    }

    this.reclamationService
      .createForSalle(this.selectedSalleForReclamations.id!, {
        title: this.newReclamation.title.trim(),
        description: this.newReclamation.description.trim(),
        clientId: this.newReclamation.clientId,
        priority: this.newReclamation.priority
      })
      .subscribe({
        next: () => {
          this.loadReclamations(this.selectedSalleForReclamations!.id!);
          this.resetReclamationForm();
          this.error = '';
        },
        error: (err) => {
          console.error('Error creating reclamation:', err);
          this.error = 'Error creating reclamation';
        }
      });
  }
}