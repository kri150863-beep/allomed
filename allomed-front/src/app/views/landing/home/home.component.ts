import { Component, CUSTOM_ELEMENTS_SCHEMA } from '@angular/core'
import { NgbAccordionModule } from '@ng-bootstrap/ng-bootstrap'
import { FooterLandingComponent } from '../partials/footer-landing/footer-landing.component'
import { SliderLandingComponent } from './slider-landing/slider-landing.component'
import { DoctorLandingComponent } from './doctor-landing/doctor-landing.component'
import { HeadComponent } from '../partials/head/head.component'
import { RouterLink } from "@angular/router";

@Component({
  selector: 'app-home',
  imports: [
    SliderLandingComponent,
    HeadComponent,
    FooterLandingComponent,
    NgbAccordionModule,
    DoctorLandingComponent,
    RouterLink
],
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class HomeComponent {}
