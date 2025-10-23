import { baseUrl } from '@common/constants';
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Medical } from '@core/interfaces/User';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class SearchMedicalService {

  URL: string = baseUrl + 'search'

  constructor(
    private http: HttpClient
  ) { }

  searchMedical(request: Medical): Observable<any> {
    return this.http.post<any>(this.URL+'/medicals', request)
  }

  allSpecialities(): Observable<any> {
    return this.http.get<any>(this.URL+'/specialities')
  }

}
