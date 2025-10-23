import { Currency } from "./Currency"
import { DayI } from "./DayI"
import { Location } from "./Location"

export type Availability = {

  id?: number
  startTime?: string
  endTime?: string
  typeAppointment?: string
  maxAppointment?: number
  fee?: number

  currency?: Currency
  location?: Location
  day?: DayI
}
