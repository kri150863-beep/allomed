import { Injectable } from '@angular/core'
import { HttpClient } from '@angular/common/http'

import { type Observable } from 'rxjs'
import { ResetPasswordRequest, User } from '@core/interfaces/User'
import { jwtDecode } from 'jwt-decode'
import { baseUrl } from '@common/constants'

@Injectable({ providedIn: 'root' })
export class AuthenticationService {

  authURL: string = baseUrl
  _user: User | null = null
  public readonly authSessionKey = '_ALLOMED_AUTH_SESSION_KEY_'

  constructor(private http: HttpClient) {}

  register(user: User): Observable<User> {
    return this.http.post<User>(this.authURL + 'register', user)
  }

  resendCode(email: string): Observable<any> {
    return this.http.get<any>(this.authURL + 'resendCode/' + email)
  }

  validedCode(code: string): Observable<any> {
    return this.http.get<any>(this.authURL + 'verifyEmail/' + code)
  }

  sendResetPasswordEmail(email: string): Observable<any> {
    return this.http.get<any>(this.authURL + 'forgot-password?email=' + email)
  }

  resetPassword(resetPasswordRequest: ResetPasswordRequest): Observable<any> {
    return this.http.post<any>(
      this.authURL + 'reset-password',
      resetPasswordRequest
    )
  }

  login(username: string, password: string): Observable<any> {
    return this.http.post<User>(
      this.authURL + 'login',
      { username, password },
      { observe: 'response' }
    )
  }

  logout(): void {
    this.removeSession()
    this._user = null
  }

  saveSession(token: string): void {
    localStorage.setItem(this.authSessionKey, token)
  }

  saveUser(user: User): void {
    localStorage.setItem('user', JSON.stringify(user))
  }

  removeSession(): void {
    localStorage.removeItem(this.authSessionKey)
    localStorage.removeItem('user')
  }

  get token(): string | null {
    return localStorage.getItem(this.authSessionKey)
  }

  get user(): User | null {
    const userData = localStorage.getItem('user')
    return userData ? JSON.parse(userData) : null
  }

  set user(value: User | null) {
    if (value) {
      localStorage.setItem('user', JSON.stringify(value))
    } else {
      localStorage.removeItem('user')
    }
  }

  getRole(): string | null {
    const token = this.token
    if (!token) return null

    try {
      const decodedToken: any = jwtDecode(token)
      return decodedToken.role || null // Vérifie si le rôle existe
    } catch (error) {
      console.error('Invalid token', error)
      return null
    }
  }

  changePassword(oldP: string, newP: string): Observable<any> {
    return this.http.post<any>(this.authURL + 'change-password', { email: this.user?.email, oldPassword: oldP, newPassword: newP})
  }
}

