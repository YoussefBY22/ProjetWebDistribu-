import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { EventReservation } from '../model/event-reservation.model';

@Injectable({ providedIn: 'root' })
export class EventReservationService {
  private readonly base = `${environment.apiUrl}/api/reservations`;

  constructor(private http: HttpClient) {}

  create(payload: Omit<EventReservation, 'id' | 'status' | 'joinedAt'>): Observable<EventReservation> {
    return this.http.post<EventReservation>(this.base, payload);
  }
  getAll(): Observable<EventReservation[]> {
    return this.http.get<EventReservation[]>(this.base);
  }

  getByUser(userId: number): Observable<EventReservation[]> {
    return this.http.get<EventReservation[]>(`${this.base}/user/${userId}`);
  }

  searchByDate(date: string): Observable<EventReservation[]> {
    return this.http.get<EventReservation[]>(`${this.base}/search`, { params: { date } });
  }

  getStatsByEvent(): Observable<{ eventId: number; eventName: string; total: number }[]> {
    return this.http.get<{ eventId: number; eventName: string; total: number }[]>(`${this.base}/stats/by-event`);
  }

  updateStatus(id: number, status: string): Observable<EventReservation> {
    return this.http.patch<EventReservation>(`${this.base}/${id}/status`, { status });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
}
