import { Component, inject, type TemplateRef } from '@angular/core'
import { Expertise, ImageUpload, User } from '@core/interfaces/User'
import { CapitalizeFirstPipe } from '@core/pipe/capitalize-first.pipe'
import { AuthenticationService } from '@core/services/auth.service'
import {
  NgbAlertModule,
  NgbModal,
  NgbModalModule,
  NgbTooltipModule,
  type NgbModalOptions,
} from '@ng-bootstrap/ng-bootstrap'
import { EditBasicInformationComponent } from '../../../components/edit-basic-information/edit-basic-information.component'
import { EditBillingAddressComponent } from '../../../components/edit-billing-address/edit-billing-address.component'
import { ChangePasswordComponent } from '../../../components/change-password/change-password.component'
import {
  FormsModule,
  ReactiveFormsModule,
  UntypedFormBuilder,
  UntypedFormGroup,
  Validators,
} from '@angular/forms'
import { CommonModule, NgClass, NgFor, NgIf } from '@angular/common'
import { UserService } from '@core/services/user.service'
import { ActivatedRoute, Router } from '@angular/router'
import { CheckRouteHelper } from '@core/helper/CheckRouteHelper'
import { UploadImageService } from '@core/services/upload-image.service'

@Component({
  selector: 'profile-card',
  standalone: true,
  imports: [
    CapitalizeFirstPipe,
    EditBasicInformationComponent,
    EditBillingAddressComponent,
    NgFor,
    ChangePasswordComponent,
    FormsModule,
    ReactiveFormsModule,
    NgClass,
    NgIf,
    NgbAlertModule,
    CommonModule,
    NgbModalModule,
    NgbTooltipModule,
  ],
  templateUrl: './profile-card.component.html',
  styleUrl: './profile-card.component.scss',
})
export class ProfileCardComponent {
  user!: User
  role!: string
  expertises!: Expertise[]
  expertise!: Expertise

  show = false

  messageAlert: string = ''
  typeAlert: string = ''
  icon: string = ''
  showAlert: boolean = false

  expertiseForm!: UntypedFormGroup
  loading: boolean = false
  submitted: boolean = false

  public fb = inject(UntypedFormBuilder)
  private modalService = inject(NgbModal)
  private route = inject(ActivatedRoute)
  private checkRoute = inject(CheckRouteHelper)
  private authService = inject(AuthenticationService)
  private userService = inject(UserService)
  private uploadImageService = inject(UploadImageService)

  isRouteValid = false
  userId!: number

  isUploading: boolean = false
  errorMessage: string = ''
  type: string = ''

  ngOnInit(): void {
    this.route.paramMap.subscribe((params) => {
      this.userId = +params.get('id')!
    })

    if (this.userId) {
      this.getUser()
    } else {
      this.role = this.authService.getRole()!
      this.user = JSON.parse(localStorage.getItem('user') || '{}')
      this.getProfilePicture(this.user.fileProfile!)
      this.allExpertise()
    }
    this.isRouteValid = this.checkRoute.isRouteValid

    this.expertiseForm = this.fb.group({
      expertise: ['', [Validators.required]],
      description: [''],
    })
  }

  getUser() {
    this.userService.get(this.userId).subscribe({
      next: (data) => {
        this.user = data
        this.getProfilePicture(this.user.fileProfile!)
        this.role = this.user?.role?.name
        this.allExpertise()
      },
      error: (error) => {
        console.log(error)
      },
    })
  }

  openModal(content: TemplateRef<HTMLElement>, options: NgbModalOptions) {
    if (this.isRouteValid) {
      this.modalService.open(content, options)
    }
  }

  get formValues() {
    return this.expertiseForm.controls
  }

  successAlert(msg: string = 'Image uploaded successfully !') {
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

  allExpertise() {
    this.userService.allExpertise(this.user.id!).subscribe({
      next: (data) => {
        this.expertises = data
      },
      error: (error) => {
        console.log(error)
      },
    })
  }

  save() {
    this.submitted = true
    if (this.expertiseForm.valid) {
      this.loading = true
      this.expertise = {
        name: this.formValues['expertise'].value,
        description: this.formValues['description'].value,
        user: this.user,
      }

      this.userService.addExpertise(this.expertise).subscribe({
        next: (data) => {
          if (data) {
            this.loading = false
            this.submitted = false
            this.modalService.dismissAll()
            this.successAlert()
            this.allExpertise()
            this.expertiseForm.reset()
          }
        },
        error: (error) => {
          this.loading = false
          this.submitted = false
          this.dangerAlert(error)
        },
      })
    }
  }

  deleteExpertise(id: number) {
    this.userService.deleteExpertise(id).subscribe({
      next: (data) => {
        if (data) {
          this.modalService.dismissAll()
          this.successAlert('Expertise deleted successfully !')
          this.allExpertise()
        }
      },
      error: (error) => {
        console.log(error)

        this.dangerAlert(error)
      },
    })
  }

  // Fonction pour ouvrir l’input
  triggerFileInput() {
    if (!this.isRouteValid) {
      return
    }
    const fileInput =
      document.querySelector<HTMLInputElement>('input[type="file"]')
    if (fileInput) {
      fileInput.click()
    }
  }

  // Gérer la sélection de fichier
  onFileSelected(event: any) {
    const file: File = event.target.files[0]
    if (!file) return

    // Vérifier la taille du fichier (2MB max)
    if (file.size > 1 * 1024 * 1024) {
      this.dangerAlert('The image must be less than 1MB.')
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
            this.user.fileProfile = this.fileProfiles;
            this.authService.user = this.user;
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

    if (this.fileProfiles.length !== 0) {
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
