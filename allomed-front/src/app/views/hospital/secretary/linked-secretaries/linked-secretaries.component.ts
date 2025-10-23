import { CommonModule, NgIf } from '@angular/common'
import { Component, inject } from '@angular/core'
import { FormsModule, ReactiveFormsModule } from '@angular/forms'
import { Router, RouterLink } from '@angular/router'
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
  selector: 'app-linked-secretaries',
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
  templateUrl: './linked-secretaries.component.html',
  styleUrl: './linked-secretaries.component.scss',
})
export class LinkedSecretariesComponent {
  user!: User
  _role!: String | ''
  secretariesLinked: User[] = []
  secretary!: any
  searchText: string = ''

  page = pagination.page
  pageSize = pagination.pageSize
  collectionSize = pagination.collectionSize
  totalPages: number = 0

  private authService = inject(AuthenticationService)
  private doctorSecretaryService = inject(DoctorSecretaryService)
  private uploadImageService = inject(UploadImageService)

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user') || 'null')
    this._role = this.authService.getRole()!
    this.getActiveLinkSecretaries()
  }

  getActiveLinkSecretaries() {
    this.doctorSecretaryService
      .getActiveLinkSecretaries(this.user.id!, this.page - 1, this.pageSize)
      .subscribe({
        next: (data: any) => {
          this.secretariesLinked = data.content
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
        const profile = fileProfiles.find(
          (file) => file.media === 'PROFILE_PICTURE'
        )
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
