import { CommonModule, DatePipe, NgIf } from '@angular/common'
import { Component, inject, TemplateRef } from '@angular/core'
import { FormsModule, ReactiveFormsModule } from '@angular/forms'
import { Router, RouterLink } from '@angular/router'
import { pagination } from '@common/constants'
import { APPOINTMENT_TYPE } from '@core/enums/availabilityEnums'
import { formatTypeAppointment } from '@core/helper/change-casing'
import { _appointmentStatus, _appointmentTypes } from '@core/helper/utils'
import { Appointment } from '@core/interfaces/Appointment'
import { User } from '@core/interfaces/User'
import { AppointmentFiltePipe } from '@core/pipe/appointment-filte.pipe'
import { FilterByNamePipe } from '@core/pipe/filter-by-name.pipe'
import { AppointmentService } from '@core/services/appointment.service'
import { AuthenticationService } from '@core/services/auth.service'
import { UploadImageService } from '@core/services/upload-image.service'
import {
  NgbAlertModule,
  NgbDropdownModule,
  NgbModal,
  NgbModalModule,
  NgbModalOptions,
  NgbPaginationModule,
  NgbTooltipModule,
} from '@ng-bootstrap/ng-bootstrap'
import {
  catchError,
  combineLatest,
  forkJoin,
  from,
  map,
  Observable,
  of,
  switchMap,
} from 'rxjs'

@Component({
  selector: 'app-doctor-appointments',
  imports: [
    NgbDropdownModule,
    DatePipe,
    NgIf,
    FormsModule,
    ReactiveFormsModule,
    CommonModule,
    NgbModalModule,
    NgbTooltipModule,
    NgbAlertModule,
    NgbPaginationModule,
    AppointmentFiltePipe,
    FilterByNamePipe,
    RouterLink,
  ],
  templateUrl: './doctor-appointments.component.html',
  styleUrl: './doctor-appointments.component.scss',
})
export class DoctorAppointmentsComponent {
  appointments: Appointment[] = []
  appoitmentStats: any[] = []

  user!: User
  _role: string = ''

  messageAlert: string = ''
  typeAlert: string = ''
  icon: string = ''
  showAlert: boolean = false

  statusMessage: string = ''
  reason: string = ''

  appFilter: string = ''
  appStatus: string = ''
  searchText: string = ''

  appointmentTypes = _appointmentTypes()
  appointmentStatus = _appointmentStatus()

  page = pagination.page
  pageSize = pagination.pageSize
  collectionSize = pagination.collectionSize
  totalPages: number = 0

