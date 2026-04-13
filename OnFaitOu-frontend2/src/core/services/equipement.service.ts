import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Equipement } from '../model/equipement.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class EquipementService {

 private apiUrl = `${environment.apiUrl}/api/equipements`;
  // si tu passes par gateway
  // adapte le port si besoin

  constructor(private http: HttpClient) {}

  create(equipement: Equipement, image?: File | null): Observable<Equipement> {
    const formData = new FormData();

    formData.append('nom', equipement.nom);
    formData.append('type', equipement.type);
    formData.append('description', equipement.description);
    formData.append('quantite', equipement.quantite.toString());
    formData.append('etat', equipement.etat);
    formData.append('dateAjout', this.formatDate(equipement.dateAjout));

    if (image) {
      formData.append('image', image);
    }

    return this.http.post<Equipement>(this.apiUrl, formData);
  }

  update(id: number, equipement: Equipement, image?: File | null): Observable<Equipement> {
    const formData = new FormData();

    formData.append('nom', equipement.nom);
    formData.append('type', equipement.type);
    formData.append('description', equipement.description);
    formData.append('quantite', equipement.quantite.toString());
    formData.append('etat', equipement.etat);
    formData.append('dateAjout', this.formatDate(equipement.dateAjout));

    if (image) {
      formData.append('image', image);
    }

    return this.http.put<Equipement>(`${this.apiUrl}/${id}`, formData);
  }

  getAll(): Observable<Equipement[]> {
    return this.http.get<Equipement[]>(this.apiUrl);
  }

  getById(id: number): Observable<Equipement> {
    return this.http.get<Equipement>(`${this.apiUrl}/${id}`);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  getImageUrl(imageUrl?: string): string {
    if (!imageUrl) {
      return 'assets/images/default-image.png';
    }

    if (imageUrl.startsWith('http')) {
      return imageUrl;
    }

    return `${environment.apiUrl}${imageUrl}`;
  }

  private formatDate(date: any): string {
    if (!date) return new Date().toISOString().split('T')[0];
    
    if (typeof date === 'string') {
      return date;
    }
    
    if (date instanceof Date) {
      return date.toISOString().split('T')[0];
    }
    
    return new Date(date).toISOString().split('T')[0];
  }

  getDisponibles() {
  return this.http.get<any[]>(`${this.apiUrl}/disponibles`);
}
changerEtat(id: number, etat: string) {
  return this.http.put(`${this.apiUrl}/${id}/etat?etat=${etat}`, {});
}
}