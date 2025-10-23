import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'underscoreToDash'
})
export class UnderscoreToDashPipe implements PipeTransform {

  transform(value: any): any {
    if (typeof value === 'string') {
      return value.replace(/_/g, '-');
    }
    return value;
  }

}
