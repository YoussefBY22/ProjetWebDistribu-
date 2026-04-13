export enum Category {
  Salle_Conference_Ciminere = 'Salle_Conference_Ciminere',
  Salle_Spectacle = 'Salle_Spectacle',
  Salle_Reunion_Formation = 'Salle_Reunion_Formation',
  Salle_Evennement_Marriage = 'Salle_Evennement_Marriage',
  Salle_Sport = 'Salle_Sport',
  Salle_Polyvalante = 'Salle_Polyvalante'
}

export interface Salle {
  id?: number;
  name: string;
  description: string;
  location: string;
  category: Category;
  surface: number;
  capacity: number;
  price: string;
  equipementIds?: number[]; // You can replace 'any' with a proper Equipement interface if you have one
}