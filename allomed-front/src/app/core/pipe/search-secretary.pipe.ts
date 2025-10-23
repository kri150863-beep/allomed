import { Pipe, PipeTransform } from '@angular/core'
import { User } from '@core/interfaces/User'

@Pipe({
  name: 'searchSecretary',
})
export class SearchSecretaryPipe implements PipeTransform {
  transform(secretaries: User[], searchText: string): User[] {
    if (!secretaries || !searchText) {
      return secretaries
    }

    searchText = searchText.toLowerCase()

    return secretaries.filter((secretarie) => {
      const first_name = secretarie.firstName?.toLowerCase() || ''
      const last_name = secretarie.lastName?.toLowerCase() || ''
      const gender = secretarie.gender?.toLowerCase() || ''
      const email = secretarie.email?.toLowerCase() || ''

      return (
        first_name.includes(searchText) ||
        last_name.includes(searchText) ||
        gender.includes(searchText) ||
        email.includes(searchText)
      )
    })
  }
}
