import { Component, inject } from '@angular/core'
import { LandingPageService } from '@core/services/landing-page.service'

@Component({
  selector: 'app-about-landing',
  imports: [],
  templateUrl: './about-landing.component.html',
  styleUrl: './about-landing.component.scss',
})
export class AboutLandingComponent {
  features: any = []
  private landingService = inject(LandingPageService)

  ngOnInit() {
    this.getInfos()
  }

  getInfos() {
    this.landingService.getInfos().subscribe({
      next: async (data: any) => {
        this.features = data
        if (this.features.length > 0) {
          this.features.forEach((feature: any, index: any) => {
            this.startCounter(index, feature.value, 2000)
          })
        }
      },
      error: (error) => console.error(error),
    })
  }

  startCounter(index: number, target: number, duration: number) {
    const frameRate = 60 // 60 updates per second
    const intervalTime = 1000 / frameRate
    const totalFrames = duration / intervalTime
    const increment = target / totalFrames

    let currentFrame = 0

    const interval = setInterval(() => {
      currentFrame++
      this.features[index].current = Math.min(
        Math.ceil(increment * currentFrame),
        target
      )
      if (currentFrame >= totalFrames) {
        clearInterval(interval)
      }
    }, intervalTime)
  }
}
