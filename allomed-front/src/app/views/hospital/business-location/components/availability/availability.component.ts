import { CommonModule, DatePipe, NgClass, NgIf } from '@angular/common'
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
import { APPOINTMENT_TYPE } from '@core/enums/availabilityEnums'
import { getDayId } from '@core/helper/utils'
import { Availability } from '@core/interfaces/Availability'
import { Currency } from '@core/interfaces/Currency'
import { Location } from '@core/interfaces/Location'
import { AvailabilityService } from '@core/services/availability.service'
import { LocationService } from '@core/services/location.service'
import {
  NgbAlertModule,
  NgbDropdownModule,
  NgbModal,
  NgbModalModule,
  NgbModalOptions,
  NgbTooltipModule,
} from '@ng-bootstrap/ng-bootstrap'
import { provideNgxMask } from 'ngx-mask'
import { Location as Back } from '@angular/common'
import { User } from '@core/interfaces/User'

@Component({
  selector: 'app-availability',
  imports: [
    FormsModule,
    ReactiveFormsModule,
    NgClass,
    NgIf,
    NgbDropdownModule,
    CommonModule,
    NgbModalModule,
    NgbTooltipModule,
    NgbAlertModule,
  ],
  providers: [provideNgxMask(), DatePipe],
  templateUrl: './availability.component.html',
  styleUrl: './availability.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class AvailabilityComponent {
  availability!: Availability
  availabilities!: Availability[]
  day!: string
  locationId!: number
  location!: Location
  currencies: Currency[] = []

  appointmentTypes: any[] = [
    { label: APPOINTMENT_TYPE.PHYSICAL, value: 'PHYSICAL' },
    { label: APPOINTMENT_TYPE.VIRTUAL, value: 'VIRTUAL' },
    { label: APPOINTMENT_TYPE.PHYSICAL_VIRTUAL, value: 'PHYSICAL_AND_VIRTUAL' },
    { label: APPOINTMENT_TYPE.VISIT, value: 'VISIT' },
  ]

  user!: User
  show = false
  messageAlert: string = ''
  typeAlert: string = ''
  icon: string = ''
  showAlert: boolean = false

  availabilityForm!: UntypedFormGroup
  loading: boolean = false
  submitted: boolean = false

  availabilityFormE!: UntypedFormGroup
  loadingE: boolean = false
  submittedE: boolean = false

  public fb = inject(UntypedFormBuilder)
  private route = inject(ActivatedRoute)
  private availabilityService = inject(AvailabilityService)
  private locationService = inject(LocationService)
  private modalService = inject(NgbModal)

  constructor(private datePipe: DatePipe, private _back: Back) {}

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user') || '{}')

    this._currencies()
    this.route.paramMap.subscribe((params) => {
      this.locationId = +params.get('id')!
      this.day = params.get('name')!.toUpperCase()
      this.all()
      this._location()
    })

    this.availabilityForm = this.fb.group({
      startTime: ['', [Validators.required]],
      endTime: ['', [Validators.required]],
      typeAppointment: [this.appointmentTypes[0].value, [Validators.required]],
      maxAppointment: ['', [Validators.required]],
      currency: ['', [Validators.required]],
      fee: ['', [Validators.required]],
    })
  }

  all() {
    this.availabilityService
      .all(this.locationId, getDayId(this.day)!)
      .subscribe({
        next: (data) => {
          this.availabilities = data
        },
        error: (error) => {
          console.log(error)
        },
      })
  }

  convertTo12HourFormat(time24: string): string {
    return this.datePipe.transform(`1970-01-01T${time24}`, 'hh:mm a') || ''
  }

  openModal(content: TemplateRef<HTMLElement>, options: NgbModalOptions) {
    this.modalService.open(content, options)
  }

  _currencies() {
    this.availabilityService.currencies().subscribe({
      next: (data) => {
        this.currencies = Array.isArray(data) ? data : [data]
        if (this.currencies.length > 0) {
          this.formValues['currency'].setValue(this.currencies[0].code)
        }
      },
      error: (err) => console.error('Error loading currencies:', err),
    })
  }

  _location() {
    this.locationService.get(this.locationId).subscribe({
      next: (data) => {
        this.location = data
      },
      error: (error) => {
        console.log(error)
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

  dangerAert(message: any) {
    this.messageAlert = message
    this.typeAlert = 'danger'
    this.icon = 'solar:danger-triangle-bold-duotone'
    this.showAlert = true
    setTimeout(() => {
      this.showAlert = false
    }, 3000)
  }

  delete(id: number) {
    this.availabilityService.delete(id).subscribe({
      next: (data) => {
        if (data) {
          this.successAlert('Availability deleted successfully !')
          this.modalService.dismissAll()
          this.all()
        }
      },
      error: (error) => {
        this.dangerAert(error?.error?.message)
      },
    })
  }

  get formValues() {
    return this.availabilityForm.controls
  }

  get formValuesE() {
    return this.availabilityFormE.controls
  }

  valideTile: boolean = false
  valideTileE: boolean = false
  save() {
    this.submitted = true
    if (
      this.validateTimeRange(
        this.formValues['startTime'].value,
        this.formValues['endTime'].value
      )
    ) {
      this.valideTile = true
      this.submitted = false
    } else {
      this.valideTile = false
      if (this.availabilityForm.valid) {
        this.loading = true
        this.availability = {
          startTime: this.formValues['startTime'].value,
          endTime: this.formValues['endTime'].value,
          typeAppointment: this.formValues['typeAppointment'].value,
          maxAppointment: this.formValues['maxAppointment'].value,
          fee: this.formValues['fee'].value,
          currency: {
            code: this.formValues['currency'].value,
          },
          location: {
            id: this.locationId,
            user: {
              id: this.user?.id,
            },
          },
          day: {
            id: getDayId(this.day)!,
          },
        }

        this.availabilityService.add(this.availability).subscribe({
          next: (data) => {
            if (data) {
              this.loading = false
              this.submitted = false
              this.modalService.dismissAll()
              this.successAlert('Availability added successfully !')
              this.all()
              this.availabilityForm.reset()
            }
          },
          error: (error) => {
            this.loading = false
            this.submitted = false
            this.dangerAert(error)
          },
        })
      }
    }
  }

  _update(availability: Availability) {
    this.availability = availability
    this.availabilityFormE = this.fb.group({
      startTime: [availability.startTime, [Validators.required]],
      endTime: [availability.endTime, [Validators.required]],
      typeAppointment: [availability.typeAppointment, [Validators.required]],
      maxAppointment: [availability.maxAppointment, [Validators.required]],
      currency: [availability.currency?.code, [Validators.required]],
      fee: [availability.fee, [Validators.required]],
    })
  }

  update(id: number) {
    this.submittedE = true
    if (
      this.validateTimeRange(
        this.formValuesE['startTime'].value,
        this.formValuesE['endTime'].value
      )
    ) {
      this.valideTileE = true
      this.submittedE = false
    } else {
      this.valideTileE = false
      if (this.availabilityFormE.valid) {
        this.loadingE = true
        this.availability = {
          startTime: this.formValuesE['startTime'].value,
          endTime: this.formValuesE['endTime'].value,
          typeAppointment: this.formValuesE['typeAppointment'].value,
          maxAppointment: this.formValuesE['maxAppointment'].value,
          fee: this.formValuesE['fee'].value,
          currency: {
            code: this.formValuesE['currency'].value,
          },
          location: {
            id: this.locationId,
          },
          day: {
            id: getDayId(this.day)!,
          },
        }

        this.availability.id = id
        this.availabilityService.edit(this.availability).subscribe({
          next: (data) => {
            if (data) {
              this.loadingE = false
              this.submittedE = false
              this.modalService.dismissAll()
              this.successAlert('Availability updated successfully !')
              this.all()
              this.availabilityFormE.reset()
            }
          },
          error: (error) => {
            this.loadingE = false
            this.submittedE = false
            this.dangerAert(error)
          },
        })
      }
    }
  }

  msg(typeAppoinment: string): string {
    if (typeAppoinment === 'PHYSICAL') {
      return 'only Physical (in-person) appointements'
    }
    if (typeAppoinment === 'VIRTUAL') {
      return ' only Virtual (Chat / Video Chat) appointements'
    }
    if (typeAppoinment === 'PHYSICAL_AND_VIRTUAL') {
      return 'Physical and Virtual appointements'
    }
    if (typeAppoinment === 'VISIT') {
      return "only visit to client's site"
    }
    return ''
  }

  parseTime(timeStr: any) {
    const [hours, minutes] = timeStr.split(':').map(Number)
    return hours * 60 + minutes
  }

  validateTimeRange(startTime: string, endTime: string) {
    if (this.parseTime(startTime) >= this.parseTime(endTime)) {
      return true
    }
    return false
  }

  goBack() {
    this._back.back() // Navigates to the previous page
  }
}
