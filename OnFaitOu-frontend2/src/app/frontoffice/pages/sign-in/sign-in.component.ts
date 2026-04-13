import { Component } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../../core/services/auth.service';

@Component({
  selector: 'app-sign-in',
  standalone: false,
  templateUrl: './sign-in.component.html',
  styleUrl: './sign-in.component.scss'
})
export class SignInComponent {
  errorMessage = '';
  forgotMessage = '';
  showForgotPassword = false;
  forgotEmail = '';

  readonly signInForm;

  constructor(
    private readonly fb: FormBuilder,
    private readonly authService: AuthService,
    private readonly router: Router
  ) {
    this.signInForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]]
    });
  }

  submit(): void {
    this.forgotMessage = '';

    if (this.signInForm.invalid) {
      this.signInForm.markAllAsTouched();
      return;
    }

    const { email, password } = this.signInForm.getRawValue();
    const response = this.authService.signIn(email ?? '', password ?? '');

    if (!response.success) {
      this.errorMessage = response.message;
      return;
    }

    this.errorMessage = '';
    this.router.navigate(['/home']);
  }

  toggleForgotPassword(): void {
    this.showForgotPassword = !this.showForgotPassword;
    this.forgotMessage = '';
  }

  sendResetLink(): void {
    this.errorMessage = '';

    if (!this.isValidEmail(this.forgotEmail)) {
      this.errorMessage = 'Please enter a valid email address for password recovery.';
      return;
    }

    this.forgotMessage = 'Reset link sent (frontend demo). Please check your inbox.';
    this.forgotEmail = '';
  }

  private isValidEmail(email: string): boolean {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test((email || '').trim());
  }
}

