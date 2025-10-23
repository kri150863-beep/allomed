import { Pipe, PipeTransform } from '@angular/core'

@Pipe({
  name: 'filterByName',
})
export class FilterByNamePipe implements PipeTransform {
  transform(appointments: any[], searchText: string): any[] {
    if (!appointments || !searchText) {
      return appointments
    }

    searchText = searchText.toLowerCase()

    return appointments.filter((appointment) => {
      const applicantFirst =
        appointment.applicant?.firstName?.toLowerCase() || ''
      const applicantLast = appointment.applicant?.lastName?.toLowerCase()

      return (
        applicantFirst.includes(searchText) ||
        applicantLast.includes(searchText)
      )
    })
  }
}
