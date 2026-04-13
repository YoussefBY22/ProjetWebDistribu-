export interface EventReservation {
  id?: number;
  eventId: number;
  eventName?: string;
  userId: number;
  firstName: string;
  lastName: string;
  email: string;
  status?: 'EN_ATTENTE' | 'CONFIRMER' | 'REFUSER';
  joinedAt?: string;
}
