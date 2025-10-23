import { CommonModule, NgIf } from '@angular/common'
import { Component, CUSTOM_ELEMENTS_SCHEMA, inject } from '@angular/core'
import { FormsModule, ReactiveFormsModule } from '@angular/forms'
import { RouterLink } from '@angular/router'
import { pagination } from '@common/constants'
import { PageTitleComponent } from '@components/page-title.component'
import { User } from '@core/interfaces/User'
import { SearchSecretaryPipe } from '@core/pipe/search-secretary.pipe'
import { SortByIdPipe } from '@core/pipe/sort-by-id.pipe'
import { TruncateWordsPipePipe } from '@core/pipe/truncate-words-pipe.pipe'
import { AuthenticationService } from '@core/services/auth.service'
import { DoctorSecretaryService } from '@core/services/doctor-secretary.service'
import { UploadImageService } from '@core/services/upload-image.service'
import { UserService } from '@core/services/user.service'
import {
  NgbAlertModule,
  NgbDropdownModule,
  NgbModalModule,
  NgbPaginationModule,
  NgbTooltipModule,
} from '@ng-bootstrap/ng-bootstrap'
import { catchError, from, Observable, of, switchMap } from 'rxjs'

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
    TruncateWordsPipePipe,
    RouterLink,
  ],
  templateUrl: './secretaries.component.html',
  styleUrl: './secretaries.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class SecretariesComponent {
  messageAlert: string = ''
  typeAlert: string = ''
  icon: string = ''
  showAlert: boolean = false

  user!: User
  _role!: String | ''
  secretaries: User[] = []
  secretariesLinked: User[] = []
  secretary!: any

  searchText: string = ''
  page = pagination.page
  pageSize = pagination.pageSize
  collectionSize = pagination.collectionSize
  totalPages: number = 0

  private authService = inject(AuthenticationService)
  private userService = inject(UserService)
  private doctorSecretaryService = inject(DoctorSecretaryService)
  private uploadImageService = inject(UploadImageService)

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user') || 'null')
    this.getSecretaries()
    this._role = this.authService.getRole()!
    this.getActiveSecretaries()
  }

  getSecretaries() {
    this.userService.getAllSecretaries(this.page - 1, this.pageSize).subscribe({
      next: (data: any) => {
        this.secretaries = data.content
        this.page = data.number + 1
        this.pageSize = data.size
        this.collectionSize = data.totalElements
        this.totalPages = data.totalPages
      },
      error: (error) => {
        console.log(error)
      },
    })
  }

  LinkSecretary(SecretaryID: number) {
    const doctorID = this.user.id
    this.doctorSecretaryService
      .linkSecretary(doctorID!, SecretaryID)
      .subscribe({
        next: (data) => {
          this.successAlert('Linked successfully')
          this.getSecretaries()
        },
        error: (error) => {
          console.log(error)
        },
      })
  }

  getActiveSecretaries() {
    this.doctorSecretaryService.getActiveSecretaries(this.user.id!).subscribe({
      next: (data) => {
        this.secretariesLinked = data
      },
      error: (error) => {
        console.log(error)
      },
    })
  }

  successAlert(msg: string = '') {
    this.messageAlert = msg
    this.icon = 'solar:check-read-line-duotone'
    this.typeAlert = 'success'
    this.showAlert = true

    setTimeout(() => {
      this.showAlert = false
    }, 3000)
  }

  dangerAert(error: any) {
    this.messageAlert = error
    this.typeAlert = 'danger'
    this.icon = 'solar:danger-triangle-bold-duotone'
    this.showAlert = true
    setTimeout(() => {
      this.showAlert = false
    }, 3000)
  }

  isObjectInArrayById(obj: { id: number }, array: any[]): boolean {
    return array.some((item) => item.id === obj.id)
  }

  show(_secretary: User) {
    this.secretary = _secretary
    this.getProfilePicture(_secretary.id!).subscribe((imageUrl) => {
      this.secretary.img = imageUrl || 'assets/images/users/doctors/dr-one.jpg'
    })
  }

  hide() {
    this.secretary = null
  }

  stars: string = '1.0'
  concatenateWords(...words: string[]): string {
    return words.join(', ').replace(/, ([^,]*)$/, '')
  }

  getProfilePicture(userId: number): Observable<string | null> {
    return this.uploadImageService.getfiles(userId).pipe(
      switchMap((fileProfiles: any[]) => {
        const profilePictures = fileProfiles.filter(
          (item: any) => item.media === 'PROFILE_PICTURE'
        )
        const profile = profilePictures[profilePictures.length - 1]

        if (profile) {
          return from(this.getImageFromPath(profile.path)) // converts Promise to Observable
        }
        return of(null)
      }),
      catchError((err) => {
        console.error(err)
        return of(null) // fallback on error
      })
    )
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
