import type { Route } from "@angular/router";
import { DoctorsComponent } from "./admin/doctors/doctors.component";
import { DoctorsDetailsComponent } from "./doctors-details/doctors-details.component";
import { AddDoctorsComponent } from "./add-doctors/add-doctors.component";
import { PatientsComponent } from "./patients/patients.component";
import { PatientDetailsComponent } from "./patient-details/patient-details.component";
import { AddPatientsComponent } from "./add-patients/add-patients.component";
import { AppointmentsComponent } from "./appointments/appointments.component";
import { PaymentsComponent } from "./payments/payments.component";
import { DepartmentsComponent } from "./departments/departments.component";
import { HospitalContactsComponent } from "./hospital-contacts/hospital-contacts.component";
import { ReviewsComponent } from "./reviews/reviews.component";
import { StaffsComponent } from "./staffs/staffs.component";
import { BusinessLocationComponent } from "./business-location/business-location.component";
import { LocationsComponent } from "./business-location/components/locations/locations.component";
import { AvailabilityComponent } from "./business-location/components/availability/availability.component";
import { patientNotAccessGuard } from "@core/guards/patient-not-access.guard";
import { ConsultationComponent } from "./appointments/consultation/consultation.component";
import { CreateConsulationComponent } from "./appointments/consultation/create-consulation/create-consulation.component";
import { EditConsulationComponent } from "./appointments/consultation/edit-consulation/edit-consulation.component";
import { SecretariesComponent } from "./secretary/secretaries/secretaries.component";
import { LinkedSecretariesComponent } from "./secretary/linked-secretaries/linked-secretaries.component";
import { secretaryNotAccessGuard } from "@core/guards/secretary-not-access.guard";
import { doctorNotAccessGuard } from "@core/guards/doctor-not-access.guard";
import { LinkedDoctorsComponent } from "./manage-doctor/linked-doctors/linked-doctors.component";

export const HOSPITAL_ROUTES: Route[] = [
  {
    path: 'doctors',
    component: DoctorsComponent,
    data: { title: 'Doctors' },
    canActivate: [patientNotAccessGuard, secretaryNotAccessGuard],
  },
  {
    path: 'doctors-details',
    component: DoctorsDetailsComponent,
    data: { title: 'Doctors Detail' },
    canActivate: [patientNotAccessGuard],
  },
  {
    path: 'doctor-details/:id',
    component: DoctorsDetailsComponent,
    data: { title: 'Doctor Detail' }
  },
  {
    path: 'secretary-details',
    component: DoctorsDetailsComponent,
    data: { title: 'Secretary Detail' },
    canActivate: [patientNotAccessGuard, doctorNotAccessGuard],
  },
  {
    path: 'secretary-details/:id',
    component: DoctorsDetailsComponent,
    data: { title: 'secretary Detail' }
  },
  {
    path: 'doctors-business',
    component: BusinessLocationComponent,
    data: { title: 'Business Location' },
    children: [
      {
        path: '',
        redirectTo: 'location',
        pathMatch: 'full'
      },
      {
        path: 'location',
        component: LocationsComponent,
        data: { title: 'Locations' }
      },
      {
        path: 'location/availability/:id/:name',
        component: AvailabilityComponent,
        data: { title: 'Availability' }
      }
    ],
    canActivate: [patientNotAccessGuard],
  },
  {
    path: 'all-secretaries',
    component: SecretariesComponent,
    data: { title: 'All Secretaries' },
    canActivate: [patientNotAccessGuard, secretaryNotAccessGuard],
  },
  {
    path: 'linked-secretaries',
    component: LinkedSecretariesComponent,
    data: { title: 'Linked Secretaries' },
    canActivate: [patientNotAccessGuard, secretaryNotAccessGuard],
  },
  {
    path: 'linked-doctors',
    component: LinkedDoctorsComponent,
    data: { title: 'Linked Doctors' },
    canActivate: [patientNotAccessGuard, doctorNotAccessGuard]
  },
  {
    path: 'add-doctors',
    component: AddDoctorsComponent,
    data: { title: 'Add Doctors' },
    canActivate: [patientNotAccessGuard, secretaryNotAccessGuard],
  },
  {
    path: 'patients',
    component: PatientsComponent,
    data: { title: 'Patients' }
  },
  {
    path: 'patients-details',
    component: PatientDetailsComponent,
    data: { title: 'Patient Details' },
    canActivate: [doctorNotAccessGuard]
  },
  {
    path: 'patient-details/:id',
    component: PatientDetailsComponent,
    data: { title: 'Patient Details' }
  },
  {
    path: 'add-patients',
    component: AddPatientsComponent,
    data: { title: 'Add Patients' },
    canActivate: [patientNotAccessGuard]
  },
  {
    path: 'appointments',
    component: AppointmentsComponent,
    data: { title: 'Appointments' },
  },
  {
    path: 'appointments/consultation/:id',
    component: ConsultationComponent,
    data: { title: 'Consultation' }
  },
  {
    path: 'appointments/consultation/create/:id',
    component: CreateConsulationComponent,
    data: { title: 'Consultation' }
  },
  {
    path: 'appointments/consultation/edit/:id',
    component: EditConsulationComponent,
    data: { title: 'Consultation' }
  },
  {
    path: 'payments',
    component: PaymentsComponent,
    data: { title: 'Payments' }
  },
  {
    path: 'departments',
    component: DepartmentsComponent,
    data: { title: 'Departments' }
  },
  {
    path: 'reviews',
    component: ReviewsComponent,
    data: { title: 'Reviews' }
  },
  {
    path: 'hospital-contacts',
    component: HospitalContactsComponent,
    data: { title: 'Hospital Contacts' }
  },
  {
    path: 'staffs',
    component: StaffsComponent,
    data: { title: 'Staff' }
  },
]
