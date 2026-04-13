import { Component, OnInit } from '@angular/core';
import { AbstractControl, FormBuilder, FormGroup, ValidationErrors, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { EventService } from '../../../../../core/services/event.service';

@Component({
  selector: 'app-create-event',
  standalone: false,
  templateUrl: './create-event.component.html',
  styleUrl: './create-event.component.scss'
})
export class CreateEventComponent implements OnInit {
  eventForm: FormGroup;
  isLoading = false;
  imagePreview: string | null = null;

  constructor(
    private fb: FormBuilder,
    private eventService: EventService,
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

  ngOnInit(): void {}

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (file) {
      const reader = new FileReader();
      reader.onload = () => {
        this.imagePreview = String(reader.result);
        this.eventForm.patchValue({
          image: reader.result as string
        });
      };
      reader.readAsDataURL(file);
      input.value = '';
    }
  }

  removeImage(): void {
    this.imagePreview = null;
    this.eventForm.patchValue({ image: '' });
    this.eventForm.get('image')?.markAsTouched();
  }

  onSubmit(): void {
    if (this.eventForm.valid) {
      this.isLoading = true;

      const formValue = this.eventForm.value;

      const payload = {
        name: String(formValue.name ?? '').trim(),
        description: String(formValue.description ?? '').trim(),
        image: this.normalizeImageValue(formValue.image),
        maxParticipants: Number(formValue.maxParticipants),
        startDate: this.normalizeDateValue(formValue.startDate),
        endDate: this.normalizeDateValue(formValue.endDate),
        location: String(formValue.location ?? '').trim()
      };

      this.eventService.create(payload).subscribe({
        next: () => {
          this.router.navigate(['/admin/evenements']);
        },
        error: (err) => {
          console.error('CREATE_EVENT_ERROR_FULL', err);
          this.isLoading = false;
        }
      });
    }
  }

  private normalizeDateValue(value: any): string {
    if (!value) return '';

    if (value instanceof Date) {
      const y = value.getFullYear();
      const m = String(value.getMonth() + 1).padStart(2, '0');
      const d = String(value.getDate()).padStart(2, '0');
      const h = String(value.getHours()).padStart(2, '0');
      const min = String(value.getMinutes()).padStart(2, '0');
      const s = String(value.getSeconds()).padStart(2, '0');
      return `${y}-${m}-${d}T${h}:${min}:${s}`;
    }

    const str = String(value).trim();

    if (!str) return '';

    if (str.startsWith('Thu ') || str.startsWith('Fri ') || str.startsWith('Sat ') || str.startsWith('Sun ') || str.startsWith('Mon ') || str.startsWith('Tue ') || str.startsWith('Wed ')) {
      const parsed = new Date(str);
      if (!isNaN(parsed.getTime())) {
        const y = parsed.getFullYear();
        const m = String(parsed.getMonth() + 1).padStart(2, '0');
        const d = String(parsed.getDate()).padStart(2, '0');
        const h = String(parsed.getHours()).padStart(2, '0');
        const min = String(parsed.getMinutes()).padStart(2, '0');
        const s = String(parsed.getSeconds()).padStart(2, '0');
        return `${y}-${m}-${d}T${h}:${min}:${s}`;
      }
    }

    if (str.length === 16) {
      return `${str}:00`;
    }

    return str;
  }

  private normalizeImageValue(value: any): string {
    if (!value) return '';

    if (typeof value !== 'string') return '';

    const str = this.eventService.normalizeImageInput(value);

    if (!str) return '';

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
