import { NgFor } from '@angular/common';
import { Component } from '@angular/core';
import { tns } from 'tiny-slider';

@Component({
  selector: 'app-slider-landing',
  imports: [
    NgFor
  ],
  templateUrl: './slider-landing.component.html',
  styleUrl: './slider-landing.component.scss'
})
export class SliderLandingComponent {

  slides = [
      {
        image: '/assets/img/slider/slider-1.jpg',
        title: 'Complete Healthcare Solution',
        description: 'One platform delivering every healthcare service you will ever need...',
        buttonText: 'Learn More',
        buttonLink: '#about',
      },
      {
        image: '/assets/img/slider/slider-2.jpg',
        title: 'Best Doctors and Equipments in Town',
        description: 'Your health deserves the best doctors and latest equipment available...',
        buttonText: 'Make Appointment',
        buttonLink: '#doctor',
      },
      {
        image: '/assets/img/slider/slider-3.jpg',
        title: 'Your Health is Our Top Priority',
        description: 'Putting your health first with dedication, care, and advanced expertise...',
        buttonText: 'Our Services',
        buttonLink: '#services',
      },
    ]

    ngAfterViewInit() {
      this.initSlider()
    }

    private initSlider() {
      if (typeof tns !== 'undefined') {
        tns({
          container: '.slider-active',
          items: 1,
          slideBy: 'page',
          autoplay: true,
          mouseDrag: true,
          gutter: 0,
          nav: true,
          controls: false,
          autoplayButtonOutput: false,
          speed: 500,
        })
      } else {
        console.error('Tiny Slider not loaded!')
      }
    }
}
