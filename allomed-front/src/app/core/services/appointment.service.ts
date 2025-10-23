import { defaultEvents } from '@/store/calendar/data'
import { HttpClient } from '@angular/common/http'
import { Injectable } from '@angular/core'
import { baseUrl } from '@common/constants'
import { getClassNames } from '@core/helper/change-casing'
import { Appointment } from '@core/interfaces/Appointment'
import { User } from '@core/interfaces/User'
import { EventInput } from '@fullcalendar/core/index.js'
import { catchError, map, Observable, of } from 'rxjs'
import { AuthenticationService } from './auth.service'
import { ROLES_ENUM } from '@core/enums/rolesEnum'

@Injectable({
  providedIn: 'root',
})
export class AppointmentService {
  URL: string = baseUrl + 'appointment'
  user: User = {} as User
  role: string = ''

  constructor(
    private http: HttpClient,
    private authService: AuthenticationService
  ) {}

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user') || 'null')
  }

  getAppointments(
    id: number,
    page: number = 1,
    size: number = 7
  ): Observable<any> {
    return this.http.get<any>(`${this.URL}/all/${id}?page=${page}&size=${size}`)
  }

  getSecretaryAppointments(
    id: number,
    page: number,
    size: number
  ): Observable<any> {
    return this.http.get<any>(
      `${this.URL}/all/secretary/${id}?page=${page}&size=${size}`
    )
  }

  getAppointment(id: number): Observable<Appointment> {
    return this.http.get<Appointment>(this.URL + '/' + id)
  }

  add(appointment: Appointment): Observable<any> {
    return this.http.post<any>(this.URL, appointment)
  }

  delete(id: number): Observable<any> {
    return this.http.delete<any>(this.URL + '/' + id)
  }

  editStatus(appointment: Appointment): Observable<any> {
    return this.http.put<any>(this.URL + '/status', appointment)
  }

  //-----------------------------------|| CALENDAR SERVICE ||-----------------------------------\\
  calendar: EventInput[] = []
  fetchCalendarEvents(id: number): Observable<EventInput[]> {
    this.role = this.authService.getRole()!
    var _url = this.URL + '/all2/' + id
    if (this.role === ROLES_ENUM.SECRETARY) {
      _url = this.URL + '/all2/secretary/' + id
    }

    return this.http.get<any[]>(_url).pipe(
      map((data) =>
        data.map((calendar) => ({
          id: calendar.id,
          title: calendar.reasonApplication,
          start: new Date(calendar.startTime),
          end: new Date(calendar.endTime),
          className: getClassNames(calendar.statusAppointment),
          extendedProps: {
            calendar: {
              ...calendar,
              applicantOrProvider: this.applicantOrProvider(calendar),
            },
          },
        }))
      ),
      catchError((error) => {
        console.error('Error fetching calendar:', error)
        return of([])
      })
    )
  }

  applicantOrProvider(appointment: Appointment): string {
    if (appointment.applicant?.id === this.user.id) {
      return 'APPLICANT'
    } else {
      return 'PROVIDER'
    }
  }

  addCalendarEvents(newData: EventInput): Observable<EventInput[]> {
    let newEvents = [...defaultEvents, newData] // Create a new array by spreading defaultEvents and adding newData
    return of(newEvents)
  }

  updateCalendarEvents(updatedData: EventInput): Observable<EventInput[]> {
    const index = defaultEvents.findIndex((item) => item.id === updatedData.id)
    let updatedEvents = defaultEvents.slice()
    if (index !== -1) {
      updatedEvents[index] = updatedData
    }
    return of(updatedEvents)
  }

  deleteCalendarEvents(id: string): Observable<EventInput[]> {
    return of(defaultEvents.filter((item) => item.id !== id))
  }

}
