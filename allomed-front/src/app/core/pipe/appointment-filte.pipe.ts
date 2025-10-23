import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'appointmentFilte'
})
export class AppointmentFiltePipe implements PipeTransform {

  transform(appointments: any[], searchText: string): any[] {
    if (!appointments || !searchText) {
      return appointments;
    }

    searchText = searchText.toLowerCase();

    return appointments.filter(appointment =>
      appointment.typeAppointment.toLowerCase().includes(searchText) ||
      appointment.statusAppointment.toLowerCase().includes(searchText) ||
      appointment.provider.username.toLowerCase()=== searchText
    );
  }

}
