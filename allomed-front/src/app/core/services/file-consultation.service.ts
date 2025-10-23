import { HttpClient, HttpParams } from '@angular/common/http'
import { Injectable } from '@angular/core'
import { baseUrl } from '@common/constants'
import { Observable } from 'rxjs'

@Injectable({
  providedIn: 'root',
})
export class FileConsultationService {
  URL: string = baseUrl + 'file-consultation'

  constructor(private http: HttpClient) {}

  getFiles(consultationId: number): Observable<any> {
    return this.http.get(this.URL + `/all/${consultationId}`)
  }

  add(formData: any): Observable<any> {
    return this.http.post<any>(this.URL, formData)
  }

  downloadFile(path: string): Observable<any> {
    const options = {
      responseType: 'blob' as 'json', // 'blob' pour les fichiers binaires
      params: new HttpParams().set('path', path),
    }
    return this.http.get(this.URL + `/download`, options)
  }

  deleteFile(fileConsultationId: number): Observable<any> {
    return this.http.delete(this.URL + `/${fileConsultationId}`)
  }
}
