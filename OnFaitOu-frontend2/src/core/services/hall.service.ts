import { Injectable } from '@angular/core';
import { Hall } from '../model/hall.model';
import { MOCK_HALLS } from '../mock/mock-data';

@Injectable({
  providedIn: 'root'
})
export class HallService {
  getHalls(): Hall[] {
    return MOCK_HALLS;
  }

  getHallById(id: number): Hall | undefined {
    return MOCK_HALLS.find((hall) => hall.id === id);
  }
}
