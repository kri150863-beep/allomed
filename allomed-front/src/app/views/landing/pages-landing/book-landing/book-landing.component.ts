import { NgIf, CommonModule, NgFor, NgClass } from '@angular/common'
import { Component, inject, TemplateRef } from '@angular/core'
import {
  FormsModule,
  ReactiveFormsModule,
  UntypedFormBuilder,
  UntypedFormGroup,
  Validators,
} from '@angular/forms'

import { ActivatedRoute, Router, RouterLink } from '@angular/router'
import { Appointment } from '@core/interfaces/Appointment'
import { Availability } from '@core/interfaces/Availability'
import { CalendarDay, Slotavailability } from '@core/interfaces/Landing'
import { Location } from '@core/interfaces/Location'
import { convertDoctorToUser, Doctor, DoctorDocument, User } from '@core/interfaces/User'
import { OrderByDayPipe } from '@core/pipe/order-by-day.pipe'
import { AppointmentService } from '@core/services/appointment.service'
import { LandingPageService } from '@core/services/landing-page.service'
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
import { DropzoneModule } from 'ngx-dropzone-wrapper'

@Component({
  selector: 'app-book-landing',
  imports: [
    NgIf,
    RouterLink,
    NgFor,
    OrderByDayPipe,
    FormsModule,
    ReactiveFormsModule,
    CommonModule,
    NgbModalModule,
    NgbAlertModule,
    NgClass,

    NgbDropdownModule,
    NgbTooltipModule,
    NgbPaginationModule,
    NgbAccordionModule,
    DropzoneModule,
  ],
  templateUrl: './book-landing.component.html',
  styleUrl: './book-landing.component.scss',
})
export class BookLandingComponent {
  patient!: User
  doctor!: DoctorDocument
  username: string = ''
  selectedConsultation: any | null = null

  ConsultationAvailabilities: any[] = []
  daySelected: any | null = null

  currentDate = new Date()
  weeks: CalendarDay[][] = []
  selectedDate: Date | null = null
  selectedSlot: Slotavailability | null = null
  highlightToday = false

  timeSlots: Slotavailability[] = []
  enabledSlots: Slotavailability[] = [...this.timeSlots]

  show = false
  user!: User

  messageAlert: string = ''
  typeAlert: string = ''
  icon: string = ''
  showAlert: boolean = false

  appointment: Appointment = {} as Appointment
  appointmentForm!: UntypedFormGroup
  submitted: boolean = false

  selectedLocation: Location | null = null
  selectedAvailability!: Availability

  isContinueDisabled: boolean = true
  consentGiven: boolean = false
  loading: boolean = false

  private route = inject(ActivatedRoute)
  private landingService = inject(LandingPageService)
  public fb = inject(UntypedFormBuilder)
  private modalService = inject(NgbModal)
  private appointmentService = inject(AppointmentService)
  private router = inject(Router)

  ngOnInit(): void {
    this.patient = JSON.parse(localStorage.getItem('user') || '{}')

    this.route.paramMap.subscribe((params) => {
      this.username = params.get('username')!
      this.getDoctor(this.username)
    })
    this.timeSlots = this.generateTimeSlots()
    this.appointment = {}
    this.initForm()
  }

  initForm() {
    this.appointmentForm = this.fb.group({
      reason: ['', [Validators.required]],
    })
  }

  getDoctor(username: string) {
    this.landingService.getDoctorDocument(username).subscribe({
      next: async (data: any) => {
        this.doctor = data
        if (this.doctor) {
          this.getConsultationAvailability(this.doctor.id!)
        }
      },

      error: (error) => {
        console.log(error)
      },
    })
  }

  generateTimeSlots(intervalMinutes: number = 30): Slotavailability[] {
    const slots: Slotavailability[] = []
    for (let h = 6; h < 23; h++) {
      for (let m = 0; m < 60; m += intervalMinutes) {
        const hour = h.toString().padStart(2, '0')
        const minute = m.toString().padStart(2, '0')
        slots.push({
          hour: `${hour}:${minute}`,
          availability: undefined,
        })
      }
    }
    return slots
  }

  getConsultationAvailability(id: string) {
    this.landingService.getConsultationAvailability(id).subscribe({
      next: async (data: any) => {
        this.ConsultationAvailabilities = data
      },
      error: (error) => {
        console.log(error)
      },
    })
  }

  toggleConsultation(c: any) {
    this.selectedDate = null
    this.selectedSlot = null
    if (this.selectedConsultation === c) {
      this.selectedConsultation = null
      this.weeks = []
      this.selectedLocation = null
    } else {
      this.selectedConsultation = c
      this.selectedLocation = c.location
    }
    this.generateCalendar(this.selectedConsultation?.days)
  }

