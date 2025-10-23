import { baseUrl } from '@common/constants'
import { HttpClient } from '@angular/common/http'
import { Injectable } from '@angular/core'
import { Observable } from 'rxjs'

@Injectable({
  providedIn: 'root',
})
export class DoctorSecretaryService {
  URL: string = baseUrl + 'doctor-secretary/'

  constructor(private http: HttpClient) {}

  linkSecretary(doctorID: number, secretaryID: number): Observable<any> {
    return this.http.post<any>(
      `${this.URL}assign/${doctorID}/${secretaryID}`,
      {}
    )
  }

  getActiveSecretaries(doctorID: number): Observable<any> {
    return this.http.get<any>(
      `${this.URL}doctor/${doctorID}/secretaries/active`
    )
  }

  getActiveLinkSecretaries(doctorID: number, page: number, size: number): Observable<any> {
    return this.http.get<any>(
      `${this.URL}doctor/${doctorID}/linked-secretaries/active?page=${page}&size=${size}`
    )
  }

  ////////////////////////////////////////////////////////////////////
  getActiveLinkDoctors(secretaryID: number): Observable<any> {
    return this.http.get<any>(
      `${this.URL}secretary/${secretaryID}/linked-doctors/active`
    )
  }

  getActiveLinkDoctorsPag(
    secretaryID: number,
    page: number,
    size: number
  ): Observable<any> {
    return this.http.get<any>(
      `${this.URL}secretary/${secretaryID}/linked-doctors/activePag?page=${page}&size=${size}`
    )
  }

  updateStatus(doctorSecretaryID: number, status: string): Observable<any> {
    return this.http.put<any>(
      `${this.URL}update-status/${doctorSecretaryID}?status=${status}`,
      {}
    )
  }
}
