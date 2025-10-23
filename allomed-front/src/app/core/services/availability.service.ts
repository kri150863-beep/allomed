import { baseUrl } from '@common/constants';
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Availability } from '@core/interfaces/Availability';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AvailabilityService {

  URL: string = baseUrl + 'availability'

  constructor(
    private http: HttpClient
  ) { }

  all(locationId: number, dayId: number): Observable<any> {
    return this.http.get<any>(this.URL + '/all/' + locationId + '/' + dayId)
  }

  get(id: number): Observable<any> {
    return this.http.get<any>(this.URL + '/' + id)
  }

  add(availability: Availability): Observable<any> {
    return this.http.post<any>(this.URL, availability)
  }

  edit(availability: Availability): Observable<any> {
    return this.http.put<any>(this.URL, availability)
  }

  delete(id: number): Observable<any> {
    return this.http.delete<any>(this.URL + '/' + id)
  }

  currencies(): Observable<any> {
    return this.http.get<any>(this.URL + '/currencies')
  }
}
