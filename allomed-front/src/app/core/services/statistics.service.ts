import { HttpClient } from '@angular/common/http'
import { Injectable } from '@angular/core'
import { baseUrl } from '@common/constants'
import { Observable } from 'rxjs'

@Injectable({
  providedIn: 'root',
})
export class StatisticsService {
  URL: string = baseUrl + 'statistic'

  constructor(private http: HttpClient) {}

  getAppointments(role: string, userID: number): Observable<any> {
    return this.http.get<any>(this.URL + '/appointments/' + role + '/' + userID)
  }

  getTotalPatients(role: string, userID: number): Observable<any> {
    return this.http.get<any>(this.URL + '/total_patient/' + role + '/' + userID)
  }

  getStatisticGender(role: string, userID: number): Observable<any> {
    return this.http.get<any>(this.URL + '/genders/' + role + '/' + userID)
  }

}
