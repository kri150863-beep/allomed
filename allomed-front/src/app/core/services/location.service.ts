import { baseUrl } from '@common/constants';
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Location } from '@core/interfaces/Location';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class LocationService {

  URL: string = baseUrl + 'location'

  constructor(
    private http: HttpClient
  ) { }

  all(idUser: number): Observable<any> {
    return this.http.get<any>(this.URL + '/all/' + idUser)
  }

  get(id: number): Observable<any> {
    return this.http.get<any>(this.URL + '/' + id)
  }

  add(location: Location): Observable<any> {
    return this.http.post<any>(this.URL, location)
  }

  edit(location: Location): Observable<any> {
    return this.http.put<any>(this.URL, location)
  }

  delete(id: number): Observable<any> {
    return this.http.delete<any>(this.URL + '/' + id)
  }

}
