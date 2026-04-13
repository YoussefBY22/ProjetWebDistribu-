import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, catchError, throwError } from 'rxjs';
import { environment } from '../../environments/environment';
import { Event } from '../model/event.model';
import { Infrastructure } from '../model/infrastructure.model';

export interface InfrastructureAvailability {
  infrastructure: Infrastructure;
  available: boolean;
  assignedEventId?: number;
  assignedEventName?: string;
  assignedToCurrentEvent?: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class EventService {
  private baseUrl = environment.apiUrl;
  private readonly directEventMsUrl = 'http://localhost:8090/events';
  private readonly fallbackImage = '/assets/img/gallery/gallery-01.jpg';

  constructor(private http: HttpClient) {}

  getAll(): Observable<Event[]> {
    return this.http.get<Event[]>(`${this.baseUrl}/events`).pipe(
      catchError((error) => {
        if (this.shouldFallbackToDirect(error)) {
          return this.http.get<Event[]>(this.directEventMsUrl);
        }
        return throwError(() => error);
      })
    );
  }

  getById(id: number): Observable<Event> {
    return this.http.get<Event>(`${this.baseUrl}/events/${id}`).pipe(
      catchError((error) => {
        if (this.shouldFallbackToDirect(error)) {
          return this.http.get<Event>(`${this.directEventMsUrl}/${id}`);
        }
        return throwError(() => error);
      })
    );
  }

  create(payload: any): Observable<Event> {
    return this.http.post<Event>(`${this.baseUrl}/events/create`, payload).pipe(
      catchError((error) => {
        // Fallback for backends exposing POST /events instead of /events/create.
        if (error?.status === 404 || error?.status === 405) {
          return this.http.post<Event>(`${this.baseUrl}/events`, payload).pipe(
            catchError((gatewayFallbackError) => {
              if (gatewayFallbackError?.status === 404 || gatewayFallbackError?.status === 405) {
                // Last-resort fallback when gateway route is not active yet.
                return this.http.post<Event>(`${this.directEventMsUrl}/create`, payload);
              }
              return throwError(() => gatewayFallbackError);
            })
          );
        }
        return throwError(() => error);
      })
    );
  }

  update(id: number, event: any): Observable<Event> {
    const payload = {
      id: id,
      name: event.name,
      description: event.description,
      image: event.image,
      maxParticipants: Number(event.maxParticipants),
      startDate: this.formatDateForBackend(event.startDate),
      endDate: this.formatDateForBackend(event.endDate),
      location: event.location
    };
    return this.http.put<Event>(`${this.baseUrl}/events/${id}`, payload).pipe(
      catchError((error) => {
        if (this.shouldFallbackToDirect(error)) {
          return this.http.put<Event>(`${this.directEventMsUrl}/${id}`, payload);
        }
        return throwError(() => error);
      })
    );
  }

  private formatDateForBackend(date: any): string {
    if (!date) return '';
    let dateStr = '';

    if (date instanceof Date) {
      dateStr = date.toISOString().split('.')[0];
    } else {
      dateStr = date.toString();
      if (dateStr.length === 16) {
        dateStr += ':00';
      }
    }
    return dateStr;
  }

  delete(id: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/events/${id}`).pipe(
      catchError((error) => {
        if (this.shouldFallbackToDirect(error)) {
          return this.http.delete(`${this.directEventMsUrl}/${id}`);
        }
        return throwError(() => error);
      })
    );
  }

  search(text: string): Observable<Event[]> {
    return this.http.get<Event[]>(`${this.baseUrl}/events/search/by-text`, {
      params: { searchText: text }
    });
  }

  getAllInfrastructures(): Observable<Infrastructure[]> {
    return this.http.get<Infrastructure[]>(`${this.baseUrl}/events/infrastructures/all`).pipe(
      catchError((error) => {
        if (this.shouldFallbackToDirect(error)) {
          return this.http.get<Infrastructure[]>(`${this.directEventMsUrl}/infrastructures/all`);
        }
        return throwError(() => error);
      })
    );
  }

  getInfrastructuresAvailability(eventId: number): Observable<InfrastructureAvailability[]> {
    return this.http.get<InfrastructureAvailability[]>(`${this.baseUrl}/events/${eventId}/infrastructures/availability`).pipe(
      catchError((error) => {
        if (this.shouldFallbackToDirect(error)) {
          return this.http.get<InfrastructureAvailability[]>(`${this.directEventMsUrl}/${eventId}/infrastructures/availability`);
        }
        return throwError(() => error);
      })
    );
  }

  assignInfrastructure(eventId: number, infrastructureId: number): Observable<Event> {
    return this.http.post<Event>(`${this.baseUrl}/events/${eventId}/assign-infrastructure/${infrastructureId}`, {}).pipe(
      catchError((error) => {
        if (this.shouldFallbackToDirect(error)) {
          return this.http.post<Event>(`${this.directEventMsUrl}/${eventId}/assign-infrastructure/${infrastructureId}`, {});
        }
        return throwError(() => error);
      })
    );
  }

  removeInfrastructureAssignment(eventId: number): Observable<Event> {
    return this.http.delete<Event>(`${this.baseUrl}/events/${eventId}/infrastructure`).pipe(
      catchError((error) => {
        if (this.shouldFallbackToDirect(error)) {
          return this.http.delete<Event>(`${this.directEventMsUrl}/${eventId}/infrastructure`);
        }
        return throwError(() => error);
      })
    );
  }

  getInfrastructureById(infrastructureId: number): Observable<Infrastructure> {
    return this.http.get<Infrastructure>(`${this.baseUrl}/events/infrastructures/${infrastructureId}`).pipe(
      catchError((error) => {
        if (this.shouldFallbackToDirect(error)) {
          return this.http.get<Infrastructure>(`${this.directEventMsUrl}/infrastructures/${infrastructureId}`);
        }
        return throwError(() => error);
      })
    );
  }

  getStats(): Observable<any> {
    return this.http.get<any>(`${this.baseUrl}/events/stats/all`).pipe(
      catchError((error) => {
        if (this.shouldFallbackToDirect(error)) {
          return this.http.get<any>(`${this.directEventMsUrl}/stats/all`);
        }
        return throwError(() => error);
      })
    );
  }

  private shouldFallbackToDirect(error: any): boolean {
    return error?.status === 404 || error?.status === 405;
  }

  resolveImageUrl(url?: string | Date): string {
    if (!url || typeof url !== 'string') {
      return this.fallbackImage;
    }

    const normalized = url.trim().replace(/\\/g, '/');
    if (!normalized) {
      return this.fallbackImage;
    }

    // Map seeded placeholder URLs to local gallery assets for reliable rendering.
    if (normalized.includes('example.com/image1.jpg')) return '/assets/img/gallery/gallery-01.jpg';
    if (normalized.includes('example.com/image2.jpg')) return '/assets/img/gallery/gallery-02.jpg';
    if (normalized.includes('example.com/image3.jpg')) return '/assets/img/gallery/gallery-03.jpg';

    if (normalized.startsWith('http://') || normalized.startsWith('https://') || normalized.startsWith('data:image/')) {
      return normalized;
    }

    if (normalized.startsWith('/uploads/') || normalized.startsWith('/assets/')) {
      return `${this.baseUrl}${normalized}`;
    }

    // Handle protocol-less URLs like "www.site.com/img.jpg".
    if (/^(www\.)/i.test(normalized)) {
      return `https://${normalized}`;
    }

    return this.fallbackImage;
  }

  normalizeImageInput(url?: string): string {
    if (!url) {
      return '';
    }

    const normalized = url.trim();
    if (!normalized) {
      return '';
    }

    if (normalized.startsWith('http://') || normalized.startsWith('https://') || normalized.startsWith('/uploads/')) {
      return normalized;
    }

    if (/^(www\.)/i.test(normalized)) {
      return `https://${normalized}`;
    }

    return normalized;
  }
}
