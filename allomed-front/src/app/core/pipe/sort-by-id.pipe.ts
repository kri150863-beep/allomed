import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'sortById'
})
export class SortByIdPipe implements PipeTransform {

  transform(items: any[], direction: 'asc' | 'desc' = 'asc'): any[] {
    if (!items) return [];

    return items.sort((a, b) => {
      return direction === 'asc' ? a.id - b.id : b.id - a.id;
    });
  }

}
