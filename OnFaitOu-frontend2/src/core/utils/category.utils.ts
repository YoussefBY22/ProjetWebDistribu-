import { Category } from '../model/salle.model';

export class CategoryUtils {
  static formatCategoryName(category: Category): string {
    const categoryMap: { [key in Category]: string } = {
      [Category.Salle_Conference_Ciminere]: 'Conference Room',
      [Category.Salle_Spectacle]: 'Show Room',
      [Category.Salle_Reunion_Formation]: 'Meeting & Training Room',
      [Category.Salle_Evennement_Marriage]: 'Event & Wedding Room',
      [Category.Salle_Sport]: 'Sports Room',
      [Category.Salle_Polyvalante]: 'Multipurpose Room'
    };
    
    return categoryMap[category] || category;
  }

  static getAllFormattedCategories(): { value: Category; label: string }[] {
    return Object.values(Category).map(category => ({
      value: category,
      label: this.formatCategoryName(category)
    }));
  }
}