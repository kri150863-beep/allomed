import { baseUrl } from '@common/constants';
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Experience } from '@core/interfaces/User';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ExperienceService {

  URL: string = baseUrl + 'experience'

  constructor(
    private http: HttpClient
  ) { }

  all(idUser: number): Observable<any> {
    return this.http.get<any>(this.URL + '/all/' + idUser)
  }

  add(experience: Experience): Observable<any> {
    return this.http.post<any>(this.URL, experience)
  }

  edit(experience: Experience): Observable<any> {
    return this.http.put<any>(this.URL, experience)
  }

  delete(id: number): Observable<any> {
    return this.http.delete<any>(this.URL + '/' + id)
  }
}
