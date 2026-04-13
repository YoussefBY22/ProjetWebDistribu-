import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, catchError, map } from 'rxjs';
import { ReclamationRequest, ReclamationResponse, ReclamationStatus } from '../model/reclamation.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class ReclamationService {
  private apiUrl = `${environment.apiUrl}/api/reclamations`;

  constructor(private http: HttpClient) {}

  /**
   * Create a new reclamation
   */
  create(reclamationRequest: ReclamationRequest): Observable<ReclamationResponse> {
    return this.http.post<ReclamationResponse>(this.apiUrl, reclamationRequest);
  }

  /**
   * Get all reclamations
   */
  getAll(): Observable<ReclamationResponse[]> {
    return this.http.get<ReclamationResponse[]>(this.apiUrl);
  }

  /**
   * Get reclamations for a specific client from the global list.
   * The reclamation API does not expose a dedicated client filter yet.
   */
  getByClientId(clientId: number): Observable<ReclamationResponse[]> {
    return this.getAll().pipe(
      map((reclamations) => reclamations.filter((reclamation) => reclamation.clientId === clientId))
    );
  }

  /**
   * Get reclamation by ID
   */
  getById(id: number): Observable<ReclamationResponse> {
    return this.http.get<ReclamationResponse>(`${this.apiUrl}/${id}`);
  }

  /**
   * Update existing reclamation
   */
  update(id: number, reclamationRequest: ReclamationRequest): Observable<ReclamationResponse> {
    return this.http.put<ReclamationResponse>(`${this.apiUrl}/${id}`, reclamationRequest);
  }

  /**
   * Delete reclamation
   */
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  /**
   * Assign an agent to a reclamation
   */
  assignAgent(id: number, agent: string): Observable<ReclamationResponse> {
    const params = new HttpParams().set('agent', agent);
    return this.http.patch<ReclamationResponse>(`${this.apiUrl}/${id}/assign`, {}, { params });
  }

  /**
   * Change the status of a reclamation
   */
  changeStatus(id: number, status: ReclamationStatus): Observable<ReclamationResponse> {
    const params = new HttpParams().set('status', status);
    return this.http.patch<ReclamationResponse>(`${this.apiUrl}/${id}/status`, {}, { params });
  }

  /**
   * Escalate a reclamation
   */
  escalate(id: number): Observable<ReclamationResponse> {
    return this.http.patch<ReclamationResponse>(`${this.apiUrl}/${id}/escalate`, {});
  }

  /**
   * Get all reclamations for a specific salle
   */
  getBySalleId(salleId: number): Observable<ReclamationResponse[]> {
    return this.http
      .get<ReclamationResponse[]>(`${this.apiUrl}/salle/${salleId}`)
      .pipe(
        catchError(() =>
          this.http.get<ReclamationResponse[]>(`${environment.apiUrl}/api/salle/${salleId}/reclamations/feign`)
        )
      );
  }

  /**
   * Create a reclamation for a specific salle
   */
  createForSalle(salleId: number, reclamationRequest: ReclamationRequest): Observable<ReclamationResponse> {
    return this.http
      .post<ReclamationResponse>(`${this.apiUrl}/salle/${salleId}`, reclamationRequest)
      .pipe(
        catchError(() =>
          this.http.post<ReclamationResponse>(
            `${environment.apiUrl}/api/salle/${salleId}/reclamations/feign`,
            reclamationRequest
          )
        )
      );
  }
}
