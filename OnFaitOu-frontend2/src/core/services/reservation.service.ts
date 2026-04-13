import { Injectable } from '@angular/core';
import { Reservation } from '../model/reservation.model';
import { MOCK_RESERVATIONS } from '../mock/mock-data';

@Injectable({
  providedIn: 'root'
})
export class ReservationService {
  getReservationsByUser(userId: number): Reservation[] {
    return MOCK_RESERVATIONS.filter((reservation) => reservation.userId === userId);
  }
}