  generateCalendar(availability: Record<string, any[]>): void {
    const start = new Date(
      this.currentDate.getFullYear(),
      this.currentDate.getMonth(),
      1
    )
    const end = new Date(
      this.currentDate.getFullYear(),
      this.currentDate.getMonth() + 1,
      0
    )

    let date = new Date(start)
    date.setDate(date.getDate() - ((date.getDay() + 6) % 7))

    const today = new Date()
    today.setHours(0, 0, 0, 0)

    this.weeks = []
    while (date <= end || date.getDay() !== 1) {
      const week: CalendarDay[] = []
      for (let i = 0; i < 7; i++) {
        const dayName = date
          .toLocaleDateString('en-US', { weekday: 'long' })
          .toUpperCase()

        week.push({
          date: new Date(date),
          day: availability ? availability[dayName] : [],
          disabled:
            date.getMonth() !== this.currentDate.getMonth() ||
            (availability && !availability[dayName]) ||
            date <= today, // disable today and all past days
        })

        date.setDate(date.getDate() + 1)
      }
      this.weeks.push(week)
    }
  }

  selectDate(selectDate: any) {
    this.selectedDate = selectDate.date
    this.selectedSlot = null
    this.highlightToday = true
    this.enabledSlots = this.getAllowedSlots(selectDate.day)
    this.isContinueDisabled = true
  }

  selectSlot(slot: Slotavailability) {
    this.selectedSlot = slot
    this.isContinueDisabled = false
    if (slot.availability) {
      this.selectedAvailability = slot.availability
    }
  }

  prevMonth() {
    this.currentDate = new Date(
      this.currentDate.getFullYear(),
      this.currentDate.getMonth() - 1,
      1
    )
    this.enabledSlots = []
    this.highlightToday = false
    this.isContinueDisabled = true
    this.generateCalendar(this.selectedConsultation?.days)
    this.selectedSlot = null
  }

  nextMonth() {
    this.currentDate = new Date(
      this.currentDate.getFullYear(),
      this.currentDate.getMonth() + 1,
      1
    )
    this.enabledSlots = []
    this.highlightToday = false
    this.isContinueDisabled = true
    this.selectedSlot = null
    this.generateCalendar(this.selectedConsultation?.days)
  }

  getAllowedSlots(availabilityHour: any): Slotavailability[] {
    let availability!: Availability

    const appointments: Availability[] = availabilityHour
    const allowed: Slotavailability[] = []

    for (let slot of this.timeSlots) {
      const slotTime = slot.hour + ':00' // convert to HH:mm:ss format

      for (let appt of appointments) {
        availability = {
          id: appt.id,
          typeAppointment: appt.typeAppointment,
          fee: appt.fee,
          currency: appt.currency,
        }

        if (slotTime >= appt.startTime! && slotTime <= appt.endTime!) {
          allowed.push({
            hour: slot.hour,
            availability: availability,
          })
          slot.availability = availability
          break // no need to check other appointments
        }
      }
    }
    return allowed
  }

  cancel() {
    this.selectedDate = null
    this.selectedSlot = null
    this.selectedConsultation = null
    this.isContinueDisabled = false
    this.selectedLocation = null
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

  get formValues() {
    return this.appointmentForm.controls
  }

  openModal(content: TemplateRef<HTMLElement>, options: NgbModalOptions) {
    this.modalService.open(content, options)
  }

  continue() {
    if (!this.isContinueDisabled) {
      const startDate = this.combineDateAndSlot(
        this.selectedDate,
        this.selectedSlot?.hour!
      )

      let endDate = new Date()
      if (startDate) {
        endDate = new Date(startDate.getTime())
        endDate.setMinutes(endDate.getMinutes() + 30)
      }

      this.appointment = {
        startTime: startDate!,
        endTime: endDate!,
        fee: this.selectedAvailability.fee,
        currency: this.selectedAvailability.currency?.symbol,
        typeAppointment: this.selectedAvailability.typeAppointment,
        availabilityId: this.selectedAvailability.id,
        location: this.selectedLocation!,
        applicant: this.patient,
        provider: convertDoctorToUser(this.doctor),
        reasonApplication: '',
      }
    }
  }

  book() {
    this.submitted = true
    if (this.appointmentForm.valid) {
      this.loading = true
      this.appointment.reasonApplication = this.formValues['reason'].value

      this.appointmentService.add(this.appointment).subscribe({
        next: (data) => {
          if (data) {
            this.loading = false
            this.modalService.dismissAll()
            this.successAlert('Appointment added successfully !')
            this.router.navigate(['/appointment/thanks'])
          }
        },
        error: (error) => {
          this.modalService.dismissAll()
          this.dangerAert(error)
        },
      })
    }
  }

  combineDateAndSlot(
    selectedDate: Date | null,
    selectedSlot: string
  ): Date | null {
    if (!selectedDate) {
      return null
    }
    const [hours, minutes] = selectedSlot.split(':').map(Number)
    const combined = new Date(selectedDate)
    combined.setHours(hours, minutes, 0, 0)
    return combined
  }

  isSlotEnabled(slot: Slotavailability): boolean {
    return this.enabledSlots.some((s) => s.hour === slot.hour)
  }

  toggleConsent(event: Event) {
    const input = event.target as HTMLInputElement
    this.consentGiven = input.checked
  }

  init() {
    this.selectedDate = null
    this.selectedSlot = null
    this.selectedConsultation = null
    this.weeks = []
    this.selectedLocation = null
    this.generateCalendar(this.selectedConsultation?.days)
  }

}
