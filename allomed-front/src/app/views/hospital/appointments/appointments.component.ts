import {
  Component,
  CUSTOM_ELEMENTS_SCHEMA,
  inject
} from '@angular/core'
import { CommonModule } from '@angular/common'
import { AuthenticationService } from '@core/services/auth.service'
import { Router } from '@angular/router'
import { PageTitleComponent } from '@components/page-title.component'
import { DoctorAppointmentsComponent } from './doctor-appointments/doctor-appointments.component'
import { SecretaryAppointmentsComponent } from './secretary-appointments/secretary-appointments.component'
import { PatientAppointmentsComponent } from './patient-appointments/patient-appointments.component'

@Component({
  selector: 'appointments',
  standalone: true,
  imports: [
    PageTitleComponent,
    CommonModule,
    DoctorAppointmentsComponent,
    SecretaryAppointmentsComponent,
    PatientAppointmentsComponent,
  ],
  templateUrl: './appointments.component.html',
  styles: ``,
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class AppointmentsComponent {
  role: string = ''

  private authService = inject(AuthenticationService)
  public router = inject(Router)

  ngOnInit(): void {
    this.role = this.authService.getRole()!
  }

  isOnAppointmentPage(): boolean {
    return this.router.url.includes('/hospital/appointments')
  }
}
