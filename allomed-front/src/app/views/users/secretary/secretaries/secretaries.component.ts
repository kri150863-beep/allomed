import { CommonModule, NgIf } from '@angular/common'
import { Component, inject } from '@angular/core'
import { FormsModule, ReactiveFormsModule } from '@angular/forms'
import { Router } from '@angular/router'
import { pagination } from '@common/constants'
import { PageTitleComponent } from '@components/page-title.component'
import { User } from '@core/interfaces/User'
import { SearchSecretaryPipe } from '@core/pipe/search-secretary.pipe'
import { SortByIdPipe } from '@core/pipe/sort-by-id.pipe'
import { AuthenticationService } from '@core/services/auth.service'
import { UploadImageService } from '@core/services/upload-image.service'
import { UserService } from '@core/services/user.service'
import {
  NgbAlertModule,
  NgbDropdownModule,
  NgbModalModule,
  NgbPaginationModule,
  NgbTooltipModule,
} from '@ng-bootstrap/ng-bootstrap'
import Swal from 'sweetalert2'

@Component({
  selector: 'app-secretaries',
  imports: [
    PageTitleComponent,
    NgbDropdownModule,
    NgIf,
    FormsModule,
    ReactiveFormsModule,
    CommonModule,
    NgbModalModule,
    NgbTooltipModule,
    NgbAlertModule,
    NgbPaginationModule,
    SearchSecretaryPipe,
    SortByIdPipe,
  ],
  templateUrl: './secretaries.component.html',
  styleUrl: './secretaries.component.scss',
})
export class SecretariesComponent {
  messageAlert: string = ''
  typeAlert: string = ''
  icon: string = ''
  showAlert: boolean = false

  user!: User
  _role!: String | ''
  secretaries: any[] = []
  searchText: string = ''

  page = pagination.page
  pageSize = pagination.pageSize
  collectionSize = pagination.collectionSize
  totalPages: number = 0

  private router = inject(Router)
  private userService = inject(UserService)
  private authService = inject(AuthenticationService)
  private uploadImageService = inject(UploadImageService)

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user') || 'null')
    this.getSecretaries()
    this._role = this.authService.getRole()!
  }

  getSecretaries() {
    this.userService.getAllSecretaries(this.page - 1, this.pageSize).subscribe({
      next: async (data: any) => {

        const rawUsers = data.content
        // Save pagination metadata
        this.page = data.number + 1 // Convert back to 1-based for UI
        this.pageSize = data.size
        this.collectionSize = data.totalElements
        this.totalPages = data.totalPages

        const secretariesWithImages = await Promise.all(
          rawUsers.map(async (secretary: any) => {

            let imgPath = 'assets/images/users/doctors/dr-one.jpg'

            if (secretary?.fileProfile?.length > 0) {
              const profilePictures = secretary.fileProfile.filter(
                (item: any) => item.media === 'PROFILE_PICTURE'
              )
              const profile = profilePictures[profilePictures.length - 1]
              const image = await this.getImageFromPath(profile.path)
              if (image) imgPath = image
            }
            return { ...secretary, img: imgPath }
          })
        )

        this.secretaries = secretariesWithImages
      },
      error: (error) => {
        console.log(error)
      },
    })
  }

  showSecretaryProfile(secretaryID: number) {
    this.router.navigate(['/hospital/secretary-details', secretaryID])
  }

  anabledDesabled(secretaryID: number, enabled: boolean) {
    let message = !enabled ? 'Enabled' : 'Disabled'
    let message2 = enabled ? "You won't be able to revert this!" : ''
    Swal.fire({
      title: 'Are you sure?',
      text: message2,
      icon: 'warning',
      showCancelButton: true,
      customClass: {
        confirmButton: 'btn btn-primary me-2 mt-2',
        cancelButton: 'btn btn-danger mt-2',
      },
      confirmButtonText: 'Yes, ' + message + ' it!',
      buttonsStyling: false,
      showCloseButton: true,
    }).then((result) => {
      if (result.isConfirmed) {
        this.userService.toggleUserEnabled(secretaryID).subscribe({
          next: (data) => {
            this.getSecretaries()
            Swal.fire({
              title: message + '!',
              text: 'Your file has been ' + message + '.',
              icon: 'success',
              customClass: {
                confirmButton: 'btn btn-primary mt-2',
              },
              buttonsStyling: false,
            })
          },
          error: (error) => {
            console.log(error)
          },
        })
      }
    })
  }

  getImageFromPath(path: string): Promise<string | null> {
    return new Promise((resolve, reject) => {
      this.uploadImageService._getFile(path).subscribe({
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
