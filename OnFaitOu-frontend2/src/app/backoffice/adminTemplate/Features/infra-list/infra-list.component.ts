import { AfterViewInit, Component, OnInit, ViewChild } from '@angular/core';
import { Infrastructure } from '../../../../../core/model/infrastructure.model';
import { InfrastructureService } from '../../../../../core/services/infrastucture.service';
import { MatTableDataSource } from '@angular/material/table';
import { MatPaginator } from '@angular/material/paginator';
import { Router } from '@angular/router';
import { environment } from '../../../../../environments/environment';
import { Category, Salle } from '../../../../../core/model/salle.model';
import { SalleService } from '../../../../../core/services/salle.service';
import { catchError, forkJoin, map, of } from 'rxjs';

@Component({
  selector: 'app-infra-list',
  standalone:false,
  templateUrl: './infra-list.component.html',
  styleUrl: './infra-list.component.scss'
})
export class InfraListComponent implements OnInit, AfterViewInit  {
 displayedColumns: string[] = ['name', 'city', 'address', 'images', 'actions'];
  dataSource = new MatTableDataSource<Infrastructure>();
  readonly fallbackImage = '/assets/img/gallery/gallery-01.jpg';

  showDeleteModal = false;
  selectedInfrastructureId!: number;
  selectedInfrastructureName = ''; // optionnel pour afficher dans le modal

  showAssignModal = false;
  selectedInfrastructureForAssign: Infrastructure | null = null;
  salles: Salle[] = [];
  assignedSalles: Salle[] = [];
  assignedSalleIds = new Set<number>();
  selectedSalleIds = new Set<number>();
  assignLoading = false;
  assignError = '';
  assignSuccess = '';

  @ViewChild(MatPaginator) paginator!: MatPaginator;

  // gateway base URL
  baseUrl = environment.apiUrl;

  constructor(
    private infrastructureService: InfrastructureService,
    private salleService: SalleService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadInfrastructures();

    // ✅ filtre personnalisé (optionnel) : recherche sur name/city/address
    this.dataSource.filterPredicate = (data: Infrastructure, filter: string) => {
      const term = filter.trim().toLowerCase();
      return (
        (data.name ?? '').toLowerCase().includes(term) ||
        (data.city ?? '').toLowerCase().includes(term) ||
        (data.address ?? '').toLowerCase().includes(term)
      );
    };
  }

  ngAfterViewInit(): void {
    this.dataSource.paginator = this.paginator;
  }

  get hasData(): boolean {
    return this.dataSource?.data?.length > 0;
  }

  loadInfrastructures(): void {
    this.infrastructureService.getAll().subscribe({
      next: (data) => {
        // ✅ sécuriser images pour éviter undefined partout (recommandé)
        this.dataSource.data = (data ?? []).map(infra => ({
          ...infra,
          images: infra.images ?? []
        }));
      },
      error: (err) => console.error('Error loading infrastructures', err)
    });
  }
//filtres 
  applyFilter(event: Event): void {
    const filterValue = (event.target as HTMLInputElement).value;
    this.dataSource.filter = filterValue.trim().toLowerCase();
    this.dataSource.paginator?.firstPage();
  }

  addInfrastructure(): void {
    this.router.navigate(['/admin/infrastructure/create']); 
  }

  editInfrastructure(id: number): void {
    this.router.navigate(['/admin/infrastructures/edit', id]); 
  }

  // 🔥 OPEN MODAL
  openDeleteModal(infra: Infrastructure): void {
    this.selectedInfrastructureId = infra.id;
    this.selectedInfrastructureName = infra.name ?? '';
    this.showDeleteModal = true;
  }

  // 🔥 CANCEL
  cancelDelete(): void {
    this.showDeleteModal = false;
  }

  openAssignModal(infra: Infrastructure): void {
    this.selectedInfrastructureForAssign = infra;
    this.showAssignModal = true;
    this.selectedSalleIds.clear();
    this.assignLoading = false;
    this.assignError = '';
    this.assignSuccess = '';
    this.assignedSalles = [];
    this.assignedSalleIds.clear();

    this.loadSallesForAssign(infra.id);
  }

  closeAssignModal(): void {
    this.showAssignModal = false;
    this.selectedInfrastructureForAssign = null;
    this.salles = [];
    this.assignedSalles = [];
    this.selectedSalleIds.clear();
    this.assignedSalleIds.clear();
    this.assignLoading = false;
    this.assignError = '';
    this.assignSuccess = '';
  }

  get canAssignSalles(): boolean {
    return this.selectedSalleIds.size > 0 && !this.assignLoading;
  }

  isSalleSelected(salleId?: number): boolean {
    if (!salleId) {
      return false;
    }
    return this.selectedSalleIds.has(salleId);
  }

  toggleSalleSelection(salleId?: number, checked?: boolean): void {
    if (!salleId) {
      return;
    }

    if (checked) {
      this.selectedSalleIds.add(salleId);
      return;
    }

    this.selectedSalleIds.delete(salleId);
  }

  get availableSalles(): Salle[] {
    return this.salles.filter((salle) => {
      if (!salle.id) {
        return false;
      }
      return !this.assignedSalleIds.has(salle.id);
    });
  }

