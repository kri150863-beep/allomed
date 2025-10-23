import { baseUrl } from '@common/constants';
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Educational } from '@core/interfaces/User';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class EducationalService {

  URL: string = baseUrl + 'educational'

  constructor(
    private http: HttpClient
  ) { }

  all(idUser: number): Observable<any> {
    return this.http.get<any>(this.URL + '/all/' + idUser)
  }

  add(educational: Educational): Observable<any> {
    return this.http.post<any>(this.URL, educational)
  }

  edit(educational: Educational): Observable<any> {
    return this.http.put<any>(this.URL, educational)
  }

  delete(id: number): Observable<any> {
    return this.http.delete<any>(this.URL+'/' + id)
  }
}
