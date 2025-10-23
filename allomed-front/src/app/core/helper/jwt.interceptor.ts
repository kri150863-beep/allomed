import {
  HttpErrorResponse,
  HttpEvent,
  HttpHandler,
  HttpInterceptor,
  HttpRequest,
} from '@angular/common/http'
import { inject, Injectable } from '@angular/core'
import { Router } from '@angular/router'
import { AuthenticationService } from '@core/services/auth.service'
import { catchError, Observable, throwError } from 'rxjs'

@Injectable()
export class JwtInterceptor implements HttpInterceptor {

  constructor(
    private authenticationService: AuthenticationService,
    private router: Router
  ) {}

  intercept(
    request: HttpRequest<Request>,
    next: HttpHandler
  ): Observable<HttpEvent<Event>> {
    const authenticationService = inject(AuthenticationService)
    const token = authenticationService.token
    if (token) {
      request = request.clone({
        setHeaders: {
          Authorization: `Bearer ${token}`,
        },
      })
    }

    // return next.handle(request)
    return next.handle(request).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status === 401 && error.error?.error === 'Token Expired') {
          // Déconnecter l'utilisateur
          this.authenticationService.logout()
          this.router.navigate(['/login']) // Rediriger vers la page de connexion
        }
        return throwError(() => error)
      })
    )
  }
}
