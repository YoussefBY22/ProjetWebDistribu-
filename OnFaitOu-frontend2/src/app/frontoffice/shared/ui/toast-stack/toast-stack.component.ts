import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { NotificationService } from '../../../../../core/services/notification.service';
import { Observable } from 'rxjs';
import { NotificationItem } from '../../../../../core/services/notification.service';

@Component({
  selector: 'app-toast-stack',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './toast-stack.component.html',
  styleUrl: './toast-stack.component.scss'
})
export class ToastStackComponent {
  readonly notifications$: Observable<NotificationItem[]>;

  constructor(private readonly notificationService: NotificationService) {
    this.notifications$ = this.notificationService.notifications$;
  }

  dismiss(id: number): void {
    this.notificationService.remove(id);
  }
}
