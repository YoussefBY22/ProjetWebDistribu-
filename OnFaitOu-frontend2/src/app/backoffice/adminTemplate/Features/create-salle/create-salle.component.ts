import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { FormsModule, NgForm } from '@angular/forms';
import { Salle, Category } from '../../../../../core/model/salle.model';

import { CategoryUtils } from '../../../../../core/utils/category.utils';
import { SalleService } from '../../../../../core/services/salle.service';

@Component({
  selector: 'app-create-salle',
  standalone: false,
  templateUrl: './create-salle.component.html',
  styleUrls: ['./create-salle.component.scss']
})
export class CreateSalleComponent {
  salle: Salle = {
    name: '',
    description: '',
    location: '',
    category: Category.Salle_Reunion_Formation,
    surface: 0,
    capacity: 0,
    price: ''
  };

  categories = CategoryUtils.getAllFormattedCategories();
  loading: boolean = false;
  error: string = '';

  constructor(
    private salleService: SalleService,
    private router: Router
  ) {
    console.log('CreateSalleComponent loaded');
  }

  onSubmit(form: NgForm): void {
    if (form.valid) {
      this.loading = true;
      this.error = '';

      console.log('Sending salle data:', this.salle);

      this.salleService.create(this.salle).subscribe({
        next: (response) => {
          console.log('Create response:', response);
          this.loading = false;
          this.router.navigate(['/admin/salles']);
        },
        error: (err) => {
          this.loading = false;
          this.error = 'Error creating hall';
          console.error('Create error:', err);
        }
      });
    }
  }

  onCancel(): void {
    this.router.navigate(['/admin/salles']);
  }
}