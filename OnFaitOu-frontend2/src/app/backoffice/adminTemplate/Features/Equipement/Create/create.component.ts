import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { Equipement } from '../../../../../../core/model/equipement.model';
import { EquipementService } from '../../../../../../core/services/equipement.service';

@Component({
  selector: 'app-create-equipement',
  standalone: false,
  templateUrl: './create.component.html',
  styleUrl: './create.component.scss'
})
export class CreateEquipementComponent implements OnInit {

  equipementForm: FormGroup;
  isSubmitting = false;

  selectedFile: File | null = null;
  imagePreview: string | null = null;

  private readonly ONLY_LETTERS_PATTERN = "^[A-Za-zÀ-ÿ' -]+$";

  constructor(
    private fb: FormBuilder,
    private equipementService: EquipementService,
    private router: Router
  ) {
    this.equipementForm = this.fb.group({
      nom: ['', [
        Validators.required,
        Validators.minLength(3),
        Validators.maxLength(50)
      ]],
      type: ['', [
        Validators.required,
        Validators.minLength(3),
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

  ngOnInit(): void {}

  // getters
  get nom() { return this.equipementForm.get('nom'); }
  get type() { return this.equipementForm.get('type'); }
  get description() { return this.equipementForm.get('description'); }
  get quantite() { return this.equipementForm.get('quantite'); }
  get etat() { return this.equipementForm.get('etat'); }
  get dateAjout() { return this.equipementForm.get('dateAjout'); }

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
    this.imagePreview = null;
  }

  onSubmit(): void {
    if (this.equipementForm.invalid) {
      this.equipementForm.markAllAsTouched();
      return;
    }

    this.isSubmitting = true;

    const payload: Equipement = this.equipementForm.value;

    this.equipementService.create(payload, this.selectedFile).subscribe({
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