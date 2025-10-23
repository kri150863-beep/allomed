import { Injectable } from '@angular/core'
import { Router, NavigationEnd } from '@angular/router'
import { BehaviorSubject } from 'rxjs'
import { filter } from 'rxjs/operators'

@Injectable({
  providedIn: 'root',
})
export class CheckRouteHelper {
  private isRouteValidSubject = new BehaviorSubject<boolean>(false)
  isRouteValid$ = this.isRouteValidSubject.asObservable()

  constructor(private router: Router) {
    this.checkRoute()
  }

  private checkRoute() {
    // Initial route check
    this.isRouteValidSubject.next(
      this.router.url === '/hospital/doctors-details' ||
        this.router.url === '/hospital/secretary-details' ||
        this.router.url === '/hospital/patients-details'
    )

    // Listen for route changes
    this.router.events
      .pipe(filter((event) => event instanceof NavigationEnd))
      .subscribe(() => {
        this.isRouteValidSubject.next(
          this.router.url === '/hospital/doctors-details' ||
            this.router.url === '/hospital/secretary-details' ||
            this.router.url === '/hospital/patients-details'
        )
      })
  }

  // Method to get current isRouteValid value
  get isRouteValid(): boolean {
    return this.isRouteValidSubject.value
  }
}
