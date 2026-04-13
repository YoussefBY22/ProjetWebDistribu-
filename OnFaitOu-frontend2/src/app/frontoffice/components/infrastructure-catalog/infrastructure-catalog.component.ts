import { Component, OnInit } from '@angular/core';
import { Infrastructure } from '../../../../core/model/infrastructure.model';
import { Salle } from '../../../../core/model/salle.model';
import { InfrastructureService } from '../../../../core/services/infrastucture.service';
import { SalleService } from '../../../../core/services/salle.service';
import { EquipementService } from '../../../../core/services/equipement.service';
import { environment } from '../../../../environments/environment';
import { CategoryUtils } from '../../../../core/utils/category.utils';

@Component({
  selector: 'app-infrastructure-catalog',
  standalone: false,
  templateUrl: './infrastructure-catalog.component.html',
  styleUrl: './infrastructure-catalog.component.scss'
})
export class InfrastructureCatalogComponent implements OnInit {
  infrastructures: Infrastructure[] = [];
  selectedInfrastructure: Infrastructure | null = null;
  assignedRooms: Salle[] = [];
  roomEquipements: { [salleId: number]: any[] } = {};

  infraLoading = false;
  roomLoading = false;
  roomError = '';
  showRoomsModal = false;

  readonly fallbackImage = '/assets/img/gallery/gallery-01.jpg';
  private readonly baseUrl = environment.apiUrl;

  constructor(
    private readonly infrastructureService: InfrastructureService,
    private readonly salleService: SalleService,
    private readonly equipementService: EquipementService
  ) {}

  ngOnInit(): void {
    this.loadInfrastructures();
  }

  loadInfrastructures(): void {
    this.infraLoading = true;

    this.infrastructureService.getAll().subscribe({
      next: (data) => {
        this.infrastructures = data ?? [];
        this.infraLoading = false;
      },
      error: (err) => {
        console.error('Error loading infrastructures in frontoffice:', err);
        this.infrastructures = [];
        this.infraLoading = false;
      }
    });
  }

  viewAssignedRooms(infra: Infrastructure): void {
    this.showRoomsModal = true;
    this.selectInfrastructure(infra);
  }

  closeRoomsModal(): void {
    this.showRoomsModal = false;
  }

  selectInfrastructure(infra: Infrastructure): void {
    this.selectedInfrastructure = infra;
    this.roomError = '';
    this.assignedRooms = [];
    this.roomEquipements = {};
    this.roomLoading = true;

    this.infrastructureService.getInfrastructureSalles(infra.id).subscribe({
      next: (response) => {
        this.assignedRooms = response?.salles ?? [];
        this.loadEquipmentsForRooms(this.assignedRooms);
        this.roomLoading = false;
      },
      error: () => {
        this.salleService.getByInfrastructure(infra.id).subscribe({
          next: (rooms) => {
            this.assignedRooms = rooms ?? [];
            this.loadEquipmentsForRooms(this.assignedRooms);
            this.roomLoading = false;
          },
          error: () => {
            this.salleService.getAll().subscribe({
              next: (allSalles: any[]) => {
                const derived = (allSalles ?? []).filter((salle: any) => {
                  const directInfraId = salle?.infrastructureId;
                  const nestedInfraId = salle?.infrastructure?.id;
                  return directInfraId === infra.id || nestedInfraId === infra.id;
                });

                this.assignedRooms = derived;
                this.loadEquipmentsForRooms(this.assignedRooms);
                this.roomLoading = false;

                if (derived.length === 0) {
                  this.roomError = 'Unable to load assigned rooms for this infrastructure.';
                }
              },
              error: (err) => {
                console.error('Error loading assigned rooms:', err);
                this.roomError = 'Unable to load assigned rooms for this infrastructure.';
                this.assignedRooms = [];
                this.roomLoading = false;
              }
            });
          }
        });
      }
    });
  }

  getInfraImageUrl(infra: Infrastructure): string {
    const first = infra.images?.[0]?.url;
    if (!first) {
      return this.fallbackImage;
    }

    const normalized = first.trim().replace(/\\/g, '/');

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

  formatRoomCategory(category: any): string {
    if (!category) {
      return 'Room';
    }
    return CategoryUtils.formatCategoryName(category);
  }

  trackByInfrastructureId(_: number, infra: Infrastructure): number {
    return infra.id;
  }

  trackBySalleId(_: number, salle: Salle): number {
    return salle.id ?? 0;
  }

  private loadEquipmentsForRooms(rooms: Salle[]): void {
    rooms.forEach((room) => {
      if (room.id && room.equipementIds && room.equipementIds.length > 0) {
        this.salleService.getEquipementsDeSalle(room.id).subscribe({
          next: (equipements) => {
            this.roomEquipements[room.id!] = equipements ?? [];
          },
          error: () => {
            this.roomEquipements[room.id!] = [];
          }
        });
      } else {
        this.roomEquipements[room.id!] = [];
      }
    });
  }
}
