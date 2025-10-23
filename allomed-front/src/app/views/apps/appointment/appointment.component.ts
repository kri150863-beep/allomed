import { CommonModule, DatePipe, NgClass, NgFor, NgIf } from '@angular/common'
import {
  Component,
  CUSTOM_ELEMENTS_SCHEMA,
  inject,
  TemplateRef,
} from '@angular/core'
import {
  FormsModule,
  ReactiveFormsModule,
  UntypedFormBuilder,
  UntypedFormGroup,
  Validators,
} from '@angular/forms'
import { ActivatedRoute } from '@angular/router'
import { PageTitleComponent } from '@components/page-title.component'
import { Location } from '@core/interfaces/Location'
import { User } from '@core/interfaces/User'
import { CapitalizeFirstPipe } from '@core/pipe/capitalize-first.pipe'
import { KeepOrderPipe } from '@core/pipe/keep-order.pipe'
import { SearchPersonPipe } from '@core/pipe/search-person.pipe'
import { AvailabilityService } from '@core/services/availability.service'
import { LocationService } from '@core/services/location.service'
import {
  NgbAccordionModule,
  NgbAlertModule,
  NgbDropdownModule,
  NgbModal,
  NgbModalModule,
  NgbModalOptions,
  NgbPaginationModule,
  NgbTooltipModule,
} from '@ng-bootstrap/ng-bootstrap'
import { getDayId, getNextDayDate, parseDateTime } from '@core/helper/utils'
import { UserService } from '@core/services/user.service'
import { Appointment } from '@core/interfaces/Appointment'
import { AppointmentService } from '@core/services/appointment.service'
import { formatTypeAppointment } from '@core/helper/change-casing'
import { FlatpickrDirective } from '@core/directive/flatpickr.directive'
import { DropzoneModule } from 'ngx-dropzone-wrapper'

@Component({
  selector: 'app-appointment',
  imports: [
    PageTitleComponent,
    FormsModule,
    ReactiveFormsModule,
    NgbDropdownModule,
    CommonModule,
    NgbModalModule,
    NgbTooltipModule,
    NgbAlertModule,
    NgbPaginationModule,
    NgIf,
    SearchPersonPipe,
    NgbAccordionModule,
    NgClass,
    KeepOrderPipe,
    CapitalizeFirstPipe,
    NgFor,
    DropzoneModule,
  ],
  templateUrl: './appointment.component.html',
  styleUrl: './appointment.component.scss',
  providers: [DatePipe],
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class AppointmentComponent {
  selectedDay: string = ''
  searchText: string = ''
  locations: Location[] = []
  location!: Location

  show = false
  user!: User
  doctorId!: number
  doctor!: User

  messageAlert: string = ''
  typeAlert: string = ''
  icon: string = ''
  showAlert: boolean = false

  _appointment: Appointment = {} as Appointment
  appointmentForm!: UntypedFormGroup
  submitted: boolean = false

  _days!: any
  currentDate: string = ''
  minDate: Date = new Date()

  private modalService = inject(NgbModal)
  private locationService = inject(LocationService)
  private route = inject(ActivatedRoute)
  private availabilityService = inject(AvailabilityService)
  private appointmentService = inject(AppointmentService)
  private userService = inject(UserService)
  private datePipe = inject(DatePipe)
  public fb = inject(UntypedFormBuilder)

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user') || '{}')
    this.route.paramMap.subscribe((params) => {
      this.doctorId = +params.get('id')!
      this.getDoctor(this.doctorId)
      this.all()
    })
    this.appointmentForm = this.fb.group({
      reason: ['', [Validators.required]],
    })
  }

  all() {
    this.locationService.all(this.doctorId!).subscribe({
      next: (data) => {
        this.locations = data
      },
      error: (error) => {
        console.log(error)
      },
    })
  }

  getDoctor(doctorId: number) {
    this.userService.get(doctorId).subscribe({
      next: (data) => {
        this.doctor = data
      },
      error: (error) => {
        console.log(error)
      },
    })
  }

  showLocation(location: Location) {
    this.location = location
    this._days = []
    this.show = true

    for (const [day, value] of Object.entries(location.days)) {
      if (value) {
        if (location.id && getDayId(day)) {
          this.availabilityService
            .all(this.location.id!, getDayId(day))
            .subscribe({
              next: (data) => {
                this._days.push([day, data])
              },
              error: (error) => {
                console.log(error)
                return null
              },
            })
        }
      }
    }
    this.location._days = this._days
  }

  _getNextDayDate(day: string): string {
    return getNextDayDate(day)
  }

  close() {
    this.location = null!
    this.show = false
  }

  convertTo12HourFormat(time24: string): string {
    return this.datePipe.transform(`1970-01-01T${time24}`, 'hh:mm a') || ''
  }

  openModal(
    content: TemplateRef<HTMLElement>,
    options: NgbModalOptions,
    date: string
  ) {
    this.currentDate = date
    this.modalService.open(content, options)
  }

  get formValues() {
    return this.appointmentForm.controls
  }

  book(appointment: any, date: string) {
    this.submitted = true
    if (this.appointmentForm.valid) {
      this._appointment = {
        startTime: parseDateTime(date, appointment.startTime),
        endTime: parseDateTime(date, appointment.endTime),
        fee: appointment.fee,
        currency: appointment.currency.symbol,
        location: appointment.location,
        typeAppointment: appointment.typeAppointment,
        reasonApplication: this.formValues['reason'].value,
        applicant: this.user,
        provider: this.doctor,
        availabilityId: appointment.id,
      }

      this.appointmentService.add(this._appointment).subscribe({
        next: (data) => {
          if (data) {
            this.modalService.dismissAll()
            this.successAlert('Appointment added successfully !')
          }
        },
        error: (error) => {
          this.modalService.dismissAll()
          this.dangerAert(error)
        },
      })
    }
  }

  getNextWeekDate(dateString: string) {
    const inputDate = new Date(dateString)
    inputDate.setDate(inputDate.getDate() + 7)
    this.currentDate = inputDate.toLocaleDateString('en-GB', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
    })
  }

  getPreviousWeekDate(dateString: string) {
    const inputDate = new Date(dateString)
    inputDate.setDate(inputDate.getDate() - 7)
    this.currentDate = inputDate.toLocaleDateString('en-GB', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
    })
  }

  isPrevDisabled(): boolean {
    const previousDate = new Date(this.currentDate)
    previousDate.setDate(previousDate.getDate() - 7)
    return previousDate < this.minDate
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

  dangerAert(error: string) {
    this.messageAlert = error
    this.typeAlert = 'danger'
    this.icon = 'solar:danger-triangle-bold-duotone'
    this.showAlert = true
    setTimeout(() => {
      this.showAlert = false
    }, 3000)
  }

  formatTypeAppointment(type: string): string {
    return formatTypeAppointment(type)
  }
}
