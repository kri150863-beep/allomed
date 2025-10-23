import { HttpClient } from '@angular/common/http'
import { Injectable } from '@angular/core'
import { baseUrl } from '@common/constants'
import { Doctor } from '@core/interfaces/User'
import { Observable } from 'rxjs'

@Injectable({
  providedIn: 'root',
})
export class LandingPageService {
  URL: string = baseUrl + 'landing'
  ElastURL: string = baseUrl + 'user-document'

  doctor: Doctor | null = null

  constructor(private http: HttpClient) {}

  getDoctorsDocument(page: number = 0, size: number = 4): Observable<any> {
    return this.http.get<any>(
      `${this.ElastURL}/doctors?page=${page}&size=${size}`
    )
  }

  searchDoctorsDocument(
    query: string,
    page: number = 0,
    size: number = 8
  ): Observable<any> {
    return this.http.get<any>(
      `${this.ElastURL}/search?query=${query}&page=${page}&size=${size}`
    )
  }

  getDoctorDocument(username: string): Observable<any> {
    return this.http.get<any>(`${this.ElastURL}/profile/${username}`)
  }

  getInfos(): Observable<any> {
    return this.http.get<any>(`${this.URL}/infos`)
  }

  getFile(path: string): Observable<any> {
    return this.http.get(this.URL + `/get-file?path=${path}`, {
      responseType: 'blob',
    })
  }

  getEducationals(id: string): Observable<any> {
    return this.http.get<any>(this.URL + '/educationals/' + id)
  }

  getExpertises(id: string): Observable<any> {
    return this.http.get<any>(this.URL + '/expertises/' + id)
  }

  getExperiences(id: string): Observable<any> {
    return this.http.get<any>(this.URL + '/experiences/' + id)
  }

  getAchievements(id: string): Observable<any> {
    return this.http.get<any>(this.URL + '/achievements/' + id)
  }

  getConsultationAvailability(id: string): Observable<any> {
    return this.http.get<any>(this.URL + '/availabilties-locations/' + id)
  }

  getSpeciality(name: string): Observable<any> {
    return this.http.get<any>(this.URL + '/speciality/' + name)
  }

  getDoctorsBySpecialities(
    name: string,
    page: number = 0,
    size: number = 4
  ): Observable<any> {
    return this.http.get<any>(
      this.URL + '/doctors/' + name + '?page=' + page + '&size=' + size
    )
  }
}
