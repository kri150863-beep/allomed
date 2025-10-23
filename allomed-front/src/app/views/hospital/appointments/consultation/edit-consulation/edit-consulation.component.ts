import { CommonModule } from '@angular/common'
import { Component, CUSTOM_ELEMENTS_SCHEMA, inject } from '@angular/core'
import {
  FormsModule,
  ReactiveFormsModule,
  UntypedFormBuilder,
  UntypedFormGroup,
  Validators,
} from '@angular/forms'
import { ActivatedRoute, Router } from '@angular/router'
import { PageTitleComponent } from '@components/page-title.component'
import { FlatpickrDirective } from '@core/directive/flatpickr.directive'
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
import { DropzoneModule } from 'ngx-dropzone-wrapper'
import { forkJoin } from 'rxjs'
import Swal from 'sweetalert2'

type UploadedFile = {
  name: string
  size: number
  type: string
  dataURL?: string
}

@Component({
  selector: 'app-edit-consulation',
  imports: [
    FormsModule,
    ReactiveFormsModule,
    PageTitleComponent,
    NgbDropdownModule,
    NgbAlertModule,
    NgbTooltipModule,
    CommonModule,
    NgbModalModule,
    NgbPaginationModule,
    FlatpickrDirective,
    DropzoneModule,
  ],
  templateUrl: './edit-consulation.component.html',
  styleUrl: './edit-consulation.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class EditConsulationComponent {
  consultation: Consultation = {}
  user!: User
  appointmentId!: number
  role!: string

  messageAlert: string = ''
  typeAlert: string = ''
  icon: string = ''
  showAlert: boolean = false

  consultationForm!: UntypedFormGroup
  public fb = inject(UntypedFormBuilder)
  loading: boolean = false
  submitted: boolean = false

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

  paymentStatus = [
    {
      key: 'PENDING',
      value: 'PENDING',
    },
    {
      key: 'PAID',
      value: 'PAID',
    },
  ]

  isPatient(role: string): boolean {
    if (role === ROLES_ENUM.PATIENT) {
      return true
    }
    return false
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
          this.getProfilePicture(applicant.fileProfile!)
        }
        this.loadConsultationFiles()
      },
      error: (error) => {
        console.log(error)
      },
    })
  }

  loadConsultationFiles(): void {
    if (!this.consultation?.id) return

    this.fileConsultationService.getFiles(this.consultation.id).subscribe({
      next: (data) => {
        this.consultation.documents = data
        this.consultationForm = this.initForm(this.consultation)
      },
      error: (error) => {
        console.error('Error loading consultation files:', error)
      },
    })
  }

  initForm(consultation: Consultation): UntypedFormGroup {
    const f = this.fb.group({
      allergies: [consultation.allergies],
      appointment: [consultation.appointment],
      consultationSummary: [
        consultation.consultationSummary,
        [Validators.required, Validators.minLength(3)],
      ],
      diagnosis: [
        consultation.diagnosis,
        [Validators.required, Validators.minLength(3)],
      ],
      documents: [consultation.documents],
      medicalHistory: [consultation.medicalHistory],
      medicalPrescription: [
        consultation.medicalPrescription,
        [Validators.required, Validators.minLength(3)],
      ],
      nextAppointmentDate: [consultation.nextAppointmentDate],
      ongoingTreatments: [consultation.ongoingTreatments],
      paymentStatus: [consultation.paymentStatus],
      performedExaminations: [consultation.performedExaminations],
      recommendations: [consultation.recommendations],
      symptoms: [
        consultation.symptoms,
        [Validators.required, Validators.minLength(3)],
      ],
    })
    return f
  }

  get formValues() {
    return this.consultationForm.controls
  }

  update() {
    this.submitted = true
    if (this.consultationForm.valid) {
      this.loading = true
      ;(this.consultation.allergies = this.formValues['allergies'].value),
        // appointment: already set in the form
        // consultationDate: already set in the form
        // createdAt = already set in the form
        // documents = already set in the form
        // id = already set in the form
        (this.consultation.consultationSummary =
          this.formValues['consultationSummary'].value),
        (this.consultation.diagnosis = this.formValues['diagnosis'].value),
        (this.consultation.medicalHistory =
          this.formValues['medicalHistory'].value),
        (this.consultation.medicalPrescription =
          this.formValues['medicalPrescription'].value),
        (this.consultation.nextAppointmentDate = new Date(
          this.formValues['nextAppointmentDate'].value
        )),
        (this.consultation.ongoingTreatments =
          this.formValues['ongoingTreatments'].value),
        (this.consultation.paymentStatus =
          this.formValues['paymentStatus'].value),
        (this.consultation.performedExaminations =
          this.formValues['performedExaminations'].value),
        (this.consultation.symptoms = this.formValues['symptoms'].value),
        (this.consultation.recommendations =
          this.formValues['recommendations'].value),
        (this.consultation.documents = []),
      this.consultationService.edit(this.consultation).subscribe({
        next: (data) => {
          if (data) {
            this.postFiles(this.consultation.id!)
            this.successAlert('edited successfully !')
            this.router.navigate([
              `hospital/appointments/consultation/${this.consultation.appointment?.id}`,
            ])
          }
        },
        error: (error) => {
          this.loading = false
          this.dangerAlert(error)
        },
      })
    }
  }

  imageUrl: string | ArrayBuffer | null = null
  fileProfiles: any[] = []
  getProfilePicture(fileProfiles: any[]) {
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

  successAlert(msg: string = '') {
    this.messageAlert = msg
    this.icon = 'solar:check-read-line-duotone'
    this.typeAlert = 'success'
    this.showAlert = true

    setTimeout(() => {
      this.showAlert = false
    }, 3000)
  }

  dangerAlert(error: string) {
    this.messageAlert = error
    this.typeAlert = 'danger'
    this.icon = 'solar:danger-triangle-bold-duotone'
    this.showAlert = true
    setTimeout(() => {
      this.showAlert = false
    }, 3000)
  }

  cancel() {
    this.router.navigate([
      `hospital/appointments/consultation/${this.consultation.appointment?.id}`,
    ])
  }

  onStatusChange(event: any) {
    const newValue = event.target.value
    this.consultation.paymentStatus = newValue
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

  deleteFile(fileConsultationId: number) {
    Swal.fire({
      title: 'Are you sure?',
      text: "You won't be able to revert this!",
      icon: 'warning',
      showCancelButton: true,
      customClass: {
        confirmButton: 'btn btn-primary me-2 mt-2',
        cancelButton: 'btn btn-danger mt-2',
      },
      confirmButtonText: 'Yes, delete it!',
      buttonsStyling: false,
      showCloseButton: true,
    }).then((result) => {
      if (result.isConfirmed) {
        this.fileConsultationService.deleteFile(fileConsultationId).subscribe({
          next: (data) => {
            this.loadConsultationFiles()
            Swal.fire({
              title: 'Deleted!',
              text: 'File has been deleted.',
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

  // Function to send files to the server
  postFiles(consultationId: number) {

    const formDataArray = this.uploadedFiles.map((file) => {
      const formData = new FormData()
      formData.append('file', file as File)
      formData.append('consultationId', consultationId.toString())
      return this.fileConsultationService.add(formData)
    })

    this.loading = true
    forkJoin(formDataArray).subscribe({
      next: (responses) => {
        this.loading = false
      },
      error: (error) => {
        this.dangerAlert(error)
        this.loading = false
      },
    })
  }

  previewFiles: { file: File; dataURL?: string; isImage: boolean }[] = []
  uploadedFiles: UploadedFile[] = []

  onFilesSelected(event: any): void {
    const files: FileList = event.target.files

    Array.from(files).forEach((file: File) => {
      const isImage = file.type.startsWith('image/')
      this.uploadedFiles.push(file)
      if (isImage) {
        const reader = new FileReader()
        reader.onload = () => {
          this.previewFiles.push({
            file,
            dataURL: reader.result as string,
            isImage: true,
          })
        }
        reader.readAsDataURL(file)
      } else {
        this.previewFiles.push({
          file,
          isImage: false,
        })
      }
    })
  }

  removeFile(index: number): void {
    const fileToRemove = this.previewFiles[index].file
    this.previewFiles.splice(index, 1)

    const uploadedIndex = this.uploadedFiles.findIndex(
      (f) => f === fileToRemove
    )
    if (uploadedIndex !== -1) {
      this.uploadedFiles.splice(uploadedIndex, 1)
    }
  }
}
