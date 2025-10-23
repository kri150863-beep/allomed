import { baseUrl } from '@common/constants'
import { HttpClient } from '@angular/common/http'
import { Injectable } from '@angular/core'
import { Expertise, User } from '@core/interfaces/User'
import { Observable } from 'rxjs'

@Injectable({
  providedIn: 'root',
})
export class UserService {
  URL: string = baseUrl + 'user'
  URLExpert: string = baseUrl + 'expertise'

  _user: User | null = null

  constructor(private http: HttpClient) {}

  get(id: number): Observable<User> {
    return this.http.get<User>(this.URL + '/' + id)
  }

  getByUsername(username: string): Observable<User> {
    return this.http.get<User>(this.URL + '/username/' + username)
  }

  editUser(user: User): Observable<User> {
    return this.http.put<User>(this.URL, user)
  }

  //----------EXPERTISE----------\\
  allExpertise(idUser: number): Observable<any> {
    return this.http.get<any>(this.URLExpert + '/all/' + idUser)
  }

  addExpertise(expertise: Expertise): Observable<any> {
    return this.http.post<any>(this.URLExpert, expertise)
  }

  deleteExpertise(id: number): Observable<any> {
    return this.http.delete<any>(this.URLExpert + '/' + id)
  }

  //----------GESTION USER----------\\

  getUsers(page: number, size: number): Observable<any> {
    return this.http.get<any>(`${this.URL}/all?page=${page}&size=${size}`)
  }

  getAllDoctors(page: number, size: number): Observable<any> {
    return this.http.get<any>(`${this.URL}/doctors?page=${page}&size=${size}`)
  }

  getAllPatients(page: number, size: number): Observable<any> {
    return this.http.get<any>(`${this.URL}/patients?page=${page}&size=${size}`)
  }

  getAllSecretaries(page: number, size: number): Observable<any> {
    return this.http.get<any>(`${this.URL}/secretaries?page=${page}&size=${size}`)
  }

  toggleUserEnabled(id: number): Observable<User> {
    return this.http.patch(this.URL + '/toggleEnabled/' + id, {})
  }

  // Secretaries(page: number, size: number): Observable<User[]> {
  //   return this.http.get<User[]>(this.URL + '/secretaries')
  // }
}
