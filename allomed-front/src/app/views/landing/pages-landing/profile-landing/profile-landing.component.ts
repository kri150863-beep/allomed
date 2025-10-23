import { CommonModule, NgFor, NgIf } from '@angular/common'
import { Component, CUSTOM_ELEMENTS_SCHEMA, inject } from '@angular/core'
import { ActivatedRoute, RouterLink } from '@angular/router'
import {
  Archivement,
  Doctor,
  DoctorDocument,
  Educational,
  Experience,
  Expertise,
} from '@core/interfaces/User'
import { LandingPageService } from '@core/services/landing-page.service'

@Component({
  selector: 'app-profile-landing',
  imports: [NgIf, NgFor, RouterLink, CommonModule],
  templateUrl: './profile-landing.component.html',
  styleUrl: './profile-landing.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class ProfileLandingComponent {
  doctor!: DoctorDocument
  username: string = ''

  educationals: Educational[] = []
  expertises: Expertise[] = []
  experiences: Experience[] = []
  achievements: Archivement[] = []
  ConsultationAvailabilities: any[] = []

  private route = inject(ActivatedRoute)
  private landingService = inject(LandingPageService)

  ngOnInit(): void {
    this.route.paramMap.subscribe((params) => {
      this.username = params.get('username')!
      this.getDoctor(this.username)
    })
  }

  getDoctor(username: string) {
    this.landingService.getDoctorDocument(username).subscribe({
      next: async (data: any) => {
        let doctor = data
        let imgPath = 'assets/img/doctor/default.jpg'
        if (doctor?.fileProfileDocuments?.length > 0) {
          const profilePictures = doctor.fileProfileDocuments.filter(
            (item: any) => item.media === 'PROFILE_PICTURE'
          )
          const profile = profilePictures[profilePictures.length - 1]
          const image = await this.getImageFromPath(profile?.path)

          if (image) {
            imgPath = image
          }
        }
        this.doctor = { ...doctor, img: imgPath }

        if (this.doctor) {
          this.getEducationals(this.doctor.id!)
          this.getExpertises(this.doctor.id!)
          this.getExperiences(this.doctor.id!)
          this.getAchievements(this.doctor.id!)
          this.getConsultationAvailability(this.doctor.id!)
        }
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

  getEducationals(id: string) {
    this.landingService.getEducationals(id).subscribe({
      next: async (data: any) => {
        this.educationals = data
      },
      error: (error) => {
        console.log(error)
      },
    })
  }

  getExpertises(id: string) {
    this.landingService.getExpertises(id).subscribe({
      next: async (data: any) => {
        this.expertises = data
      },
      error: (error) => {
        console.log(error)
      },
    })
  }

  getExperiences(id: string) {
    this.landingService.getExperiences(id).subscribe({
      next: async (data: any) => {
        this.experiences = data
      },
      error: (error) => {
        console.log(error)
      },
    })
  }

  getAchievements(id: string) {
    this.landingService.getAchievements(id).subscribe({
      next: async (data: any) => {
        this.achievements = data
      },
      error: (error) => {
        console.log(error)
      },
    })
  }

  getConsultationAvailability(id: string) {
    this.landingService.getConsultationAvailability(id).subscribe({
      next: async (data: any) => {
        this.ConsultationAvailabilities = data
      },
      error: (error) => {
        console.log(error)
      },
    })
  }
}
