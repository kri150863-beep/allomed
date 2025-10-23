import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'appointmentSearch'
})
export class AppointmentSearchPipe implements PipeTransform {

  transform(value: unknown, ...args: unknown[]): unknown {
    return null;
  }

}
