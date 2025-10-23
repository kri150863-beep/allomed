import { ViewportScroller } from '@angular/common'
import { Component, HostListener, inject } from '@angular/core'
import { RouterLink } from "@angular/router";

@Component({
  selector: 'app-footer-landing',
  imports: [RouterLink],
  templateUrl: './footer-landing.component.html',
  styleUrl: './footer-landing.component.scss',
})
export class FooterLandingComponent {

  private viewportScroller = inject(ViewportScroller)

  scrollTo(section: string) {
    this.viewportScroller.scrollToAnchor(section)
  }
}
