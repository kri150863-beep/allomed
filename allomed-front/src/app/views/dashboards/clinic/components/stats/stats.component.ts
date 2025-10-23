import { Component, inject } from '@angular/core'
import { statData, StatType } from '../../data'
import { User } from '@core/interfaces/User'
import { NgClass, NgIf } from '@angular/common'
import { formatNumber } from '@core/helper/utils'
import { StatisticsService } from '@core/services/statistics.service'
import { StatisticAppointments, StatisticTotalPatients } from '@core/interfaces/Statistic'
import { ROLES_ENUM } from '@core/enums/rolesEnum'

@Component({
  selector: 'stats',
  standalone: true,
  imports: [NgIf],
  templateUrl: './stats.component.html',
  styles: ``,
})
export class StatsComponent {
  user!: User
  role!: string

  appointments!: StatisticAppointments
  totalPatients!: StatisticTotalPatients

  private statisticsService = inject(StatisticsService)

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user')!)
    this.role = this.user.role.name!.toUpperCase()

    this.getAppointments()
    this.getTotalPatients()
  }

  getAppointments() {
    this.statisticsService.getAppointments(this.role, this.user.id!).subscribe({
      next: (res) => {
        this.appointments = res
      },
      error: (err) => {
        console.log(err)
      },
    })

  }

  getTotalPatients() {
    this.statisticsService.getTotalPatients(this.role, this.user.id!).subscribe({
      next: (res) => {
        this.totalPatients = res
      },
      error: (err) => {
        console.log(err)
      },
    })

  }

  getRowClasses(): string {
    switch (this.role) {
      case 'DOCTOR':
        return 'align-items-center row row-cols-xxl-4 row-cols-md-2 row-cols-1'
      case 'PATIENT':
        return 'align-items-center row row-cols-xxl-2 row-cols-md-2 row-cols-1'
      default:
        return 'align-items-center row row-cols-xxl-5 row-cols-md-3 row-cols-1'
    }
  }

  _formatnumber(num: number): string {
    return formatNumber(num)
  }

}
