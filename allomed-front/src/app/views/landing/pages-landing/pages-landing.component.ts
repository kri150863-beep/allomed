import { Component } from '@angular/core'
import { NavigationEnd, Router, RouterModule } from '@angular/router'
import { NgbAccordionModule } from '@ng-bootstrap/ng-bootstrap'
import { FooterLandingComponent } from '../partials/footer-landing/footer-landing.component'
import { HeadComponent } from '../partials/head/head.component'
import { NgIf } from '@angular/common'

@Component({
  selector: 'app-pages-landing',
  imports: [
    FooterLandingComponent,
    NgbAccordionModule,
    RouterModule,
    HeadComponent,
    NgIf
  ],
  templateUrl: './pages-landing.component.html',
  styleUrl: './pages-landing.component.scss',
})
export class PagesLandingComponent {
  activeRoute: string = ''

  ngOnInit() {
    this.router.events.subscribe((event) => {
      if (event instanceof NavigationEnd && !event.url.includes('#')) {
        this.updateBackgroundImage(event.url)
      }
    })

    // Initial check
    this.updateBackgroundImage(this.router.url)
  }

  constructor(private router: Router) {
    this.router.events.subscribe((event) => {
      if (event instanceof NavigationEnd) {
        this.activeRoute = event.urlAfterRedirects
      }
    })
  }

  content: any = {
    bgImg: '',
    title: '',
    desc: '',
  }

  updateBackgroundImage(url: string) {
    switch (true) {
      case url.includes('/doctor'):
        this.content = {
          bgImg: 'doctor-bg.jpg',
          title: 'Worldwide Medical Experts',
          desc: 'Global specialists at your fingertips...',
        }
        break

      case url.includes('/speciality'):
        this.content = {
          bgImg: 'speciality-bg.jpg',
          title: 'Complete Specialist Access',
          desc: 'One platform for all medical specialties and expert consultations...',
        }
        break

      case url.includes('/contact'):
        this.content = {
          bgImg: 'contact-bg.jpg',
          title: 'Get in Touch',
          desc: 'Connect with our support team for personalized medical assistance...',
        }
        break

      case url.includes('/about'):
        this.content = {
          bgImg: 'about-bg.jpg',
          title: 'Who We Are',
          desc: 'Bridging patients and doctors across the world digitally...',
        }
        break

      case url.includes('/profile'):
        this.content = {
          bgImg: 'profile-bg.jpg',
          title: 'My Profile',
          desc: 'Learn more about your doctor’s experience and expertise...',
        }
        break

      case url.includes('/book-app'):
        this.content = {
          bgImg: 'book-app-bg.jpg',
          title: 'Book Appointment',
          desc: 'Schedule a consultation with your doctor at a convenient time.',
        }
        break

      default:
        this.content = {
          bgImg: 'default-bg.jpg',
          title: 'AlloMed Healthcare',
          desc: 'Your complete telehealth solution...',
        }
    }
  }

  isThanksPage(): boolean {
    return this.router.url === '/appointment/thanks'
  }
}
