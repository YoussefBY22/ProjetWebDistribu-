import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { Infrastructure } from '../../../../../core/model/infrastructure.model';
import { InfrastructureService } from '../../../../../core/services/infrastucture.service';


@Component({
  selector: 'app-create-infra',
  standalone:false,
  templateUrl: './create-infra.component.html',
  styleUrl: './create-infra.component.scss'
})
export class CreateInfraComponent implements OnInit {

  infraForm: FormGroup;
  isSubmitting = false;

  selectedFiles: File[] = [];
  imagePreviews: string[] = [];

  // ✅ Patterns
  // Lettres + espaces + tirets + apostrophes (ex: "Sidi Bou Saïd", "L'Aouina", "Ariana-Sud")
  private readonly ONLY_LETTERS_PATTERN = "^[A-Za-zÀ-ÿ' -]+$";
  // 4 chiffres exactement
  private readonly POSTAL_4_DIGITS_PATTERN = "^[0-9]{4}$";

  constructor(
    private fb: FormBuilder,
    private infrastructureService: InfrastructureService,
    private router: Router,

  ) {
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
        Validators.pattern(this.ONLY_LETTERS_PATTERN)
      ]],
      postalCode: ['', [
        Validators.required,
        Validators.pattern(this.POSTAL_4_DIGITS_PATTERN)
      ]],
      address: ['', [Validators.required]],
      //id_user: [null, [Validators.required]]
    });
  }

  ngOnInit(): void {

  }

  // getters
  get name() { return this.infraForm.get('name'); }
  get description() { return this.infraForm.get('description'); }
  get city() { return this.infraForm.get('city'); }
  get postalCode() { return this.infraForm.get('postalCode'); }
  get address() { return this.infraForm.get('address'); }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (!input.files || input.files.length === 0) return;

    this.clearSelectedImages();

    const files = Array.from(input.files);
    files.forEach((file) => {
      this.selectedFiles.push(file);
      this.imagePreviews.push(URL.createObjectURL(file));
    });

    input.value = '';
  }

  removeImage(index: number): void {
    const previewUrl = this.imagePreviews[index];
    if (previewUrl) {
      URL.revokeObjectURL(previewUrl);
    }

    this.selectedFiles.splice(index, 1);
    this.imagePreviews.splice(index, 1);
  }

  private clearSelectedImages(): void {
    this.imagePreviews.forEach((previewUrl) => URL.revokeObjectURL(previewUrl));
    this.selectedFiles = [];
    this.imagePreviews = [];
  }

  onSubmit(): void {
    if (this.infraForm.invalid) {
      this.infraForm.markAllAsTouched();
      return;
    }

    this.isSubmitting = true;

    const payload: Infrastructure = this.infraForm.value;
    this.infrastructureService.create(payload, this.selectedFiles).subscribe({
      next: () => this.router.navigate(['/admin/infrastructures']),
      error: (err) => {
        console.error(err);
        this.isSubmitting = false;
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/admin/infrastructures']);
  }
}
