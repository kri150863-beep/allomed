import { Router, type Route } from '@angular/router'
import { HomeComponent } from './home/home.component'
import { BookLandingComponent } from './pages-landing/book-landing/book-landing.component'
import { ProfileLandingComponent } from './pages-landing/profile-landing/profile-landing.component'
import { DoctorAllLandingComponent } from './pages-landing/doctor-all-landing/doctor-all-landing.component'
import { PagesLandingComponent } from './pages-landing/pages-landing.component'
import { AboutLandingComponent } from './pages-landing/about-landing/about-landing.component'
import { SpecialityLandingComponent } from './pages-landing/speciality-landing/speciality-landing.component'
import { ContactLandingComponent } from './pages-landing/contact-landing/contact-landing.component'
import { inject } from '@angular/core'
import { AuthenticationService } from '@core/services/auth.service'
import { ThanksComponent } from './pages-landing/thanks/thanks.component'
import { DetailsSpecialityComponent } from './pages-landing/speciality-landing/details-speciality/details-speciality.component'

export const LANDING_ROUTES: Route[] = [
  {
    path: '',
    component: HomeComponent,
  },
  {
    path: '',
    component: PagesLandingComponent,
    children: [
      {
        path: 'doctor',
        component: DoctorAllLandingComponent,
      },
      {
        path: 'book-app/:username',
        component: BookLandingComponent,
        canActivate: [
          (url: any) => {
            const router = inject(Router)
            const authService = inject(AuthenticationService)
            if (!authService.token) {
              return router.createUrlTree(['/auth/login'], {
                queryParams: { returnUrl: url._routerState.url },
              })
            }
            return true
          },
        ],
      },
      {
        path: 'appointment/thanks',
        component: ThanksComponent,
      },
      {
        path: 'profile/:username',
        component: ProfileLandingComponent,
      },
      {
        path: 'about',
        component: AboutLandingComponent,
      },
      {
        path: 'speciality',
        component: SpecialityLandingComponent,
      },
      {
        path: 'speciality/:name',
        component: DetailsSpecialityComponent,
      },
      {
        path: 'contact',
        component: ContactLandingComponent,
      },
    ],
  },
]
