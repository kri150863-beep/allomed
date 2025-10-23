import { HttpClient } from '@angular/common/http'
import { Injectable } from '@angular/core'
import { baseUrl } from '@common/constants'
import { Observable } from 'rxjs'

@Injectable({
  providedIn: 'root',
})
export class UploadImageService {

  URL: string = baseUrl + 'file-profile'

  constructor(private http: HttpClient) {}

  add(formData: any): Observable<any> {
    return this.http.post<any>(this.URL, formData)
  }

  getfiles(userId: number): Observable<any> {
    return this.http.get(this.URL + `/${userId}`);
  }

  _getFile(path: string): Observable<any> {
    return this.http.get(this.URL + `/get?path=${path}`, { responseType: 'blob' });
  }
}
