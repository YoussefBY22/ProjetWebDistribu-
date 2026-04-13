import { Component, OnInit } from '@angular/core';
import { AbstractControl, FormBuilder, FormGroup, ValidationErrors, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { EventService } from '../../../../../core/services/event.service';

@Component({
  selector: 'app-edit-event',
  standalone: false,
  templateUrl: './edit-event.component.html',
  styleUrl: './edit-event.component.scss'
})
export class EditEventComponent implements OnInit {
  eventForm: FormGroup;
  isLoading = false;
  imagePreview: string | null = null;
  originalImageUrl = '';
  private uploadedImageBase64: string | null = null;
  readonly fallbackImage = '/assets/img/gallery/gallery-01.jpg';
  id!: number;

  constructor(
    private fb: FormBuilder,
    private eventService: EventService,
    private route: ActivatedRoute,
    private router: Router
  ) {
    this.eventForm = this.fb.group({
      name: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(100)]],
      description: ['', [Validators.required, Validators.minLength(10), Validators.maxLength(500)]],
      image: ['', [Validators.required]],
      maxParticipants: [0, [Validators.required, Validators.min(1)]],
      startDate: ['', [Validators.required]],
      endDate: ['', [Validators.required]],
      location: ['', [Validators.required]]
    }, { validators: this.dateRangeValidator });
  }

  ngOnInit(): void {
    this.id = Number(this.route.snapshot.paramMap.get('id'));
    if (this.id) {
      this.loadEvent();
    } else {
      this.router.navigate(['/admin/evenements']);
    }
  }

  onImageError(event: Event): void {
    const img = event.target as HTMLImageElement;
    img.src = this.fallbackImage;
  }

  loadEvent(): void {
    this.isLoading = true;
    this.eventService.getById(this.id).subscribe({
      next: (data) => {
        this.originalImageUrl = data.image || '';
        this.imagePreview = this.eventService.resolveImageUrl(data.image || '');
        this.eventForm.patchValue({
          ...data,
          startDate: data.startDate ? new Date(data.startDate) : '',
          endDate: data.endDate ? new Date(data.endDate) : ''
        });
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Error loading event via Gateway', err);
        this.isLoading = false;
        this.router.navigate(['/admin/evenements']);
      }
    });
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (file) {
      const reader = new FileReader();
      reader.onload = () => {
        const base64Image = String(reader.result);
        this.uploadedImageBase64 = base64Image;
        this.imagePreview = base64Image;
        this.eventForm.patchValue({
          image: base64Image
        });
      };
      reader.readAsDataURL(file);
      input.value = '';
    }
  }

  removeImage(): void {
    this.imagePreview = null;
    this.uploadedImageBase64 = null;
    this.eventForm.patchValue({ image: '' });
    this.eventForm.get('image')?.markAsTouched();
  }

  onSubmit(): void {
    if (this.eventForm.valid) {
      this.isLoading = true;

      const formValue = this.eventForm.value;
      const payload = {
        ...formValue,
        image: this.normalizeImageValue(formValue.image)
      };

      this.eventService.update(this.id, payload).subscribe({
        next: () => {
          this.router.navigate(['/admin/evenements']);
        },
        error: (err) => {
          console.error('Error updating event via Gateway', err);
          this.isLoading = false;
        }
      });
    }
  }

  private normalizeImageValue(value: any): string {
    // If a local file was selected in edit mode, always send it.
    if (this.uploadedImageBase64) {
      return this.uploadedImageBase64;
    }

    if (!value || typeof value !== 'string') {
      return this.originalImageUrl;
    }

    const str = this.eventService.normalizeImageInput(value);
    if (!str) {
      return this.originalImageUrl;
    }

    return str;
  }

  private dateRangeValidator(group: AbstractControl): ValidationErrors | null {
    const start = group.get('startDate')?.value;
    const end = group.get('endDate')?.value;

    if (!start || !end) {
      return null;
    }

    const startDate = new Date(start);
    const endDate = new Date(end);

    if (isNaN(startDate.getTime()) || isNaN(endDate.getTime())) {
      return null;
    }

    return startDate <= endDate ? null : { invalidDateRange: true };
  }

  onCancel(): void {
    this.router.navigate(['/admin/evenements']);
  }
}
