import { changetheme } from '@/store/layout/layout-action'
import type { LayoutState } from '@/store/layout/layout-reducers'
import { getLayoutColor } from '@/store/layout/layout-selector'
import {
  Component,
  CUSTOM_ELEMENTS_SCHEMA,
  EventEmitter,
  inject,
  Output,
  type OnInit,
  type TemplateRef,
} from '@angular/core'
import { Router, RouterLink } from '@angular/router'
import {
  NgbDropdownModule,
  NgbModal,
  NgbModalModule,
  NgbOffcanvasModule,
} from '@ng-bootstrap/ng-bootstrap'
import { Store } from '@ngrx/store'
import { appData, languages } from './data'
import { SimplebarAngularModule } from 'simplebar-angular'
import { splitArray } from '@core/helper/utils'
import { LogoBoxComponent } from '@components/logo-box.component'
import { currency } from '@common/constants'
import { logout } from '@/store/authentication/authentication.actions'
import { User } from '@core/interfaces/User'
import { AuthenticationService } from '@core/services/auth.service'
import { UploadImageService } from '@core/services/upload-image.service'

@Component({
  selector: 'app-topbar',
  standalone: true,
  imports: [
    NgbOffcanvasModule,
    NgbDropdownModule,
    SimplebarAngularModule,
    NgbModalModule,
    RouterLink,
    LogoBoxComponent,
  ],
  templateUrl: './topbar.component.html',
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
  styles: ``,
})
export class TopbarComponent implements OnInit {
  currency = currency
  imageUrl: string | ArrayBuffer | null = null

  languageList = languages
  appsChunks = splitArray(appData, 3)

  @Output() settingsButtonClicked = new EventEmitter()
  @Output() mobileMenuButtonClicked = new EventEmitter()
  color!: string

  private modalService = inject(NgbModal)
  private router = inject(Router)
  private store = inject(Store)
  private authService = inject(AuthenticationService)
  private uploadImageService = inject(UploadImageService)

  user!: User
  role!: string

  fileProfiles: any[] = []

  open(content: TemplateRef<any>) {
    this.modalService.open(content, { size: 'lg' })
  }

  async ngOnInit(): Promise<void> {
    this.store.select('layout').subscribe((data: LayoutState) => {
      this.color = data.LAYOUT_THEME
    })

    // get user from local storage
    this.user = JSON.parse(localStorage.getItem('user') || '{}')
    this.role = this.authService.getRole()!

    await this.getProfileePicture(this.user.fileProfile!)
  }

  account() {
    switch (this.role) {
      case 'DOCTOR':
        this.router.navigate(['/hospital/doctors-details'])
        break
      case 'SECRETARY':
        this.router.navigate(['/hospital/secretary-details'])
        break
      case 'PATIENT':
        this.router.navigate(['/hospital/patients-details'])
        break
    }
  }

  settingMenu() {
    this.settingsButtonClicked.emit()
  }

  toggleMobileMenu() {
    this.mobileMenuButtonClicked.emit()
  }

  changeTheme() {
    const color = document.documentElement.getAttribute('data-bs-theme')
    if (color == 'light') {
      this.store.dispatch(changetheme({ color: 'dark' }))
    } else {
      this.store.dispatch(changetheme({ color: 'light' }))
    }
    this.store.select(getLayoutColor).subscribe((color) => {
      document.documentElement.setAttribute('data-bs-theme', color)
    })
  }

  logout() {
    this.store.dispatch(logout())
  }

  getProfileePicture(fileProfiles: any[]) {
    this.fileProfiles = fileProfiles!
    if (this.fileProfiles.length !== 0) {
      this.fileProfiles.forEach((file: any) => {
        if (file.media === 'PROFILE_PICTURE') {
          this.getImageFromPath(file.path).then((result) => {
            this.imageUrl = result
          })
        }
      })
    }
  }

  getImageFromPath(path: string): Promise<string | ArrayBuffer | null> {
    return new Promise((resolve, reject) => {
      this.uploadImageService._getFile(path).subscribe({
        next: (data: Blob) => {
          const reader = new FileReader()
          reader.onload = () => {
            resolve(reader.result)
          }
          reader.onerror = (err) => reject(err)
          reader.readAsDataURL(data)
        },
        error: (error) => {
          reject(error)
        },
      })
    })
  }
}
