export enum ReclamationStatus {
  OPEN = 'OPEN',
  IN_PROGRESS = 'IN_PROGRESS',
  RESOLVED = 'RESOLVED',
  REJECTED = 'REJECTED'
}

export enum ReclamationPriority {
  LOW = 'LOW',
  MEDIUM = 'MEDIUM',
  HIGH = 'HIGH',
  CRITICAL = 'CRITICAL'
}

export interface Reclamation {
  id?: number;
  title: string;
  description: string;
  status?: ReclamationStatus;
  priority?: ReclamationPriority;
  clientId: number;
  salleId?: number;
  assignedAgent?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface ReclamationRequest {
  title: string;
  description: string;
  clientId: number;
  priority?: ReclamationPriority;
}

export interface ReclamationResponse {
  id: number;
  title: string;
  description: string;
  status: string;
  priority: string;
  clientId: number;
  salleId?: number;
  assignedAgent?: string;
  createdAt: string;
  updatedAt: string;
}
