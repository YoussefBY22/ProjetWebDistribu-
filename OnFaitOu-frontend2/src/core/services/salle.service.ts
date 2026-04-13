import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Salle } from '../model/salle.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class SalleService {
  // Backend SalleController uses custom paths under /api/salle
  private apiUrl = `${environment.apiUrl}/api/salle`;

  constructor(private http: HttpClient) {}

  // Get all salles
  getAll(): Observable<Salle[]> {
    return this.http.get<Salle[]>(`${this.apiUrl}/getAllSalle`);
  }

  // Get salle by ID
  getById(id: number): Observable<Salle> {
    return this.http.get<Salle>(`${this.apiUrl}/getSalleById/${id}`);
  }

  // Get rooms assigned to one infrastructure
  getByInfrastructure(infraId: number): Observable<Salle[]> {
    return this.http.get<Salle[]>(`${this.apiUrl}/byInfrastructure/${infraId}`);
  }

  // Create new salle
  create(salle: Salle): Observable<Salle> {
    return this.http.post<Salle>(`${this.apiUrl}/addSalle`, salle);
  }

  // Update existing salle
  update(id: number, salle: Salle): Observable<Salle> {
    return this.http.put<Salle>(`${this.apiUrl}/updateSalle/${id}`, salle);
  }

  // Delete salle
  delete(id: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/deleteSalle/${id}`);
  }

  // Search by name (you'll need to add this endpoint to your backend)
  searchByName(name: string): Observable<Salle[]> {
    const params = new HttpParams().set('name', name);
    return this.http.get<Salle[]>(`${this.apiUrl}/search`, { params });
  }

  // Filter by category (you'll need to add this endpoint to your backend)
  filterByCategory(category: string): Observable<Salle[]> {
    const params = new HttpParams().set('category', category);
    return this.http.get<Salle[]>(`${this.apiUrl}/filter/category`, { params });
  }

  // Filter by capacity (you'll need to add this endpoint to your backend)
  filterByCapacity(minCapacity: number): Observable<Salle[]> {
    const params = new HttpParams().set('minCapacity', minCapacity.toString());
    return this.http.get<Salle[]>(`${this.apiUrl}/filter/capacity`, { params });
  }


  getEquipementsDeSalle(salleId: number) {
  return this.http.get<any[]>(`${this.apiUrl}/${salleId}/equipements`);
}

affecterEquipement(salleId: number, equipementId: number) {
  return this.http.post(`${this.apiUrl}/${salleId}/equipements/${equipementId}`, {});
}

retirerEquipement(salleId: number, equipementId: number) {
  return this.http.delete(`${this.apiUrl}/${salleId}/equipements/${equipementId}`);
}
}