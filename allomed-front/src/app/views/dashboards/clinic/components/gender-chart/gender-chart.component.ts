import { Component, inject } from '@angular/core'
import type { ChartOptions } from '@common/apexchart.model'
import { formatNumber } from '@core/helper/utils'
import { StatisticGender } from '@core/interfaces/Statistic'
import { User } from '@core/interfaces/User'
import { StatisticsService } from '@core/services/statistics.service'
import { NgApexchartsModule } from 'ng-apexcharts'

@Component({
  selector: 'gender-chart',
  standalone: true,
  imports: [NgApexchartsModule],
  templateUrl: './gender-chart.component.html',
  styles: ``,
})
export class GenderChartComponent {
  genderChartOpts: Partial<ChartOptions> = {
    series: [0, 0, 0],
    chart: {
      height: 233,
      type: 'donut',
    },
    legend: {
      show: false,
    },
    stroke: {
      width: 0,
    },
    plotOptions: {
      pie: {
        donut: {
          size: '75%',
          labels: {
            show: true,
            total: {
              showAlways: true,
              show: true,
            },
          },
        },
      },
    },
    colors: ['#465dff', '#6ac75a', '#67baf1'],
    dataLabels: {
      enabled: false,
    },
    tooltip: {
      y: {
        formatter: (opts: any) => {
          const labels = ['Male', 'Female', 'Child']
          return labels[opts.seriesIndex]
        },
      },
    },
    responsive: [
      {
        breakpoint: 480,
        options: {
          chart: {
            width: 200,
          },
        },
      },
    ],
  }

  user!: User
  role!: string
  statisticGenger: StatisticGender = {
    male_patients: 0,
    female_patients: 0,
    child_patients: 0,
  }
  _getpercentages!: number[]

  private statisticsService = inject(StatisticsService)

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user')!)
    this.role = this.user.role.name!.toUpperCase()

    this.getStatisticGender()
  }

  getStatisticGender() {
    var series = [0, 0, 0]
    this.statisticsService
      .getStatisticGender(this.role, this.user.id!)
      .subscribe({
        next: (res) => {
          series = [
            res.male_patients!,
            res.female_patients!,
            res.child_patients!,
          ]
          this.statisticGenger = res
          this.genderChartOpts.series = series
          this._getpercentages = this.getPercentages(series)
        },
        error: (err) => {
          console.log(err)
        },
      })
  }

  _formatnumber(num: number): string {
    return formatNumber(num)
  }

  getPercentages(arr: number[]): number[] {
    const total = arr.reduce((sum, value) => sum + value, 0)
    if (total === 0) return arr.map(() => 0)

    return arr.map((value) => parseFloat(((value / total) * 100).toFixed(2)))
  }
}
