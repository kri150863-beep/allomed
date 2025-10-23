import { Location } from './Location'
import { User } from './User'

export type Appointment = {
  id?: number

  fee?: number
  currency?: string
  typeAppointment?: string
  reasonApplication?: string
  reasonCancellation?: string
  reasonRejection?: string
  startTime?: Date
  endTime?: Date
  statusAppointment?: string
  location?: Location

  applicant?: User
  provider?: User
  availabilityId?: number

  applicantOrProvider?: string
}
