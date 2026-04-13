import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { EquipementService } from '../../../../../../core/services/equipement.service';
import { Equipement } from '../../../../../../core/model/equipement.model';


@Component({
  selector: 'app-update-equipement',
  standalone: false,
  templateUrl: './update.component.html',
  styleUrl: './update.component.scss'
})
export class UpdateEquipementComponent implements OnInit {

  equipementForm: FormGroup;
  isSubmitting = false;
  equipementId!: number;

  selectedFile: File | null = null;
  imagePreview: string | null = null;
  currentImageUrl: string | null = null;

  constructor(
    private fb: FormBuilder,
    private equipementService: EquipementService,
    private router: Router,
    private route: ActivatedRoute
  ) {
    this.equipementForm = this.fb.group({
      nom: ['', [
        Validators.required,
        Validators.minLength(3),
        Validators.maxLength(50)
      ]],
      type: ['', [
        Validators.required,
        Validators.minLength(2),
        Validators.maxLength(50)
      ]],
      description: ['', [
        Validators.required,
        Validators.minLength(5),
        Validators.maxLength(200)
      ]],
      quantite: [1, [
        Validators.required,
        Validators.min(1)
      ]],
      etat: ['', [Validators.required]],
      dateAjout: ['', [Validators.required]]
    });
  }

  ngOnInit(): void {
    this.equipementId = Number(this.route.snapshot.paramMap.get('id'));
    this.loadEquipement();
  }

  get nom() { return this.equipementForm.get('nom'); }
  get type() { return this.equipementForm.get('type'); }
  get description() { return this.equipementForm.get('description'); }
  get quantite() { return this.equipementForm.get('quantite'); }
  get etat() { return this.equipementForm.get('etat'); }
  get dateAjout() { return this.equipementForm.get('dateAjout'); }

  loadEquipement(): void {
    this.equipementService.getById(this.equipementId).subscribe({
      next: (equipement) => {
        this.equipementForm.patchValue({
          nom: equipement.nom,
          type: equipement.type,
          description: equipement.description,
          quantite: equipement.quantite,
          etat: equipement.etat,
          dateAjout: equipement.dateAjout
        });

        if (equipement.imageUrl) {
          this.currentImageUrl = this.equipementService.getImageUrl(equipement.imageUrl);
          this.imagePreview = this.currentImageUrl;
        }
      },
      error: (err) => {
        console.error(err);
      }
    });
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (!input.files || input.files.length === 0) return;

    const file = input.files[0];
    this.selectedFile = file;

    const reader = new FileReader();
    reader.onload = () => {
      this.imagePreview = String(reader.result);
    };
    reader.readAsDataURL(file);

    input.value = '';
  }

  removeImage(): void {
    this.selectedFile = null;
    this.imagePreview = this.currentImageUrl;
  }

  onSubmit(): void {
    if (this.equipementForm.invalid) {
      this.equipementForm.markAllAsTouched();
      return;
    }

    this.isSubmitting = true;

    const payload: Equipement = this.equipementForm.value;

    this.equipementService.update(this.equipementId, payload, this.selectedFile).subscribe({
      next: () => this.router.navigate(['/admin/equipements']),
      error: (err) => {
        console.error(err);
        this.isSubmitting = false;
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/admin/equipements']);
  }
}