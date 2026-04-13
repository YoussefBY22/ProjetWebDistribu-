import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router, ActivatedRoute } from '@angular/router';
import { FormsModule, NgForm } from '@angular/forms';
import { Salle, Category } from '../../../../../core/model/salle.model';

import { CategoryUtils } from '../../../../../core/utils/category.utils';
import { SalleService } from '../../../../../core/services/salle.service';

@Component({
  selector: 'app-edit-salle',
  standalone: false,
  templateUrl: './edit-salle.component.html',
  styleUrls: ['./edit-salle.component.scss']
})
export class EditSalleComponent implements OnInit {
  salle: Salle = {
    name: '',
    description: '',
    location: '',
    category: Category.Salle_Reunion_Formation,
    surface: 0,
    capacity: 0,
    price: ''
  };

  categories = Object.values(Category);
  formattedCategories = CategoryUtils.getAllFormattedCategories();
  loading: boolean = false;
  error: string = '';
  salleId: number = 0;

  constructor(
    private salleService: SalleService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      this.salleId = +params['id'];
      if (this.salleId) {
        this.loadSalle();
      }
    });
  }

  loadSalle(): void {
    this.loading = true;
    this.error = '';

    this.salleService.getById(this.salleId).subscribe({
      next: (data) => {
        this.salle = data;
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Error loading room';
        this.loading = false;
        console.error('Load error:', err);
      }
    });
  }

  onSubmit(form: NgForm): void {
    if (form.valid && this.salleId) {
      this.loading = true;
      this.error = '';

      this.salleService.update(this.salleId, this.salle).subscribe({
        next: (response) => {
          this.loading = false;
          this.router.navigate(['/admin/salles']);
        },
        error: (err) => {
          this.loading = false;
          this.error = 'Error updating room';
          console.error('Update error:', err);
        }
      });
    }
  }

  onCancel(): void {
    this.router.navigate(['/admin/salles']);
  }
}