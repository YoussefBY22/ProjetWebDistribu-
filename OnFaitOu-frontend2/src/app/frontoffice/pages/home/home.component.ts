import { Component, OnInit } from '@angular/core';
import { Hall } from '../../../../core/model/hall.model';
import { HallService } from '../../../../core/services/hall.service';

@Component({
  selector: 'app-home',
  standalone: false,
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss'
})
export class HomeComponent {
  halls: Hall[];

  constructor(private readonly hallService: HallService) {
    this.halls = this.hallService.getHalls();
  }

  trackByHallId(_: number, hall: Hall): number {
    return hall.id;
  }
}

