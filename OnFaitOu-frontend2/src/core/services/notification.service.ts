import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

export type NotificationType = 'success' | 'error' | 'info';

export interface NotificationItem {
  id: number;
  type: NotificationType;
  title: string;
  message: string;
}

@Injectable({
  providedIn: 'root'
})
export class NotificationService {
  private readonly notificationsSubject = new BehaviorSubject<NotificationItem[]>([]);
  readonly notifications$ = this.notificationsSubject.asObservable();
  private counter = 0;

  success(title: string, message: string): void {
    this.push('success', title, message);
  }

  error(title: string, message: string): void {
    this.push('error', title, message);
  }

  info(title: string, message: string): void {
    this.push('info', title, message);
  }

  remove(id: number): void {
    const next = this.notificationsSubject.value.filter((notification) => notification.id !== id);
    this.notificationsSubject.next(next);
  }

  private push(type: NotificationType, title: string, message: string): void {
    const notification: NotificationItem = {
      id: ++this.counter,
      type,
      title,
      message
    };

    this.notificationsSubject.next([...this.notificationsSubject.value, notification]);

    setTimeout(() => this.remove(notification.id), 4000);
  }
}
