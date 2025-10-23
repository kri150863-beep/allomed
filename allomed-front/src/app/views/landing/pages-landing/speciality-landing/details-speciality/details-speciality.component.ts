import { NgFor } from '@angular/common'
import { Component, inject } from '@angular/core'
import { ActivatedRoute, RouterLink } from '@angular/router'
import { Doctor, Speciality } from '@core/interfaces/User'
import { LandingPageService } from '@core/services/landing-page.service'
import { CommonModule } from '@angular/common'
import { pagination } from '@common/constants'

@Component({
  selector: 'app-details-speciality',
  imports: [CommonModule, NgFor, RouterLink],
  templateUrl: './details-speciality.component.html',
  styleUrl: './details-speciality.component.scss',
})
export class DetailsSpecialityComponent {
  specialityName!: string
  speciality!: Speciality
  doctors: Doctor[] = []

  page = pagination.page
  pageSize = 4
  collectionSize = pagination.collectionSize
  totalPages: number = 0
  defaultImage: number = 1 + Math.floor(Math.random() * 3)

  private route = inject(ActivatedRoute)
  private landingService = inject(LandingPageService)

  ngOnInit(): void {
    this.route.paramMap.subscribe((params) => {
      this.specialityName = params.get('name')!
    })
    this.getSpeciality()
    this.getDoctors()
  }

  getSpeciality() {
    this.landingService.getSpeciality(this.specialityName).subscribe({
      next: (data) => {
        this.speciality = data
      },
      error: (error) => {
        console.log(error)
      },
    })
  }

  getDoctors() {
    this.landingService.getDoctorsBySpecialities(this.specialityName, this.page - 1, this.pageSize).subscribe({
      next: async (data: any) => {
        this.doctors = await this.handleDoctorResponse(data)
      },
      error: (error) => console.error(error),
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

  prevPage() {
    if (this.page > 1) {
      this.page--
      this.getDoctors()
    }
  }

  nextPage() {
    if (this.page < this.totalPages) {
      this.page++
      this.getDoctors()
    }
  }

  private handleDoctorResponse(data: any) {
    const rawUsers = data.content

    // update pagination
    this.page = data.number + 1
    this.pageSize = data.size
    this.collectionSize = data.totalElements
    this.totalPages = data.totalPages

    return this.addDoctorImages(rawUsers)
  }

  private async addDoctorImages(doctors: any[]): Promise<any[]> {
    return Promise.all(
      doctors.map(async (doctor: any) => {
        let imgPath = 'assets/img/doctor/default.jpg'
        if (doctor?.fileProfile?.length > 0) {
          const profilePictures = doctor.fileProfile.filter(
            (item: any) => item.media === 'PROFILE_PICTURE'
          )
          const profile = profilePictures[profilePictures.length - 1]
          const image = await this.getImageFromPath(profile?.path)
          if (image) imgPath = image
        }
        return { ...doctor, img: imgPath }
      })
    )
  }
}
