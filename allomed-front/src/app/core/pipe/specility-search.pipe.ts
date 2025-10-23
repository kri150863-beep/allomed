import { Pipe, PipeTransform } from '@angular/core'
import { Speciality } from '@core/interfaces/User';

@Pipe({
  name: 'specilitySearch',
})
export class SpecilitySearchPipe implements PipeTransform {
  transform(specialities: Speciality[], searchText: string): Speciality[] {
    if (!specialities || !searchText) {
      return specialities;
    }

    searchText = searchText.toLowerCase();

    return specialities.filter(spec => {
      return (
        spec.name!.toLowerCase().includes(searchText) ||
        spec.displayName!.toLowerCase().includes(searchText) ||
        spec.description!.toLowerCase().includes(searchText)
      );
    });
  }
}
