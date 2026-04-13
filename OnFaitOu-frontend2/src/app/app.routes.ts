import { Routes } from '@angular/router';
import { AdminMainLayoutComponent } from './backoffice/adminTemplate/layout/admin-main-layout/admin-main-layout.component';
import { InfraListComponent } from './backoffice/adminTemplate/Features/infra-list/infra-list.component';
import { EditInfraComponent } from './backoffice/adminTemplate/Features/edit-infra/edit-infra.component';
import { CreateInfraComponent } from './backoffice/adminTemplate/Features/create-infra/create-infra.component';
import { EquipementComponent } from './backoffice/adminTemplate/Features/Equipement/equipement.component';
import { EquipementListComponent } from './backoffice/adminTemplate/Features/Equipement/Liste/liste.component';
import { UpdateEquipementComponent } from './backoffice/adminTemplate/Features/Equipement/Update/update.component';
import { CreateEquipementComponent } from './backoffice/adminTemplate/Features/Equipement/Create/create.component';
import { SalleListComponent } from './backoffice/adminTemplate/Features/salle-list/salle-list.component';
import { EditSalleComponent } from './backoffice/adminTemplate/Features/edit-salle/edit-salle.component';
import { CreateSalleComponent } from './backoffice/adminTemplate/Features/create-salle/create-salle.component';
import { FrontofficeLayoutComponent } from './frontoffice/layout/frontoffice-layout/frontoffice-layout.component';
import { HomeComponent } from './frontoffice/pages/home/home.component';
import { SignInComponent } from './frontoffice/pages/sign-in/sign-in.component';
import { SignUpComponent } from './frontoffice/pages/sign-up/sign-up.component';
import { MyReservationsComponent } from './frontoffice/pages/my-reservations/my-reservations.component';
import { MyReclamationsComponent } from './frontoffice/pages/my-reclamations/my-reclamations.component';
import { ProfileComponent } from './frontoffice/pages/profile/profile.component';
import { InfrastructuresPageComponent } from './frontoffice/pages/infrastructures-page/infrastructures-page.component';
import { EventsPageComponent } from './frontoffice/pages/events-page/events-page.component';
import { AuthGuard } from '../core/guards/auth.guard';
import { ReclamationManagementComponent } from './backoffice/adminTemplate/Features/reclamations/reclamation-management.component';
import { EventListComponent } from './backoffice/adminTemplate/Features/event-list/event-list.component';
import { CreateEventComponent } from './backoffice/adminTemplate/Features/create-event/create-event.component';
import { EditEventComponent } from './backoffice/adminTemplate/Features/edit-event/edit-event.component';
import { EventDetailsPageComponent } from './frontoffice/pages/event-details-page/event-details-page.component';
import { ReservationManagementComponent } from './backoffice/adminTemplate/Features/reservation-management/reservation-management.component';



export const routes: Routes = [
  // frontoffice routes
  {
    path: '',
    component: FrontofficeLayoutComponent,
    children: [
      { path: '', redirectTo: 'home', pathMatch: 'full' },
      { path: 'home', component: HomeComponent },
      { path: 'infrastructures', component: InfrastructuresPageComponent },
      { path: 'events', component: EventsPageComponent },
      { path: 'events/:id', component: EventDetailsPageComponent },
      { path: 'sign-in', component: SignInComponent },
      { path: 'sign-up', component: SignUpComponent },
      { path: 'reclamation', component: MyReclamationsComponent },
      { path: 'profile', component: ProfileComponent, canActivate: [AuthGuard] },
      { path: 'my-reservations', component: MyReservationsComponent, canActivate: [AuthGuard] },
      { path: 'my-reclamations', component: MyReclamationsComponent, canActivate: [AuthGuard] }
    ]
  },

  //admin routes : 
  {
    path: 'admin',
    component: AdminMainLayoutComponent,
    children: [
      // dashboard

      //infra
      { path: 'infrastructures', component: InfraListComponent },
      { path: 'infrastructures/:id', component: EditInfraComponent },
      { path: 'infrastructure/create', component: CreateInfraComponent },
      { path: 'infrastructures/edit/:id', component: EditInfraComponent },
      { path: 'reclamations', component: ReclamationManagementComponent },
      // events
      { path: 'evenements', component: EventListComponent },
      { path: 'evenements/create', component: CreateEventComponent },
      { path: 'evenements/edit/:id', component: EditEventComponent },
      { path: 'reservations', component: ReservationManagementComponent },
       //salles
      { path: 'salles', component: SalleListComponent },
      { path: 'salles/:id', component: EditSalleComponent },
      { path: 'salle/create', component: CreateSalleComponent },
      { path: 'salles/edit/:id', component: EditSalleComponent },
   {
    path: 'equipements',
    component: EquipementComponent,
    children: [
      { path: '', redirectTo: 'list', pathMatch: 'full' }, // default
      { path: 'list', component: EquipementListComponent },
      { path: 'create', component: CreateEquipementComponent },
      { path: 'edit/:id', component: UpdateEquipementComponent }
    ]
  }
    ]
  },
  { path: '**', redirectTo: 'home' }

];