  loadSallesForAssign(infraId: number): void {
    this.assignLoading = true;
    this.assignError = '';

    this.salleService.getAll().subscribe({
      next: (allSalles) => {
        this.salles = allSalles ?? [];

        this.infrastructureService.getInfrastructureSalles(infraId).subscribe({
          next: (response) => {
            const assigned = response?.salles ?? [];
            this.assignedSalles = assigned;
            this.assignedSalleIds = new Set(
              assigned
                .filter((salle) => salle.id !== undefined)
                .map((salle) => salle.id as number)
            );
            this.assignLoading = false;
          },
          error: () => {
            // Fallback: derive assigned rooms from salle list when infra endpoint fails.
            const derivedAssigned = (allSalles ?? []).filter(
              (salle: any) => salle?.infrastructureId === infraId
            );

            if (derivedAssigned.length > 0) {
              this.assignedSalles = derivedAssigned;
              this.assignedSalleIds = new Set(
                derivedAssigned
                  .filter((salle: Salle) => salle.id !== undefined)
                  .map((salle: Salle) => salle.id as number)
              );
            }

            this.assignLoading = false;
          }
        });
      },
      error: (err) => {
        this.assignLoading = false;
        this.assignError = 'Error loading rooms list';
        console.error('Error loading salles list:', err);
      }
    });
  }

  confirmAssignSalle(): void {
    if (!this.selectedInfrastructureForAssign?.id || this.selectedSalleIds.size === 0) {
      return;
    }

    const sallesToAssign = this.salles.filter(
      (salle) => salle.id !== undefined && this.selectedSalleIds.has(salle.id)
    );

    if (sallesToAssign.length === 0) {
      return;
    }

    this.assignLoading = true;
    this.assignError = '';
    this.assignSuccess = '';

    const requests = sallesToAssign.map((salle) =>
      this.infrastructureService
        .assignSalleToInfrastructure(this.selectedInfrastructureForAssign!.id, this.buildSallePayload(salle))
        .pipe(
          map(() => ({ ok: true, salle })),
          catchError(() => of({ ok: false, salle }))
        )
    );

    forkJoin(requests).subscribe({
      next: (results) => {
        this.assignLoading = false;
        const success = results.filter((r) => r.ok).map((r) => r.salle);
        const failed = results.filter((r) => !r.ok).map((r) => r.salle);

        success.forEach((salle) => {
          if (salle.id !== undefined) {
            this.assignedSalleIds.add(salle.id);
          }
        });

        const currentAssigned = new Map<number, Salle>();
        this.assignedSalles.forEach((salle) => {
          if (salle.id !== undefined) {
            currentAssigned.set(salle.id, salle);
          }
        });
        success.forEach((salle) => {
          if (salle.id !== undefined) {
            currentAssigned.set(salle.id, salle);
          }
        });
        this.assignedSalles = Array.from(currentAssigned.values());

        if (this.assignedSalles.length === 0 && success.length > 0) {
          this.assignedSalles = success;
        }

        this.selectedSalleIds.clear();

        if (success.length > 0 && failed.length === 0) {
          this.assignSuccess = `${success.length} room(s) assigned successfully`;
          this.assignError = '';
        } else if (success.length > 0) {
          this.assignSuccess = `${success.length} room(s) assigned successfully`;
          this.assignError = `${failed.length} room(s) failed to assign`;
        } else {
          this.assignSuccess = '';
          this.assignError = 'Unable to assign selected rooms';
        }

        this.loadSallesForAssign(this.selectedInfrastructureForAssign!.id);
      },
      error: (err) => {
        this.assignLoading = false;
        this.assignError = 'Unable to assign selected rooms';
        console.error('Assign salle error:', err);
      }
    });
  }

  private buildSallePayload(salle: Salle): Salle {
    return {
      id: salle.id,
      name: salle.name ?? '',
      description: salle.description ?? '',
      location: salle.location ?? '',
      category: salle.category ?? Category.Salle_Reunion_Formation,
      surface: salle.surface ?? 0,
      capacity: salle.capacity ?? 0,
      price: salle.price ?? ''
    };
  }

  // 🔥 CONFIRM DELETE
  confirmDelete(): void {
    this.infrastructureService.delete(this.selectedInfrastructureId).subscribe({
      next: () => {
        this.loadInfrastructures();
        this.showDeleteModal = false;
      },
      error: (err) => console.error('Error deleting infrastructure', err)
    });
  }
getImageUrl(url?: string): string {
  if (!url) return this.fallbackImage;

  const normalized = url.trim().replace(/\\/g, '/');

  if (normalized.startsWith('http://') || normalized.startsWith('https://')) {
    return normalized;
  }

  const path = normalized.startsWith('/') ? normalized : `/${normalized}`;
  return `${this.baseUrl}${path}`;
}

onImageError(event: Event): void {
  const img = event.target as HTMLImageElement;
  img.src = this.fallbackImage;
}

getFirstImageUrl(infra: Infrastructure): string {
  const first = infra.images?.[0]?.url;
  return this.getImageUrl(first);
}
}

