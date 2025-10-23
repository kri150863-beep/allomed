import { baseUrl } from '@common/constants';
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Country } from '@core/interfaces/Country';
import { User } from '@core/interfaces/User';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class CountryService {

  URL: string = baseUrl + 'country/'

  country: Country | null = null

  constructor(
    private http: HttpClient
  ) { }

  all(): Observable<Country[]> {
    return this.http.get<Country[]>(this.URL+'all');
  }

}
