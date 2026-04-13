import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { Router, RouterLink, RouterModule } from '@angular/router';


interface MenuItem {
  label: string;
  icon: string;
  routerLink: string;
  isActive?: boolean;
  isSelected?: boolean;
}
@Component({
  selector: 'app-admin-sidebar',
standalone:false,
  templateUrl: './admin-sidebar.component.html',
  styleUrl: './admin-sidebar.component.scss'
})
export class AdminSidebarComponent {

  sidebarCollapsed: boolean = false;
  selectedItem: string = '';

  constructor(private router: Router) {}

  items: MenuItem[] = [
      {
      label: 'Dashboard Infrastructures',
      icon: 'ti ti-building',
      routerLink: '/admin/dashboard'
    },
    {
      label: 'users',
      icon: 'ti ti-building',
      routerLink: '/admin/users'
    },
    {
      label: 'Infrastructures',
      icon: 'ti ti-building',
      routerLink: '/admin/infrastructures'
    },
    {
      label: 'Reclamations',
      icon: 'ti ti-ticket',
      routerLink: '/admin/reclamations'
    },
    
    {
      label: 'Salles',
      icon: 'ti ti-home',
      routerLink: '/admin/salles'
    },
    {
      label: 'equipements',
      icon: 'ti ti-category',
      routerLink: '/admin/equipements'
    },
    {
      label: 'Événements',
      icon: 'ti ti-calendar-event',
      routerLink: '/admin/evenements'
    },
    {
      label: 'Réservations',
      icon: 'ti ti-ticket',
      routerLink: '/admin/reservations'
    },
   

   /* {
      label: 'Categories des salles',
      icon: 'ti ti-category',
      routerLink: '/admin/categories-salle'
    },*/

  ];

  onLogoutClick() {
    this.router.navigate(['/admin/signin']);
  }

  toggleSidebar() {
    this.sidebarCollapsed = !this.sidebarCollapsed;
  }

  selectItem(routerLink: string) {
    this.selectedItem = routerLink;
  }

}
