export interface Event {
  id?: number;
  name: string;
  description: string;
  image: string;
  maxParticipants: number;
  startDate: string | Date;
  endDate: string | Date;
  location: string;
  rating: number;
  currentParticipants: number;
  status?: string;
  createdAt?: string;
  updatedAt?: string;
  infrastructureId?: number | null;
  infrastructureName?: string | null;
  infrastructureImageUrl?: string | null;
}