  private modalService = inject(NgbModal)
  private uploadImageService = inject(UploadImageService)
  private authService = inject(AuthenticationService)
  private appointmentService = inject(AppointmentService)
  public router = inject(Router)

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user') || 'null')
    this.getAppointments()
    this._role = this.authService.getRole()!
  }

  getAppointments() {
    this.appointmentService
      .getAppointments(this.user.id!, this.page - 1, this.pageSize)
      .subscribe({
        next: (data) => {
          this.appointments = data.content
          const rawAppointments = data.content
          // Save pagination metadata
          this.page = data.number + 1 // Convert back to 1-based for UI
          this.pageSize = data.size
          this.collectionSize = data.totalElements
          this.totalPages = data.totalPages

          for (let appointment of rawAppointments) {
            appointment.applicantOrProvider =
              this.applicantOrProvider(appointment)
          }
          const imgApplicant = this.appointments.map((medical) =>
            this.getProfilePicture(medical.applicant?.id!).pipe(
              map((imageUrl) => ({
                ...medical,
                applicant: {
                  ...medical.applicant,
                  img: imageUrl || 'assets/images/users/doctors/dr-one.jpg',
                },
              }))
            )
          )
          const imgProvider = this.appointments.map((medical) =>
            this.getProfilePicture(medical.provider?.id!).pipe(
              map((imageUrl) => ({
                ...medical,
                provider: {
                  ...medical.provider,
                  img: imageUrl || 'assets/images/users/doctors/dr-one.jpg',
                },
              }))
            )
          )
          // Execute both requests in parallel for each appointment
          const combinedRequests = this.appointments.map((medical, index) =>
            combineLatest([imgApplicant[index], imgProvider[index]]).pipe(
              map(([updatedApplicant, updatedProvider]) => ({
                ...updatedApplicant, // Contains the applicant with the image
                provider: updatedProvider.provider, // Update only the provider
              }))
            )
          )
          // Wait for all parallel calls to complete
          forkJoin(combinedRequests).subscribe((updatedAppointments) => {
            this.appointments = updatedAppointments
          })
          this.appoitmentStats = this.appointmentStatData(this.appointments)
        },
        error: (error) => {
          console.log(error)
        },
      })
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

  appointmentStatData(data: Appointment[]): any[] {
    return [
      {
        title: 'Total Appointment',
        value: this.totalAppointments(data),
        icon: 'ti ti-calendar-week',
        desc: 'Total Appointment',
        color: 'info',
      },
      {
        title: 'Appointment Pending',
        value: this.totalPendingAppointments(data),
        icon: 'ti ti-calendar-week',
        desc: 'Total Pending',
        color: 'warning',
      },
      {
        title: 'Appointment Accepted',
        value: this.totalAcceptedAppointments(data),
        icon: 'ti ti-stethoscope',
        desc: 'Total Accepted or Progress',
        color: 'success',
      },
      {
        title: 'Appointment Complete',
        value: this.totalCompleteAppointments(data),
        icon: 'ti ti-file-check',
        desc: 'Total Complete',
        color: 'primary',
      },
      {
        title: 'Rejected or Canceled',
        value: this.totalRejectedAppointments(data),
        icon: 'ti ti-users',
        desc: 'Total Rejected or Canceled',
        color: 'danger',
      },
    ]
  }

  setStatus(appointment: Appointment, status: string) {
    appointment.statusAppointment = status
    if (status === 'CANCELED') {
      appointment.reasonCancellation = this.reason
    }
    if (status === 'REJECTED') {
      appointment.reasonRejection = this.reason
    }
    this.appointmentService.editStatus(appointment).subscribe({
      next: (data) => {
        this.successAlert(data.message)
        this.getAppointments()
        this.modalService.dismissAll()
      },
      error: (error) => {
        console.log(error)
        this.modalService.dismissAll()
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

  openModal(
    content: TemplateRef<HTMLElement>,
    options: NgbModalOptions,
    status: string
  ) {
    this.statusMessage = status
    this.modalService.open(content, options)
  }

  applicantOrProvider(appointment: Appointment): string {
    if (appointment.applicant?.id === this.user.id) {
      return 'APPLICANT'
    } else {
      return 'PROVIDER'
    }
  }

  _appoint!: any
  _appointVisibility: { [appointId: string]: boolean } = {}
  show(appoint: any) {
    for (const id in this._appointVisibility) {
      this._appointVisibility[id] = false
    }
    this._appoint = appoint
    this._appointVisibility[appoint.id] = true
  }

  hide(appoint: any) {
    this._appoint = null
    this._appointVisibility[appoint.id] = false
  }

  formatTypeAppointment(type: string): string {
    return formatTypeAppointment(type)
  }

  totalAppointments(app: Appointment[]): number {
    return app.length
  }

  totalAcceptedAppointments(app: Appointment[]): number {
    return app.filter(
      (appointment) =>
        appointment.statusAppointment === 'ACCEPTED' ||
        appointment.statusAppointment === 'PROGRESS'
    ).length
  }

  totalPendingAppointments(app: Appointment[]): number {
    return app.filter(
      (appointment) => appointment.statusAppointment === 'PENDING'
    ).length
  }

  totalRejectedAppointments(app: Appointment[]): number {
    return app.filter(
      (appointment) =>
        appointment.statusAppointment === 'REJECTED' ||
        appointment.statusAppointment === 'CANCELED'
    ).length
  }

  totalCompleteAppointments(app: Appointment[]): number {
    return app.filter(
      (appointment) => appointment.statusAppointment === 'COMPLETED'
    ).length
  }

  isOnAppointmentPage(): boolean {
    return this.router.url.includes('/hospital/appointments')
  }
}
