import { Pipe, PipeTransform } from '@angular/core'
type DayOfWeek =
  | 'MONDAY'
  | 'TUESDAY'
  | 'WEDNESDAY'
  | 'THURSDAY'
  | 'FRIDAY'
  | 'SATURDAY'
  | 'SUNDAY'

interface DayOrder {
  MONDAY: number
  TUESDAY: number
  WEDNESDAY: number
  THURSDAY: number
  FRIDAY: number
  SATURDAY: number
  SUNDAY: number
}

@Pipe({
  name: 'orderByDay',
})
export class OrderByDayPipe implements PipeTransform {
  private dayOrder: DayOrder = {
    MONDAY: 1,
    TUESDAY: 2,
    WEDNESDAY: 3,
    THURSDAY: 4,
    FRIDAY: 5,
    SATURDAY: 6,
    SUNDAY: 7,
  }

  transform(value: { [key: string]: any }): { [key: string]: any } {
    if (!value) return {}

    // Get entries, sort them by day order
    const sortedEntries = Object.entries(value).sort(([dayA], [dayB]) => {
      const orderA = this.dayOrder[dayA as DayOfWeek] || 8
      const orderB = this.dayOrder[dayB as DayOfWeek] || 8
      return orderA - orderB
    })
    return sortedEntries;
  }

}
