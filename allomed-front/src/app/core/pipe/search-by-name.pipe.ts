import { Pipe, PipeTransform } from '@angular/core'

@Pipe({
  name: 'searchByName',
})
export class SearchByNamePipe implements PipeTransform {
  transform(items: any[], searchText: string): any[] {
    if (!items || !searchText) {
      return items
    }

    searchText = searchText.toLowerCase()

    return items.filter((item) => {
      const isMatchName = item.name?.toLowerCase().includes(searchText)
      const isFolder = item.directory && searchText === 'folder'
      const isFile = !item.directory && searchText === 'file'
      return isMatchName || isFolder || isFile
    })
  }
}
