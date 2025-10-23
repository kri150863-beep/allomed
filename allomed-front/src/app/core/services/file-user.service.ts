import { HttpClient, HttpParams } from '@angular/common/http'
import { inject, Injectable } from '@angular/core'
import { baseUrl } from '@common/constants'
import { Observable, Subject } from 'rxjs'

@Injectable({
  providedIn: 'root',
})
export class FileUserService {
  URL: string = baseUrl + 'file-user'

  private http = inject(HttpClient)
  private callChildFunctionSource = new Subject<any>()
  callChildFunction$ = this.callChildFunctionSource.asObservable()

  callChildFunction(param: any) {
    this.callChildFunctionSource.next(param)
  }

  uploadFile(formData: any): Observable<any> {
    return this.http.post<any>(this.URL + '/upload', formData)
  }

  createFolder(formData: any): Observable<any> {
    return this.http.post<any>(this.URL + '/folder', formData)
  }

  getFiles(userId: number, path: string, page: number, size: number): Observable<any> {
    return this.http.get(this.URL + `/tree/${userId}?path=${path}&page=${page}&size=${size}`)
  }

  renameFile(formData: any): Observable<any> {
    return this.http.put<any>(this.URL + '/file/rename', formData)
  }

  renameFolder(formData: any): Observable<any> {
    return this.http.put<any>(this.URL + '/folder/rename', formData)
  }

  getTotalSize(userId: number): Observable<any> {
    return this.http.get(this.URL + `/total-size/${userId}`)
  }

  downloadFile(path: string): Observable<any> {
    const options = {
      responseType: 'blob' as 'json', // 'blob' pour les fichiers binaires
      params: new HttpParams().set('path', path),
    }
    return this.http.get(this.URL + `/download`, options)
  }

  deleteFile(userId: number, path: string): Observable<any> {
    return this.http.delete(this.URL + `/file/delete?userId=${userId}&path=${path}`)
  }

  deleteFolder(userId: number, path: string): Observable<any> {
    return this.http.delete(this.URL + `/folder/delete?userId=${userId}&path=${path}`)
  }

  getStarredFiles(userId: number, page: number, size: number): Observable<any> {
    return this.http.get(this.URL + `/starred/${userId}?page=${page}&size=${size}`)
  }

  setStarred(id: number): Observable<string> {
    return this.http.post<string>(`${this.URL}/setStarred/${id}`, {});
  }

  softDeleteFile(fileId: number): Observable<any> {
    return this.http.put(this.URL + `/file/softdelete/${fileId}`, {})
  }

  restoreFile(fileId: number): Observable<any> {
    return this.http.put(this.URL + `/file/restore/${fileId}`, {})
  }

  getTrashFiles(userId: number, page: number, size: number): Observable<any> {
    return this.http.get(this.URL + `/tree/deleted/${userId}?page=${page}&size=${size}`)
  }

  softDeleteFolder(userId: number, path: string): Observable<any> {
    return this.http.put(this.URL + `/folder/softdelete/${userId}?path=${path}`, {})
  }

}
