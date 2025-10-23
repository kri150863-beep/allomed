import { CommonModule } from '@angular/common'
import { Component, CUSTOM_ELEMENTS_SCHEMA, inject } from '@angular/core'
import {
  FormsModule,
  ReactiveFormsModule,
  UntypedFormBuilder,
  UntypedFormGroup,
  Validators,
} from '@angular/forms'
import { RouterLink } from '@angular/router'
import { PageTitleComponent } from '@components/page-title.component'
import { Medical, Speciality, User } from '@core/interfaces/User'
import { TruncateWordsPipePipe } from '@core/pipe/truncate-words-pipe.pipe'
import { AuthenticationService } from '@core/services/auth.service'
import { SearchMedicalService } from '@core/services/search-medical.service'
import { UploadImageService } from '@core/services/upload-image.service'
import {
  NgbAlertModule,
  NgbDropdownModule,
  NgbModalModule,
  NgbPaginationModule,
  NgbTooltipModule,
} from '@ng-bootstrap/ng-bootstrap'
import {
  catchError,
  forkJoin,
  from,
  map,
  Observable,
  of,
  switchMap,
} from 'rxjs'

@Component({
  selector: 'app-search',
  imports: [
  PageTitleComponent,
    FormsModule,
    ReactiveFormsModule,
    NgbDropdownModule,
    CommonModule,
    NgbModalModule,
    NgbTooltipModule,
    NgbAlertModule,
    TruncateWordsPipePipe,
    NgbPaginationModule,
    RouterLink,
  ],
  templateUrl: './search.component.html',
  styleUrl: './search.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class SearchComponent {

  searchResult: Medical[] = []
  specialities: Speciality[] = []

  searchForm!: UntypedFormGroup
  loading: boolean = false
  submitted: boolean = false

  messageAlert: string = ''
  typeAlert: string = ''
  icon: string = ''
  showAlert: boolean = false
  user!: User
  doctor!: any

  imageUrl: string | ArrayBuffer | null = null

  public fb = inject(UntypedFormBuilder)
  private searchMedical = inject(SearchMedicalService)
  private uploadImageService = inject(UploadImageService)

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user') || '{}')
    this.searchForm = this.fb.group({
      query: ['', [Validators.minLength(3)]],
      location: ['', [Validators.minLength(3)]],
      speciality: [''],
    })
    this.allSpecialies()
  }

  get formValues() {
    return this.searchForm.controls
  }

  allSpecialies() {
    this.searchMedical.allSpecialities().subscribe({
      next: (res: any) => {
        this.specialities = res
        this.specialities.unshift({
          id: 0,
          name: '',
          displayName: '- select -',
        })
      },
      error: (err) => {
        console.log(err)
      },
    })
  }

  search() {
    this.doctor = null
    const searchF = this.searchForm.value
    searchF.userEmail = this.user.email
    const formValues = this.searchForm.value
    const isEmpty =
      !formValues.query && !formValues.location && !formValues.speciality
    if (isEmpty) {
      this.dangerAlert('At least one field is required.')
    } else {
      this.submitted = true
      if (this.searchForm.valid) {
        this.loading = true
        this.searchMedical.searchMedical(this.searchForm.value).subscribe({
          next: (res: any) => {
            this.searchResult = res
            // Create an array of Observables for all users
            const imageRequests = this.searchResult.map((medical) =>
              this.getProfilePicture(medical.id!).pipe(
                map((imageUrl) => ({
                  ...medical,
                  img: imageUrl || 'assets/images/users/doctors/dr-one.jpg',
                }))
              )
            )
            // Execute all requests in parallel
            forkJoin(imageRequests).subscribe((updatedResults) => {
              this.searchResult = updatedResults
            })

            this.loading = false
            this.submitted = false
          },
          error: (err: any) => {
            this.loading = false
            this.submitted = false
            this.dangerAlert(err)
          },
        })
      }
    }
  }

  doctorVisibility: { [doctorId: string]: boolean } = {}
  show(doctor: any) {
    for (const id in this.doctorVisibility) {
      this.doctorVisibility[id] = false
    }
    this.doctor = doctor
    this.getRandomFloat()
    this.doctorVisibility[doctor.id] = true
    this.getProfilePicture(doctor.id).subscribe((imageUrl) => {
      this.doctor.img = imageUrl || 'assets/images/users/doctors/dr-one.jpg'
    })
  }

  hide(doctor: any) {
    this.doctor = null
    this.doctorVisibility[doctor.id] = false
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

  dangerAlert(msg: any) {
    this.messageAlert = msg
    this.typeAlert = 'danger'
    this.icon = 'solar:danger-triangle-bold-duotone'
    this.showAlert = true
    setTimeout(() => {
      this.showAlert = false
    }, 3000)
  }

  concatenateWords(...words: string[]): string {
    return words.join(', ').replace(/, ([^,]*)$/, '')
  }

  getFirstTwoLetters(phrase: string): string {
    if (phrase == null) return ''
    const words = phrase.split(' ')
    if (words.length < 2) return ''
    const firstTwoLetters =
      words[0].charAt(0).toUpperCase() + words[1].charAt(0).toUpperCase()
    return firstTwoLetters
  }

  stars: string = '1.0'
  getRandomFloat(): string {
    this.stars = (Math.random() * (5 - 1) + 1).toFixed(1)
    return this.stars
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
