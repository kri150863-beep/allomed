import { NgFor, NgIf } from '@angular/common'
import { Component, CUSTOM_ELEMENTS_SCHEMA, inject } from '@angular/core'
import { RouterLink } from '@angular/router'
import { Doctor, DoctorDocument } from '@core/interfaces/User'
import { LandingPageService } from '@core/services/landing-page.service'
@Component({
  selector: 'app-doctor-landing',
  imports: [NgFor, RouterLink, NgIf],
  templateUrl: './doctor-landing.component.html',
  styleUrl: './doctor-landing.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class DoctorLandingComponent {
  bookConsultation(name: string) {
    console.log('the name : ', name)
  }

  doctors: DoctorDocument[] = []

  private landingService = inject(LandingPageService)

  ngOnInit(): void {
    this.getDoctors()
  }

  getDoctors() {
    this.landingService.getDoctorsDocument().subscribe({
      next: async (data: any) => {
        const rawUsers = data.content
        const doctorsWithImages = await Promise.all(
          rawUsers.map(async (doctor: any) => {
            let imgPath = 'assets/img/doctor/default.jpg'

            if (doctor?.fileProfileDocuments?.length > 0) {
              const profilePictures = doctor.fileProfileDocuments.filter(
                (item: any) => item.media === 'PROFILE_PICTURE'
              )
              const profile = profilePictures[profilePictures.length - 1]
              const image = await this.getImageFromPath(profile?.path)
              if (image) imgPath = image
            }
            return { ...doctor, img: imgPath }
          })
        )
        this.doctors = doctorsWithImages
      },

      error: (error) => {
        console.log(error)
      },
    })
  }

  getImageFromPath(path: string): Promise<string | null> {
    return new Promise((resolve, reject) => {
      this.landingService.getFile(path).subscribe({
        next: (data: Blob) => {
          const reader = new FileReader()
          reader.onload = () => resolve(reader.result as string)
          reader.onerror = () => reject(null)
          reader.readAsDataURL(data)
        },
        error: () => reject(null),
      })
    })
  }
}
