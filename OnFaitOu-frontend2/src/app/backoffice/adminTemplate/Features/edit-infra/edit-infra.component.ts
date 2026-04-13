import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Image, Infrastructure } from '../../../../../core/model/infrastructure.model';
import { InfrastructureService } from '../../../../../core/services/infrastucture.service';
import { ActivatedRoute, Router } from '@angular/router';
import { catchError, finalize, tap, throwError, timeout } from 'rxjs';
import { environment } from '../../../../../environments/environment';

@Component({
  selector: 'app-edit-infra',
  standalone: false,
  templateUrl: './edit-infra.component.html',
  styleUrl: './edit-infra.component.scss'
})
export class EditInfraComponent implements OnInit {
 
  infraForm!: FormGroup;
  id!: number;
  currentInfra!: Infrastructure;

  isLoading = true;
  isSubmitting = false;

  // --- Images ---
  existingImages: Image[] = [];
  newFiles: File[] = [];
  newImagePreviews: string[] = [];

  // gateway base URL
  baseUrl = environment.apiUrl;
  readonly fallbackImage = '/assets/img/gallery/gallery-01.jpg';

  // ✅ Patterns
  private readonly ONLY_LETTERS_PATTERN = "^[A-Za-zÀ-ÿ' -]+$";
  private readonly POSTAL_4_DIGITS_PATTERN = "^[0-9]{4}$";

  constructor(
    private fb: FormBuilder,
    private infrastructureService: InfrastructureService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      this.id = Number(params.get('id'));

      if (!this.id) {
        this.isLoading = false;
        alert("ID invalide dans l'URL");
        return;
      }

      // ✅ Form avec mêmes conditions que Create
      this.infraForm = this.fb.group({
        name: ['', [
          Validators.required,
          Validators.minLength(3),
          Validators.maxLength(50),
          Validators.pattern(this.ONLY_LETTERS_PATTERN)
        ]],
        description: ['', [
          Validators.required,
          Validators.minLength(5),
          Validators.maxLength(200)
        ]],
        city: ['', [
          Validators.required,
          Validators.minLength(2),
          Validators.maxLength(50),
          Validators.pattern(this.ONLY_LETTERS_PATTERN)
        ]],
        address: ['', [Validators.required]],
        postalCode: ['', [
          Validators.required,
          Validators.pattern(this.POSTAL_4_DIGITS_PATTERN)
        ]]
      });

      this.loadInfrastructure();
    });
  }

  // getters
  get name() { return this.infraForm.get('name'); }
  get description() { return this.infraForm.get('description'); }
  get city() { return this.infraForm.get('city'); }
  get postalCode() { return this.infraForm.get('postalCode'); }
  get address() { return this.infraForm.get('address'); }

  loadInfrastructure(): void {
    this.isLoading = true;

    this.infrastructureService.getById(this.id).pipe(
      timeout(10000),
      tap(() => console.log('getById response received')),
      finalize(() => this.isLoading = false),
      catchError(err => {
        console.error('getById error:', err);
        alert("API ne répond pas / erreur réseau (voir Network).");
        return throwError(() => err);
      })
    ).subscribe({
      next: (data) => {
        this.currentInfra = data;

        this.infraForm.patchValue({
          name: data.name,
          description: data.description,
          city: data.city,
          address: data.address,
          postalCode: data.postalCode
        });

        this.existingImages = data.images ?? [];
      }
    });
  }

  // URL image existante
  getExistingImageUrl(url: string): string {
    if (!url) return this.fallbackImage;

    const normalized = url.trim().replace(/\\/g, '/');

    if (normalized.startsWith('http://') || normalized.startsWith('https://')) return normalized;

    const path = normalized.startsWith('/') ? normalized : `/${normalized}`;
    return `${this.baseUrl}${path}`;
  }

  deleteExistingImage(index: number): void {
    if (confirm("Supprimer cette image ? (Validé après sauvegarde)")) {
      this.existingImages.splice(index, 1);
    }
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (!input.files || input.files.length === 0) return;

    this.clearNewImages();

    const files = Array.from(input.files);
    files.forEach((file) => {
      this.newFiles.push(file);
      this.newImagePreviews.push(URL.createObjectURL(file));
    });

    input.value = '';
  }

  removeNewImage(index: number): void {
    const previewUrl = this.newImagePreviews[index];
    if (previewUrl) {
      URL.revokeObjectURL(previewUrl);
    }

    this.newFiles.splice(index, 1);
    this.newImagePreviews.splice(index, 1);
  }

  private clearNewImages(): void {
    this.newImagePreviews.forEach((previewUrl) => URL.revokeObjectURL(previewUrl));
    this.newFiles = [];
    this.newImagePreviews = [];
  }

  onSubmit(): void {
    if (this.infraForm.invalid) {
      this.infraForm.markAllAsTouched();
      return;
    }

    this.isSubmitting = true;

    const updatedInfra: Infrastructure = {
      ...this.currentInfra,
      ...this.infraForm.value,
      images: this.existingImages
    };

    this.infrastructureService.update(this.id, updatedInfra, this.newFiles).subscribe({
      next: () => {
        this.isSubmitting = false;
        this.router.navigate(['/admin/infrastructures']);
      },
      error: (err) => {
        console.error('Update error', err);
        this.isSubmitting = false;
        alert("Erreur lors de la mise à jour.");
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/admin/infrastructures']);
  }
}
