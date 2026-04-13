export interface Hall {
  id: number;
  name: string;
  city: string;
  type: 'Wedding' | 'Conference' | 'Birthday' | 'Seminar' | 'Private Event';
  capacity: number;
  pricePerDay: number;
  imageUrl: string;
  amenities: string[];
  description: string;
}
