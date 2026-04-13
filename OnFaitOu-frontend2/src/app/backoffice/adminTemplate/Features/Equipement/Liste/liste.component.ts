import { AfterViewInit, Component, OnInit, ViewChild } from '@angular/core';
import { MatPaginator } from '@angular/material/paginator';
import { MatTableDataSource } from '@angular/material/table';
import { Router } from '@angular/router';
import { Equipement } from '../../../../../../core/model/equipement.model';
import { EquipementService } from '../../../../../../core/services/equipement.service';
import { environment } from '../../../../../../environments/environment';

@Component({
  selector: 'app-equipement-list',
  standalone: false,
  templateUrl: './liste.component.html',
  styleUrl: './liste.component.scss'
})
export class EquipementListComponent implements OnInit, AfterViewInit {

  displayedColumns: string[] = [
    'image',
    'nom',
    'type',
    'description',
    'quantite',
    'etat',
    'changeEtat',
    'dateAjout',
    'actions'
  ];

  dataSource = new MatTableDataSource<Equipement>();

  showDeleteModal = false;
  selectedEquipementId!: number;
  selectedEquipementName = '';

  selectedEtat: { [key: number]: string } = {};
  updatingEtatId: number | null = null;

  errorMessage = '';

  @ViewChild(MatPaginator) paginator!: MatPaginator;

  baseUrl = environment.apiUrl;

  constructor(
    private equipementService: EquipementService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadEquipements();

    this.dataSource.filterPredicate = (data: Equipement, filter: string) => {
      const term = filter.trim().toLowerCase();
      return (
        (data.nom ?? '').toLowerCase().includes(term) ||
        (data.type ?? '').toLowerCase().includes(term) ||
        (data.description ?? '').toLowerCase().includes(term) ||
        (data.etat ?? '').toLowerCase().includes(term)
      );
    };
  }

  ngAfterViewInit(): void {
    this.dataSource.paginator = this.paginator;
  }

  get hasData(): boolean {
    return this.dataSource?.data?.length > 0;
  }

  loadEquipements(): void {
    this.equipementService.getAll().subscribe({
      next: (data) => {
        this.dataSource.data = data ?? [];
        this.initializeSelectedEtat();
      },
      error: (err) => {
        this.errorMessage = 'Error loading equipements';
        console.error('Error loading equipements', err);
      }
    });
  }

  initializeSelectedEtat(): void {
    this.selectedEtat = {};
    this.dataSource.data.forEach((equipement) => {
      if (equipement.idEquipement != null) {
        this.selectedEtat[equipement.idEquipement] = equipement.etat ?? 'DISPONIBLE';
      }
    });
  }

  applyFilter(event: Event): void {
    const filterValue = (event.target as HTMLInputElement).value;
    this.dataSource.filter = filterValue.trim().toLowerCase();
    this.dataSource.paginator?.firstPage();
  }

  addEquipement(): void {
    this.router.navigate(['/admin/equipements/create']);
  }

  editEquipement(id: number): void {
    this.router.navigate(['/admin/equipements/edit', id]);
  }

  openDeleteModal(equipement: Equipement): void {
    this.selectedEquipementId = equipement.idEquipement!;
    this.selectedEquipementName = equipement.nom ?? '';
    this.showDeleteModal = true;
  }

  cancelDelete(): void {
    this.showDeleteModal = false;
  }

  confirmDelete(): void {
    this.equipementService.delete(this.selectedEquipementId).subscribe({
      next: () => {
        this.loadEquipements();
        this.showDeleteModal = false;
      },
      error: (err) => {
        this.errorMessage = 'Error deleting equipement';
        console.error('Error deleting equipement', err);
      }
    });
  }

  changerEtat(equipement: Equipement): void {
    if (!equipement.idEquipement) return;

    const nouvelEtat = this.selectedEtat[equipement.idEquipement];

    if (!nouvelEtat || nouvelEtat === equipement.etat) {
      return;
    }

    this.updatingEtatId = equipement.idEquipement;
    this.errorMessage = '';

    this.equipementService.changerEtat(equipement.idEquipement, nouvelEtat).subscribe({
      next: () => {
        this.updatingEtatId = null;
        this.loadEquipements();
      },
      error: (err) => {
        this.updatingEtatId = null;
        this.errorMessage = 'Error updating equipment status';
        console.error('Error updating status', err);
      }
    });
  }

  getImageUrl(url?: string): string {
    if (!url) return 'assets/img/default.jpg';

    if (url.startsWith('http://') || url.startsWith('https://')) {
      return url;
    }

    return `${this.baseUrl}${url}`;
  }

  getEtatClass(etat?: string): string {
    switch ((etat || '').toUpperCase()) {
      case 'DISPONIBLE':
        return 'etat-disponible';
      case 'MAINTENANCE':
        return 'etat-maintenance';
      case 'PANNE':
        return 'etat-panne';
      default:
        return '';
    }
  }
}