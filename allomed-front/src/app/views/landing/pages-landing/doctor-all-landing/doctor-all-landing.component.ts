import { NgFor, NgIf } from '@angular/common'
import { Component, inject } from '@angular/core'
import { RouterLink } from '@angular/router'
import { pagination } from '@common/constants'
import { DoctorDocument } from '@core/interfaces/User'
import { LandingPageService } from '@core/services/landing-page.service'
import { NgbAccordionModule } from '@ng-bootstrap/ng-bootstrap'
import { FormsModule } from '@angular/forms'

@Component({
  selector: 'app-doctor-all-landing',
  imports: [NgbAccordionModule, NgFor, RouterLink, NgIf, FormsModule],
  templateUrl: './doctor-all-landing.component.html',
  styleUrl: './doctor-all-landing.component.scss',
})
export class DoctorAllLandingComponent {
  query: string = ''
  showOverlay = false

  page = pagination.page
  pageSize = pagination.pageSize
  collectionSize = pagination.collectionSize
  totalPages: number = 0

  doctors: DoctorDocument[] = []

  private landingService = inject(LandingPageService)

  ngOnInit(): void {
    this.getDoctors()
  }

  getDoctors() {
    this.landingService
      .getDoctorsDocument(this.page - 1, this.pageSize)
      .subscribe({
        next: async (data: any) => {
          this.doctors = await this.handleDoctorResponse(data)
        },
        error: (error) => console.error(error),
      })
  }

  searchDoctors() {
    this.landingService
      .searchDoctorsDocument(this.query, this.page - 1, this.pageSize)
      .subscribe({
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
      if (this.query) {
        console.log('in the query');
        console.log(this.query);
        this.searchDoctors()
      } else {
        console.log('in the getDoctors');
        this.getDoctors()
      }
    }
  }

  nextPage() {
    if (this.page < this.totalPages) {
      this.page++
      if (this.query) {
        console.log('in the searchDoctors');
        this.searchDoctors()
      } else {
        console.log('in the getDoctors');
        this.getDoctors()
      }
    }
  }

  private handleDoctorResponse(data: any) {
    const rawDoctors = data.content
    const page = data.page

    // update pagination
    this.page = page.number + 1
    this.pageSize = page.size
    this.collectionSize = page.totalElements
    this.totalPages = page.totalPages

    console.log(data)

    return this.addDoctorImages(rawDoctors)
  }

  private async addDoctorImages(doctors: any[]): Promise<any[]> {
    return Promise.all(
      doctors.map(async (doctor: any) => {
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
  }
}
