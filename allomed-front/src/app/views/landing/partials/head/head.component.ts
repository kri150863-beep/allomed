import { Component, HostListener, inject } from '@angular/core'
import {
  NavigationEnd,
  Router,
  RouterLink,
  RouterModule,
} from '@angular/router'
import { User } from '@core/interfaces/User'
import { AuthenticationService } from '@core/services/auth.service'
import { NgbAccordionModule, NgbDropdownModule } from '@ng-bootstrap/ng-bootstrap'

@Component({
  selector: 'app-head',
  imports: [
    NgbAccordionModule,
    RouterLink,
    RouterModule,
    NgbDropdownModule
  ],
  templateUrl: './head.component.html',
  styleUrl: './head.component.scss',
})
export class HeadComponent {
  isMenuCollapsed = false
  isSticky = false

  lastScrollPosition = 0
  showNavbar = true

  router = inject(Router)
  authService = inject(AuthenticationService)

  checkConnect: boolean = false
  user!: User

  ngOnInit(): void {
    this.checkConnect = this.isConnect()
    this.user = JSON.parse(localStorage.getItem('user') || 'null')
  }

  toggleMenu() {
    this.isMenuCollapsed = !this.isMenuCollapsed
  }

  @HostListener('window:scroll')
  onWindowScroll() {
    const currentScrollPosition =
      window.pageYOffset || document.documentElement.scrollTop
    const scrollDirection =
      currentScrollPosition > this.lastScrollPosition ? 'down' : 'up'

    // 1. Handle navbar stickiness (your existing logic)
    if (currentScrollPosition <= 0) {
      this.isSticky = false
      this.showNavbar = true
    } else if (scrollDirection === 'down' && currentScrollPosition > 100) {
      this.isSticky = true
      this.showNavbar = true
    } else if (scrollDirection === 'up') {
      this.isSticky = true
      this.showNavbar = true
    }
  }

  isConnect() {
    if (!this.authService.token) return false
    return true
  }
}
