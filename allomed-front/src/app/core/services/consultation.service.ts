import { HttpClient } from '@angular/common/http'
import { inject, Injectable } from '@angular/core'
import { baseUrl } from '@common/constants'
import { Consultation } from '@core/interfaces/Consultation'
import { Observable } from 'rxjs'

@Injectable({
  providedIn: 'root',
})
export class ConsultationService {

  URL: string = baseUrl + 'consultation'

  private http = inject(HttpClient)

  add(consultation: Consultation): Observable<any> {
    return this.http.post<any>(this.URL, consultation)
  }

  edit(consultation: Consultation): Observable<any> {
    return this.http.put<any>(this.URL, consultation)
  }

  get(id: number): Observable<any> {
    return this.http.get<any>(this.URL + '/' + id)
  }

  getByAppointment(id: number): Observable<any> {
    return this.http.get<any>(this.URL + '/all/' + id)
  }
}
