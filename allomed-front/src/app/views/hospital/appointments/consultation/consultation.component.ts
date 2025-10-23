import { CommonModule } from '@angular/common'
import { Component, CUSTOM_ELEMENTS_SCHEMA, inject } from '@angular/core'
import { FormsModule, ReactiveFormsModule } from '@angular/forms'
import { ActivatedRoute, Router } from '@angular/router'
import { PageTitleComponent } from '@components/page-title.component'
import { ROLES_ENUM } from '@core/enums/rolesEnum'
import { formatTypeAppointment } from '@core/helper/change-casing'
import { getFileIconeByType } from '@core/helper/fileHelper'
import { Consultation } from '@core/interfaces/Consultation'
import { User } from '@core/interfaces/User'
import { AuthenticationService } from '@core/services/auth.service'
import { ConsultationService } from '@core/services/consultation.service'
import { FileConsultationService } from '@core/services/file-consultation.service'
import { UploadImageService } from '@core/services/upload-image.service'
import {
  NgbAlertModule,
  NgbDropdownModule,
  NgbModalModule,
  NgbPaginationModule,
  NgbTooltipModule,
} from '@ng-bootstrap/ng-bootstrap'

@Component({
  selector: 'app-consultation',
  imports: [
    PageTitleComponent,
    NgbDropdownModule,
    NgbAlertModule,
    NgbTooltipModule,
    FormsModule,
    ReactiveFormsModule,
    CommonModule,
    NgbModalModule,
    NgbPaginationModule,
  ],
  templateUrl: './consultation.component.html',
  styleUrl: './consultation.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class ConsultationComponent {
  consultation: Consultation = {}
  user!: User
  appointmentId!: number
  role!: string

  private consultationService = inject(ConsultationService)
  private route = inject(ActivatedRoute)
  private router = inject(Router)
  private uploadImageService = inject(UploadImageService)
  private fileConsultationService = inject(FileConsultationService)
  private authService = inject(AuthenticationService)

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user') || 'null')
    this.role = this.authService.getRole()!
    this.route.paramMap.subscribe((params) => {
      this.appointmentId = Number(params.get('id'))
      this.getContulsation(this.appointmentId)
    })
  }

  goToNewConsultation() {
    this.router.navigate([
      `hospital/appointments/consultation/create/${this.appointmentId}`,
    ])
  }

  getContulsation(id: number) {
    this.consultationService.getByAppointment(id).subscribe({
      next: (data) => {
        this.consultation = data
        const applicant = this.consultation.appointment?.applicant
        if (applicant) {
          this.getProfileePicture(applicant.id!)
        }

        this.fileConsultationService.getFiles(this.consultation.id!).subscribe({
          next: (data) => {
            this.consultation.documents = data
          },
          error: (error) => {
            console.log(error)
          },
        })
      },
      error: (error) => {
        console.log(error)
      },
    })
  }

  imageUrl: string | ArrayBuffer | null = null
  getProfileePicture(userId: number) {
    this.uploadImageService.getfiles(userId).subscribe({
      next: (data) => {
        const fileProfiles = data
        if (fileProfiles.length !== 0) {
          fileProfiles.forEach((file: any) => {
            if (file.media === 'PROFILE_PICTURE') {
              this.getImageFromPath(file.path).then(result => {
                this.imageUrl = result;
              });
            }
          })
        }
      },
      error: (error) => {
        console.log(error)
      },
    })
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

  _formatTypeAppointment(type: string): string {
    return formatTypeAppointment(type)
  }

  _statusPayment(type: string): string {
    switch (type) {
      case 'PAID':
        return 'success'
      case 'CANCELLED':
        return 'danger'
      case 'PENDING':
        return 'warning'
      default:
        return 'warning'
    }
  }

  getMimeType(fileType: string): string {
    const mimeTypes: { [key: string]: string } = {
      pdf: 'application/pdf',
      png: 'image/png',
      jpg: 'image/jpeg',
      jpeg: 'image/jpeg',
      txt: 'text/plain',
      docx: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
    }
    return mimeTypes[fileType] || 'application/octet-stream' // Default MIME type
  }

  getFileIcone(type: string): string {
    return getFileIconeByType(type)
  }

  downloadFile(path: string) {
    this.fileConsultationService.downloadFile(path).subscribe({
      next: (data) => {
        const blob = new Blob([data], { type: data.type })
        const url = window.URL.createObjectURL(blob)
        const a = document.createElement('a')
        a.href = url
        a.download = path.split('/').pop() || 'file'
        a.click()
        window.URL.revokeObjectURL(url)
      },
      error: (error) => {
        console.log(error)
      },
    })
  }
}
