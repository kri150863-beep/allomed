import { Pipe, PipeTransform } from '@angular/core'
import { Speciality } from '@core/interfaces/User';

@Pipe({
  name: 'alphabeticalStart',
})
export class AlphabeticalStartPipe implements PipeTransform {
  transform(specialities: Speciality[], searchText: string): Speciality[] {
    if (!specialities || !searchText) {
      return specialities;
    }

    searchText = searchText.toLowerCase();

    return specialities.filter(spec =>
      spec.name?.toLowerCase().startsWith(searchText)
    );
  }
}
