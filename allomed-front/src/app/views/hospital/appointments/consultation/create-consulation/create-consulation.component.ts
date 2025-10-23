import { CommonModule, NgClass } from '@angular/common'
import { Component, CUSTOM_ELEMENTS_SCHEMA, inject, Input } from '@angular/core'
import {
  FormsModule,
  ReactiveFormsModule,
  UntypedFormBuilder,
  UntypedFormGroup,
  Validators,
} from '@angular/forms'
import { ActivatedRoute, Router, RouterLink } from '@angular/router'
import { PageTitleComponent } from '@components/page-title.component'
import { FlatpickrDirective } from '@core/directive/flatpickr.directive'
import { formatTypeAppointment } from '@core/helper/change-casing'
import { Appointment } from '@core/interfaces/Appointment'
import { Consultation } from '@core/interfaces/Consultation'
import { User } from '@core/interfaces/User'
import { AppointmentService } from '@core/services/appointment.service'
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
import { DropzoneConfigInterface, DropzoneModule } from 'ngx-dropzone-wrapper'
import { provideNgxMask } from 'ngx-mask'
import { forkJoin } from 'rxjs'

type UploadedFile = {
  name: string
  size: number
  type: string
  dataURL?: string
}

@Component({
  selector: 'app-create-consulation',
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
    FlatpickrDirective,
    DropzoneModule,
  ],
  templateUrl: './create-consulation.component.html',
  styleUrl: './create-consulation.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
  providers: [provideNgxMask()],
})
export class CreateConsulationComponent {
  consultation: Consultation = {}
  user!: User
  appointmentId!: number
  appointment!: Appointment

  consultationDate: Date = new Date()

  messageAlert: string = ''
  typeAlert: string = ''
  icon: string = ''
  showAlert: boolean = false

  consultationForm!: UntypedFormGroup
  loading: boolean = false
  submitted: boolean = false
  public fb = inject(UntypedFormBuilder)

  private consultationService = inject(ConsultationService)
  private activeRoute = inject(ActivatedRoute)
  private uploadImageService = inject(UploadImageService)
  private appointmentService = inject(AppointmentService)
  private fileConsultationService = inject(FileConsultationService)
  private router = inject(Router)

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user') || 'null')
    this.activeRoute.paramMap.subscribe((params) => {
      this.appointmentId = Number(params.get('id'))
      this.getAppointment(this.appointmentId)
    })

    this.consultationForm = this.fb.group({
      medicalHistory: [''],
      allergies: [''],
      ongoingTreatments: [''],
      symptoms: ['', [Validators.required]],
      performedExaminations: [''],
      diagnosis: ['', [Validators.required]],
      medicalPrescription: ['', [Validators.required]],
      recommendations: [''],
      nextAppointmentDate: [''],
      consultationSummary: ['', [Validators.required]],
      paymentStatus: ['PENDING'],
    })
  }

  getAppointment(id: number) {
    this.appointmentService.getAppointment(id).subscribe({
      next: (data) => {
        this.appointment = data
        const applicant = this.appointment?.applicant

        if (applicant) {
          this.getProfilePicture(applicant.fileProfile!)
        }
      },
      error: (error) => {
        console.log(error)
      },
    })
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

  get formValues() {
    return this.consultationForm.controls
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
    {
      key: 'CANCELLED',
      value: 'CANCELLED',
    },
  ]

  save() {
    this.submitted = true
    if (this.consultationForm.valid) {
      this.loading = true
      this.consultation = {
        medicalHistory: this.formValues['medicalHistory'].value,
        allergies: this.formValues['allergies'].value,
        ongoingTreatments: this.formValues['ongoingTreatments'].value,
        consultationDate: this.consultationDate,
        symptoms: this.formValues['symptoms'].value,
        performedExaminations: this.formValues['performedExaminations'].value,
        diagnosis: this.formValues['diagnosis'].value,
        medicalPrescription: this.formValues['medicalPrescription'].value,
        recommendations: this.formValues['recommendations'].value,
        nextAppointmentDate: new Date(
          this.formValues['nextAppointmentDate'].value
        ),
        consultationSummary: this.formValues['consultationSummary'].value,
        paymentStatus: this.formValues['paymentStatus'].value,
        appointment: this.appointment,
      }

      this.consultationService.add(this.consultation).subscribe({
        next: (data) => {
          if (data) {
            this.submitted = false
            if (!(this.uploadedFiles.length > 0)) {
              this.successAlert('Archivement added successfully !')
              this.loading = false
              this.router.navigate([
                'hospital/appointments/consultation/',
                this.appointmentId,
              ])
            }

            this.postFiles(this.uploadedFiles, data.id)
          }
        },
        error: (error) => {
          this.loading = false
          this.dangerAlert(error)
        },
      })
    }
  }

  cancel() {
    this.router.navigate([
      '/hospital/appointments/consultation/',
      this.appointmentId,
    ])
  }

  previewFiles: { file: File; dataURL?: string; isImage: boolean }[] = [];
  uploadedFiles: UploadedFile[] = []

  // Function to send files to the server
  postFiles(files: UploadedFile[], consultationId: number) {
    const formDataArray = files.map((file) => {
      const formData = new FormData()
      formData.append('file', file as File)
      formData.append('consultationId', consultationId.toString())
      return this.fileConsultationService.add(formData)
    })

    this.loading = true
    forkJoin(formDataArray).subscribe({
      next: (responses) => {
        this.successAlert('Consultation added successfully !')
        this.loading = false
        this.router.navigate([
          'hospital/appointments/consultation/',
          this.appointmentId,
        ])
      },
      error: (error) => {
        this.dangerAlert(error)
        this.loading = false
      },
    })
  }

  onFilesSelected(event: any): void {
    const files: FileList = event.target.files;

    Array.from(files).forEach((file: File) => {
      const isImage = file.type.startsWith('image/');
      this.uploadedFiles.push(file);

      if (isImage) {
        const reader = new FileReader();
        reader.onload = () => {
          this.previewFiles.push({
            file,
            dataURL: reader.result as string,
            isImage: true,
          });
        };
        reader.readAsDataURL(file);
      } else {
        this.previewFiles.push({
          file,
          isImage: false,
        });
      }
    });
  }

  removeFile(index: number): void {
    const fileToRemove = this.previewFiles[index].file;
    this.previewFiles.splice(index, 1);

    const uploadedIndex = this.uploadedFiles.findIndex(f => f === fileToRemove);
    if (uploadedIndex !== -1) {
      this.uploadedFiles.splice(uploadedIndex, 1);
    }
  }

}
