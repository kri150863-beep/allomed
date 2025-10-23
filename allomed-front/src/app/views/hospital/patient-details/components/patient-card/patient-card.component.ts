import { CommonModule, NgIf } from '@angular/common'
import {
  Component,
  CUSTOM_ELEMENTS_SCHEMA,
  inject,
  TemplateRef,
} from '@angular/core'
import { FormsModule, ReactiveFormsModule } from '@angular/forms'
import { ActivatedRoute } from '@angular/router'
import { CheckRouteHelper } from '@core/helper/CheckRouteHelper'
import { ImageUpload, User } from '@core/interfaces/User'
import { AuthenticationService } from '@core/services/auth.service'
import { UploadImageService } from '@core/services/upload-image.service'
import { UserService } from '@core/services/user.service'
import {
  NgbAlertModule,
  NgbModal,
  NgbModalModule,
  NgbModalOptions,
  NgbTooltipModule,
} from '@ng-bootstrap/ng-bootstrap'
import { ChangePasswordComponent } from '@views/hospital/components/change-password/change-password.component'
import { EditBasicInformationComponent } from '@views/hospital/components/edit-basic-information/edit-basic-information.component'
import { EditBillingAddressComponent } from '@views/hospital/components/edit-billing-address/edit-billing-address.component'

@Component({
  selector: 'patient-card',
  standalone: true,
  imports: [
    EditBasicInformationComponent,
    EditBillingAddressComponent,
    ChangePasswordComponent,
    FormsModule,
    ReactiveFormsModule,
    NgIf,
    CommonModule,
    NgbModalModule,
    NgbTooltipModule,
    NgbAlertModule,
  ],
  templateUrl: './patient-card.component.html',
  styleUrl: './patient-card.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class PatientCardComponent {
  user!: User
  role!: string

  imageUrl: string | ArrayBuffer | null = null
  isUploading: boolean = false

  show = false
  isRouteValid = false
  userID!: number

  messageAlert: string = ''
  typeAlert: string = ''
  icon: string = ''
  showAlert: boolean = false

  private modalService = inject(NgbModal)
  private route = inject(ActivatedRoute)
  private userService = inject(UserService)
  private checkRoute = inject(CheckRouteHelper)
  private authService = inject(AuthenticationService)
  private uploadImageService = inject(UploadImageService)

  ngOnInit(): void {
    this.role = this.authService.getRole()!
    this.route.paramMap.subscribe((params) => {
      this.userID = +params.get('id')!
    })
    if (this.userID) {
      this.getUser()
    } else {
      this.user = JSON.parse(localStorage.getItem('user') || '{}')
    }
    this.getProfilePicture(this.user?.fileProfile!)
    this.isRouteValid = this.checkRoute.isRouteValid
  }

  openModal(content: TemplateRef<HTMLElement>, options: NgbModalOptions) {
    this.modalService.open(content, options)
  }

  getUser() {
    this.userService.get(this.userID).subscribe({
      next: (data) => {
        this.user = data
      },
      error: (error) => {
        console.log(error)
      },
    })
  }

  // Fonction pour ouvrir l’input
  triggerFileInput() {
    const fileInput =
      document.querySelector<HTMLInputElement>('input[type="file"]')
    if (fileInput) {
      fileInput.click()
    }
  }

  successAlert(msg: string = 'Expertise added successfully !') {
    this.messageAlert = msg
    this.icon = 'solar:check-read-line-duotone'
    this.typeAlert = 'success'
    this.showAlert = true

    setTimeout(() => {
      this.showAlert = false
    }, 3000)
  }

  dangerAlert(error: any) {
    this.messageAlert = error?.error?.message
    if (typeof error === 'string') this.messageAlert = error
    this.typeAlert = 'danger'
    this.icon = 'solar:danger-triangle-bold-duotone'
    this.showAlert = true
    setTimeout(() => {
      this.showAlert = false
    }, 3000)
  }

  // Gérer la sélection de fichier
  onFileSelected(event: any) {
    const file: File = event.target.files[0]

    if (!file) return

    // Vérifier la taille du fichier (2MB max)
    if (file.size > 1 * 1024 * 1024) {
      this.dangerAlert("L'image doit être inférieure à 1MB.")
      return
    }

    this.isUploading = true
    const reader = new FileReader()
    reader.onload = (e: any) => {
      this.imageProfile = e.target.result // Mise à jour de l'affichage
    }
    reader.readAsDataURL(file)
    const imageUpload: ImageUpload = {
      media: 'PROFILE_PICTURE',
      file: file,
      user: this.user,
    }
    this.uploadImage(imageUpload)
  }

  // Fonction pour uploader l’image vers le serveur
  uploadImage(image: ImageUpload) {
    const formData = new FormData()
    const userId = image.user?.id
    formData.append('file', image.file as File)
    formData.append('userId', userId?.toString() || '')
    formData.append('media', image.media || '')

    this.uploadImageService.add(formData).subscribe({
      next: (data) => {
        if (data) {
          this.successAlert('Image uploaded successfully !')
          this._getProfilePicture(userId!)
          this.isUploading = false
        }
      },
      error: (error) => {
        this.dangerAlert('Image upload failed !')
        this.isUploading = false
      },
    })
  }

  _getProfilePicture(userId: number) {
    this.uploadImageService.getfiles(userId).subscribe({
      next: (data) => {
        if (data) {
          this.fileProfiles = data
          if (this.user) {
            this.user.fileProfile = this.fileProfiles
            this.authService.user = this.user
          }
        }
      },
      error: (error) => {
        console.log(error)
        this.dangerAlert('Error fetching profile picture !')
      },
    })
  }

  imageProfile: string | ArrayBuffer | null = null
  imageBanner: string | ArrayBuffer | null = null
  fileProfiles: any[] = []
  getProfilePicture(fileProfiles: any[]) {
    this.fileProfiles = fileProfiles!

    if (this.fileProfiles && this.fileProfiles.length > 0) {
      this.fileProfiles.forEach((file: any) => {
        if (file.media === 'PROFILE_PICTURE') {
          this.getImageFromPath(file.path).then((result) => {
            this.imageProfile = result
          })
        } else if (file.media === 'BANNER_PICTURE') {
          this.getImageFromPath(file.path).then((result) => {
            this.imageBanner = result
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
