import { Component, inject, ViewChild, type TemplateRef } from '@angular/core'
import {
  FormsModule,
  ReactiveFormsModule,
  UntypedFormBuilder,
  Validators,
  type UntypedFormGroup,
} from '@angular/forms'
import { PageTitleComponent } from '@components/page-title.component'
import { FullCalendarModule } from '@fullcalendar/angular'
import type {
  CalendarOptions,
  EventClickArg,
  EventInput,
} from '@fullcalendar/core/index.js'

import interactionPlugin, {
  DateClickArg,
  Draggable,
} from '@fullcalendar/interaction'
import dayGridPlugin from '@fullcalendar/daygrid'
import timeGridPlugin from '@fullcalendar/timegrid'
import bootstrapPlugin from '@fullcalendar/bootstrap'
import listPlugin from '@fullcalendar/list'
import {
  NgbAlertModule,
  NgbModal,
  NgbModalModule,
  NgbPaginationModule,
  NgbTooltipModule,
} from '@ng-bootstrap/ng-bootstrap'
import { externalEvents, type externalModel } from '@/store/calendar/data'
import { Store } from '@ngrx/store'
import { getEvents } from '@/store/calendar/calendar.selectors'
import {
  addCalendar,
  deleteCalendar,
  fetchCalendar,
  updateCalendar,
} from '@/store/calendar/calendar.actions'
import Swal from 'sweetalert2'
import { User } from '@core/interfaces/User'
import { CommonModule, DatePipe, NgIf } from '@angular/common'
import { formatTypeAppointment } from '@core/helper/change-casing'
import { Router } from '@angular/router'

export type CalendarEvent = {
  id: string
  title: string
  start: Date | null
  end?: Date | null
  allDay?: boolean
  classNames?: string[]
}

type UpdateEventType = {
  event: CalendarEvent
}

@Component({
  selector: 'calendar',
  standalone: true,
  imports: [
    PageTitleComponent,
    FullCalendarModule,
    FormsModule,
    ReactiveFormsModule,
    DatePipe,
    NgIf,
    NgbAlertModule,
    CommonModule,
    NgbModalModule,
    NgbTooltipModule,
    NgbPaginationModule,
  ],
  templateUrl: './calendar.component.html',
  styles: ``,
})
export class CalendarComponent {
  calendarEvents!: EventInput[]
  formData!: UntypedFormGroup
  externalEvents!: externalModel[]
  editEvent: CalendarEvent | null = null
  isEditMode = false
  currentDate!: Date

  user!: User

  private store = inject(Store)
  private modalService = inject(NgbModal)
  private formBuilder = inject(UntypedFormBuilder)
  private router = inject(Router)

  @ViewChild('modalShow') modalShow!: TemplateRef<HTMLElement | HTMLElement[]>

  ngOnInit() {
    this.user = JSON.parse(localStorage.getItem('user') || '{}')

    this.store.dispatch(fetchCalendar({ id: this.user?.id! }))
    this.store.select(getEvents).subscribe((data) => {
      this.calendarEvents = data
    })

    this.externalEvents = externalEvents

    // Validation
    // this.formData = this.formBuilder.group({
    //   title: ['', [Validators.required]],
    //   className: ['bg-primary', [Validators.required]],
    // })
  }

  ngAfterViewInit() {
    setTimeout(() => {
      this.initializeDraggable()
    }, 500)
  }

  private initializeDraggable() {
    const externalEventContainerEl = document.getElementById('external-events')

    if (externalEventContainerEl) {
      new Draggable(externalEventContainerEl, {
        itemSelector: '.external-event',
        eventData: (eventEl) => ({
          id: Math.floor(Math.random() * 11000),
          title: eventEl.innerText,
          allDay: true,
          start: new Date(),
          className: eventEl.getAttribute('id'),
        }),
      })
    }
  }

  isOnAppointmentPage(): boolean {
    return this.router.url.includes('/apps/calendar')
  }

  private _calendarOptions: CalendarOptions = {
    plugins: [
      dayGridPlugin,
      listPlugin,
      interactionPlugin,
      timeGridPlugin,
      bootstrapPlugin,
    ],
    headerToolbar: {
      right: 'dayGridMonth,timeGridWeek,timeGridDay,listMonth',
      center: 'title',
      left: 'prev,next today',
    },
    bootstrapFontAwesome: false,
    buttonText: {
      today: 'Today',
      month: 'Month',
      week: 'Week',
      day: 'Day',
      list: 'List',
      prev: 'Prev',
      next: 'Next',
    },
    themeSystem: 'bootstrap',
    initialView: 'dayGridMonth',
    initialEvents: this.calendarEvents,
    height: window.innerHeight - 200,
    eventClick: this.handleEventClick.bind(this),
    editable: true,
    // droppable: true,
    // selectable: true,
    // eventReceive: (info) => this.updateEvent(info),
  }

  public get calendarOptions(): CalendarOptions {
    return this._calendarOptions
  }

  public set calendarOptions(value: CalendarOptions) {
    this._calendarOptions = value
  }

  openModal(events: DateClickArg) {
    this.currentDate = events.date
    this.modalService.open(this.modalShow, { centered: true })
  }

  // Handle Edit Event
  appointment: CalendarEvent | null = null
  handleEventClick(clickInfo: EventClickArg) {
    this.appointment = clickInfo.event.extendedProps['calendar']
    this.modalService.open(this.modalShow, {
      centered: true,
    })
  }

  _formatTypeAppointment(type: string): string {
    return formatTypeAppointment(type)
  }

  // saveEvent() {
  //   if (this.isEditMode == true) {
  //     const newEvent = {
  //       ...this.formData.value,
  //       id: this.editEvent?.id,
  //       start: this.editEvent?.start,
  //       end: this.editEvent?.end ? this.editEvent?.end : this.editEvent?.start,
  //     }
  //     this.store.dispatch(updateCalendar({ events: newEvent }))
  //   } else {
  //     const newEvent = {
  //       id: (this.calendarEvents.length + 1).toString(),
  //       ...this.formData.value,
  //       start: this.currentDate,
  //     }
  //     this.store.dispatch(addCalendar({ events: newEvent }))
  //   }
  //   this.formData.reset()
  //   this.modalService.dismissAll()
  //   this.isEditMode = false
  // }

  // Create New Event
  // createEvent() {
  //   this.currentDate = new Date();
  //   this.modalService.open(this.modalShow, { centered: false });
  // }

  // Delete Event
  // deleteEvent() {
  //   this.store.dispatch(
  //     deleteCalendar({ id: this.editEvent?.id ? this.editEvent?.id : '' }),
  //   );
  //   Swal.fire({
  //     position: 'center',
  //     icon: 'success',
  //     title: 'Event has been deleted',
  //     showConfirmButton: false,
  //     timer: 1000,
  //   });
  //   this.modalService.dismissAll();
  //   this.isEditMode = false;
  //   this.formData.reset();
  // }

  // updateEvent({ info }: { info: UpdateEventType }) {
  //   var newEvent = {
  //     id: info.event.id,
  //     title: info.event.title,
  //     start: info.event.start!,
  //     allDay: info.event.allDay,
  //     className: info.event.classNames,
  //   }
  //   this.store.dispatch(addCalendar({ events: newEvent }))
  // }
}
