

export interface Image {
  id: number;
  url: string; // ex: "/uploads/170999_photo.jpg"
  nomFichier: string;
}

export interface Infrastructure {
  id: number;
  name: string;
  address: string;
  postalCode: string;
  city: string;
  description: string;
  
  // CORRECTION ICI : Ce n'est plus string, c'est un tableau d'objets Image
  images?: Image[]; 


  
}