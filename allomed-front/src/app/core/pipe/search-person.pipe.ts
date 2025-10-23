import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'searchPerson'
})
export class SearchPersonPipe implements PipeTransform {

  transform(persons: any[], searchText: string): any[] {
    if (!persons || !searchText) {
      return persons; // Return all if no search text
    }

    searchText = searchText.toLowerCase();

    return persons.filter(person => {
      return (
        person.name.toLowerCase().includes(searchText) ||
        person.area.toLowerCase().includes(searchText) ||
        person.district.toLowerCase().includes(searchText)
      );
    });
  }

}
