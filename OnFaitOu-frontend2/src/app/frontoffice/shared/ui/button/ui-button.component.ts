import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-ui-button',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './ui-button.component.html',
  styleUrl: './ui-button.component.scss'
})
export class UiButtonComponent {
  @Input() label = 'Action';
  @Input() type: 'button' | 'submit' = 'button';
  @Input() variant: 'primary' | 'secondary' | 'danger' | 'ghost' = 'primary';
  @Input() block = false;
  @Input() disabled = false;
  @Input() loading = false;
  @Output() pressed = new EventEmitter<void>();

  onClick(): void {
    if (this.disabled || this.loading) {
      return;
    }

    this.pressed.emit();
  }
}
