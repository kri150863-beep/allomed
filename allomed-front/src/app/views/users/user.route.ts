import { Route } from '@angular/router'
import { DoctorsComponent } from './doctor/doctors/doctors.component'
import { PatientsComponent } from './patient/patients/patients.component'
import { UsersComponent } from './users.component'
import { SecretariesComponent } from './secretary/secretaries/secretaries.component'

export const USER_ROUTES: Route[] = [
  {
    path: '',
    redirectTo: 'all',
    pathMatch: 'full',
  },
  {
    path: 'all',
    component: UsersComponent,
    data: { title: 'Users' },
  },
  {
    path: 'doctors',
    component: DoctorsComponent,
    data: { title: 'Doctors' },
  },
  {
    path: 'secretaries',
    component: SecretariesComponent,
    data: { title: 'Secretaries' },
  },
  {
    path: 'patients',
    component: PatientsComponent,
    data: { title: 'Patients' },
  },
]
