import { baseUrl } from '@common/constants';
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Archivement } from '@core/interfaces/User';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ArchivementService {

  URL: string = baseUrl + 'achievement'

  constructor(
    private http: HttpClient
  ) { }

  all(idUser: number): Observable<any> {
    return this.http.get<any>(this.URL + '/all/' + idUser)
  }

  add(archivement: Archivement): Observable<any> {
    return this.http.post<any>(this.URL, archivement)
  }

  edit(archivement: Archivement): Observable<any> {
    return this.http.put<any>(this.URL, archivement)
  }

  delete(id: number): Observable<any> {
    return this.http.delete<any>(this.URL + '/' + id)
  }
}
