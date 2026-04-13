import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { Subject, takeUntil } from 'rxjs';
import { AuthService } from '../../../../core/services/auth.service';
import { User } from '../../../../core/model/user.model';
import {
  ReclamationPriority,
  ReclamationRequest
} from '../../../../core/model/reclamation.model';
import { ReclamationService } from '../../../../core/services/reclamation.service';
import { UiCardComponent } from '../../shared/ui/card/ui-card.component';
import { UiButtonComponent } from '../../shared/ui/button/ui-button.component';
import { ToastStackComponent } from '../../shared/ui/toast-stack/toast-stack.component';
import { NotificationService } from '../../../../core/services/notification.service';

@Component({
  selector: 'app-my-reclamations',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    UiCardComponent,
    UiButtonComponent,
    ToastStackComponent
  ],
  templateUrl: './my-reclamations.component.html',
  styleUrl: './my-reclamations.component.scss'
})
export class MyReclamationsComponent implements OnInit, OnDestroy {
  currentUser: User | null = null;
  submitting = false;
  errorMessage = '';
  attachments: File[] = [];

  readonly maxAttachments = 3;
  readonly maxAttachmentSizeMb = 5;

  readonly priorities = Object.values(ReclamationPriority);
  readonly reclamationForm;

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly fb: FormBuilder,
    private readonly authService: AuthService,
    private readonly reclamationService: ReclamationService,
    private readonly notificationService: NotificationService,
    private readonly router: Router
  ) {
    this.reclamationForm = this.fb.group({
      title: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(120)]],
      description: ['', [Validators.required, Validators.minLength(20), Validators.maxLength(1200)]],
      priority: [ReclamationPriority.MEDIUM, Validators.required]
    });
  }

  ngOnInit(): void {
    this.authService.currentUser$.pipe(takeUntil(this.destroy$)).subscribe((user) => {
      this.currentUser = user;
      this.updateFormAvailability();
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  submit(): void {
    if (!this.currentUser) {
      this.errorMessage = 'Please sign in before submitting a reclamation.';
      this.notificationService.info('Sign in required', 'Please sign in to submit your reclamation.');
      return;
    }

    if (this.reclamationForm.invalid) {
      this.reclamationForm.markAllAsTouched();
      this.notificationService.error('Validation error', 'Please complete all required fields.');
      return;
    }

    const { title, description, priority } = this.reclamationForm.getRawValue();
    const payload: ReclamationRequest = {
      title: title?.trim() ?? '',
      description: description?.trim() ?? '',
      clientId: this.currentUser.id,
      priority: priority ?? ReclamationPriority.MEDIUM
    };

    this.submitting = true;
    this.errorMessage = '';

    this.reclamationService.create(payload).subscribe({
      next: () => {
        this.submitting = false;
        this.notificationService.success(
          'Reclamation submitted',
          'Your complaint has been sent to the admin team successfully.'
        );
        this.reclamationForm.reset({ priority: ReclamationPriority.MEDIUM });
        this.attachments = [];
      },
      error: (error) => {
        this.submitting = false;
        this.errorMessage = 'We could not submit your reclamation right now.';
        this.notificationService.error(
          'Submission failed',
          'The server rejected your request. Please try again in a moment.'
        );
        console.error('Error creating reclamation:', error);
      }
    });
  }

  goToSignIn(): void {
    this.router.navigate(['/sign-in']);
  }

  onFilesSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const files = Array.from(input.files ?? []);

    if (!files.length) {
      return;
    }

    const availableSlots = this.maxAttachments - this.attachments.length;

    if (availableSlots <= 0) {
      this.notificationService.info(
        'Attachment limit reached',
        `You can add up to ${this.maxAttachments} attachments.`
      );
      input.value = '';
      return;
    }

    const accepted = files.slice(0, availableSlots).filter((file) => {
      const sizeMb = file.size / (1024 * 1024);
      if (sizeMb > this.maxAttachmentSizeMb) {
        this.notificationService.error(
          'Attachment too large',
          `${file.name} exceeds ${this.maxAttachmentSizeMb}MB and was not added.`
        );
        return false;
      }
      return true;
    });

    this.attachments = [...this.attachments, ...accepted];

    if (this.attachments.length && accepted.length) {
      this.notificationService.info(
        'Attachments added',
        'Attachments are currently kept on the client side until the upload API is enabled.'
      );
    }

    input.value = '';
  }

  removeAttachment(index: number): void {
    this.attachments = this.attachments.filter((_, i) => i !== index);
  }

  formatFileSize(bytes: number): string {
    const mb = bytes / (1024 * 1024);
    return `${mb.toFixed(2)} MB`;
  }

  get isAuthenticated(): boolean {
    return !!this.currentUser;
  }

  get titleControl() {
    return this.reclamationForm.controls.title;
  }

  get descriptionControl() {
    return this.reclamationForm.controls.description;
  }

  get titleErrorMessage(): string {
    if (this.titleControl.hasError('required')) {
      return 'Title is required.';
    }
    if (this.titleControl.hasError('minlength')) {
      return 'Title must be at least 8 characters.';
    }
    if (this.titleControl.hasError('maxlength')) {
      return 'Title must be at most 120 characters.';
    }
    return '';
  }

  get descriptionErrorMessage(): string {
    if (this.descriptionControl.hasError('required')) {
      return 'Description is required.';
    }
    if (this.descriptionControl.hasError('minlength')) {
      return 'Description must be at least 20 characters.';
    }
    if (this.descriptionControl.hasError('maxlength')) {
      return 'Description must be at most 1200 characters.';
    }
    return '';
  }

  private updateFormAvailability(): void {
    if (this.isAuthenticated) {
      this.reclamationForm.enable({ emitEvent: false });
      return;
    }

    this.reclamationForm.disable({ emitEvent: false });
  }
}