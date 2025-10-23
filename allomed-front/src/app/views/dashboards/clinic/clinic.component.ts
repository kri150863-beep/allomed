import { Component, OnInit } from '@angular/core'
import { StatsComponent } from './components/stats/stats.component'
import { PatientsChartComponent } from './components/patients-chart/patients-chart.component'
import { GenderChartComponent } from './components/gender-chart/gender-chart.component'
import { FlatpickrDirective } from '@core/directive/flatpickr.directive'
import { User } from '@core/interfaces/User'
import { CalendarComponent } from '@views/apps/calendar/calendar.component'
import { AppointmentsComponent } from '@views/hospital/appointments/appointments.component'
import { NgClass, NgIf } from '@angular/common'

@Component({
  selector: 'app-clinic',
  standalone: true,
  imports: [
    StatsComponent,
    CalendarComponent,
    PatientsChartComponent,
    GenderChartComponent,
    FlatpickrDirective,
    AppointmentsComponent,
    // NgClass,
    NgIf,
  ],
  templateUrl: './clinic.component.html',
  styles: ``,
})
export class ClinicComponent implements OnInit {

  user!: User
  role!: string

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user')!)
    this.role = this.user.role.name!.toUpperCase()
  }
}
