import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';

import { Observable } from 'rxjs';
import { Infrastructure } from '../model/infrastructure.model';
import { Salle } from '../model/salle.model';
import { environment } from '../../environments/environment';



@Injectable({
  providedIn: 'root'
})
export class InfrastructureService {
  // Attention : Dans votre code Angular c'était 8085, mais dans les commentaires Java c'est 8080.
  // Vérifiez bien le port de votre backend (application.properties).
private apiUrl = `${environment.apiUrl}/api/infrastructures`;

  constructor(private http: HttpClient) {}
getAll(): Observable<Infrastructure[]> {
    return this.http.get<Infrastructure[]>(this.apiUrl);
  }

  // Get salles assigned to one infrastructure
  getInfrastructureSalles(id: number): Observable<{ infrastructure: Infrastructure; salles: Salle[] }> {
    return this.http.get<{ infrastructure: Infrastructure; salles: Salle[] }>(`${this.apiUrl}/${id}/salles`);
  }

  // Assign an existing salle payload to one infrastructure
  assignSalleToInfrastructure(infraId: number, salle: Salle): Observable<Salle> {
    return this.http.post<Salle>(`${this.apiUrl}/${infraId}/salles`, salle);
  }

  // 2. Récupérer une infrastructure par ID
  getById(id: number): Observable<Infrastructure> {
    return this.http.get<Infrastructure>(`${this.apiUrl}/${id}`);
  }

  // 3. Création avec Images (Multipart/form-data)
  // Le backend attend : 
  // - "data" : une String JSON
  // - "files" : une liste de fichiers
  create(infrastructure: Infrastructure, files: File[]): Observable<Infrastructure> {
    const formData = new FormData();

    // Conversion de l'objet en JSON String pour le @RequestPart("data")
    formData.append('data', JSON.stringify(infrastructure));

    // Ajout des fichiers pour le @RequestPart("files")
    if (files && files.length > 0) {
      files.forEach((file) => {
        formData.append('files', file);
      });
    }

    // Note : Ne pas définir manuellement le Content-Type header à multipart/form-data.
    // Angular le fait automatiquement avec les bonnes boundaries.
    return this.http.post<Infrastructure>(this.apiUrl, formData);
  }

// LA MÉTHODE UPDATE
  update(id: number, infrastructure: Infrastructure, files: File[]): Observable<Infrastructure> {
    const formData = new FormData();

    // 1. Partie JSON : contient les infos texte ET la liste des images RESTANTES
    // Le backend va parser ça pour savoir quelles images garder
    formData.append('data', JSON.stringify(infrastructure));

    // 2. Partie Fichiers : contient les NOUVELLES images à uploader
    if (files && files.length > 0) {
      files.forEach((file) => {
        formData.append('files', file);
      });
    }

    // Note : Pas de header Content-Type manuel, Angular gère le boundary du multipart
    return this.http.put<Infrastructure>(`${this.apiUrl}/${id}`, formData);
  }

  // 5. Supprimer une infrastructure
  delete(id: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${id}`);
  }

  // ==================== RECHERCHE & FILTRES ====================

  // 6. Rechercher par nom
  searchByName(name: string): Observable<Infrastructure[]> {
    // Utilisation de HttpParams pour sécuriser l'URL (?name=valeur)
    const params = new HttpParams().set('name', name);
    return this.http.get<Infrastructure[]>(`${this.apiUrl}/search`, { params });
  }

  // 7. Filtrer par Ville
  filterByCity(city: string): Observable<Infrastructure[]> {
    const params = new HttpParams().set('city', city);
    return this.http.get<Infrastructure[]>(`${this.apiUrl}/filter/city`, { params });
  }

  // 8. Filtrer par Code Postal
  filterByPostalCode(code: string): Observable<Infrastructure[]> {
    const params = new HttpParams().set('code', code);
    return this.http.get<Infrastructure[]>(`${this.apiUrl}/filter/postalCode`, { params });
  }

 
  
}
