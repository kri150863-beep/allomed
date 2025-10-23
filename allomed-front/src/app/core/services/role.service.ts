import { baseUrl } from '@common/constants'
import { HttpClient } from '@angular/common/http'
import { Injectable } from '@angular/core'
import { Role } from '@core/interfaces/Role'
import { Observable } from 'rxjs'
import { Speciality } from '@core/interfaces/User'

@Injectable({
  providedIn: 'root',
})
export class RoleService {
  URL: string = baseUrl

  constructor(private http: HttpClient) {}

  all(): Observable<Role[]> {
    return this.http.get<Role[]>(this.URL + 'role/all')
  }

  allSpeciality(): Observable<Speciality[]> {
    return this.http.get<Speciality[]>(this.URL + 'speciality/all')
  }
}
