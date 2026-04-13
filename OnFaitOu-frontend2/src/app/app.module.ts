

import { AppComponent } from "./app.component";
import { AdminMainLayoutComponent } from "./backoffice/adminTemplate/layout/admin-main-layout/admin-main-layout.component";

import { AdminSidebarComponent } from "./backoffice/adminTemplate/layout/admin-sidebar/admin-sidebar.component";

import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';

import { routes } from "./app.routes";

import { HttpClientModule } from "@angular/common/http";
import { MatTableModule } from "@angular/material/table";
import { MatButtonModule } from "@angular/material/button";
import { MatIconModule } from "@angular/material/icon";
import { MatChipsModule } from "@angular/material/chips";
import { MatPaginatorModule } from "@angular/material/paginator";
import { MatInputModule } from "@angular/material/input";
import { MatProgressSpinnerModule } from "@angular/material/progress-spinner";
import { MatCardModule } from "@angular/material/card";
import { MatFormFieldModule } from "@angular/material/form-field";

import { MatSelectModule } from "@angular/material/select";
import { MatDatepickerModule } from "@angular/material/datepicker";
import { provideNativeDateAdapter } from "@angular/material/core";



import { EditInfraComponent } from "./backoffice/adminTemplate/Features/edit-infra/edit-infra.component";
import { CreateInfraComponent } from "./backoffice/adminTemplate/Features/create-infra/create-infra.component";
import { InfraListComponent } from "./backoffice/adminTemplate/Features/infra-list/infra-list.component";
import { CreateEquipementComponent } from "./backoffice/adminTemplate/Features/Equipement/Create/create.component";
import { UpdateEquipementComponent } from "./backoffice/adminTemplate/Features/Equipement/Update/update.component";
import { EquipementListComponent } from "./backoffice/adminTemplate/Features/Equipement/Liste/liste.component";
import { EquipementComponent } from "./backoffice/adminTemplate/Features/Equipement/equipement.component";
import { EditSalleComponent } from "./backoffice/adminTemplate/Features/edit-salle/edit-salle.component";
import { CreateSalleComponent } from "./backoffice/adminTemplate/Features/create-salle/create-salle.component";
import { SalleListComponent } from "./backoffice/adminTemplate/Features/salle-list/salle-list.component";
import { FrontofficeLayoutComponent } from "./frontoffice/layout/frontoffice-layout/frontoffice-layout.component";
import { NavbarComponent } from "./frontoffice/layout/navbar/navbar.component";
import { FooterComponent } from "./frontoffice/layout/footer/footer.component";
import { HomeComponent } from "./frontoffice/pages/home/home.component";
import { SignInComponent } from "./frontoffice/pages/sign-in/sign-in.component";
import { SignUpComponent } from "./frontoffice/pages/sign-up/sign-up.component";
import { MyReservationsComponent } from "./frontoffice/pages/my-reservations/my-reservations.component";
import { InfrastructureCatalogComponent } from "./frontoffice/components/infrastructure-catalog/infrastructure-catalog.component";
import { EventCatalogComponent } from "./frontoffice/components/event-catalog/event-catalog.component";
import { InfrastructuresPageComponent } from "./frontoffice/pages/infrastructures-page/infrastructures-page.component";
import { EventsPageComponent } from "./frontoffice/pages/events-page/events-page.component";
import { EventListComponent } from "./backoffice/adminTemplate/Features/event-list/event-list.component";
import { CreateEventComponent } from "./backoffice/adminTemplate/Features/create-event/create-event.component";
import { EditEventComponent } from "./backoffice/adminTemplate/Features/edit-event/edit-event.component";
import { ReservationManagementComponent } from "./backoffice/adminTemplate/Features/reservation-management/reservation-management.component";
import { EventDetailsPageComponent } from "./frontoffice/pages/event-details-page/event-details-page.component";

@NgModule({
  declarations: [
    AppComponent,
    EditInfraComponent,
    CreateInfraComponent,
    InfraListComponent,
    AdminMainLayoutComponent,
    AdminSidebarComponent,
    CreateEquipementComponent,
    UpdateEquipementComponent,
    EquipementListComponent,
    EquipementComponent,
    SalleListComponent,
    CreateSalleComponent,
    EditSalleComponent,
    FrontofficeLayoutComponent,
    NavbarComponent,
    FooterComponent,
    HomeComponent,
    SignInComponent,
    SignUpComponent,
    MyReservationsComponent,
    InfrastructureCatalogComponent,
    EventCatalogComponent,
    InfrastructuresPageComponent,
    EventsPageComponent,
    EventListComponent,
    CreateEventComponent,
    EditEventComponent,
    ReservationManagementComponent,
    EventDetailsPageComponent


  ],
  imports: [
    BrowserModule,
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    HttpClientModule,   
      MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatChipsModule,
    MatPaginatorModule,
    MatInputModule,
MatProgressSpinnerModule,
MatCardModule,
MatFormFieldModule,

MatButtonModule,

MatIconModule,

MatProgressSpinnerModule,MatSelectModule,MatDatepickerModule,

    RouterModule.forRoot(routes),
  ],
  providers: [provideNativeDateAdapter()],
  bootstrap: [AppComponent]
})
export class AppModule {}