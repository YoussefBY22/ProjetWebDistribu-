export interface Reservation {
  id: number;
  userId: number;
  hallId: number;
  eventType: string;
  eventDate: string;
  guests: number;
  status: 'pending' | 'confirmed' | 'cancelled';
  totalAmount: number;
  createdAt: string;
}
