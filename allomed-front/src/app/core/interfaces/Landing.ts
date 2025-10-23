import { Availability } from "./Availability";

export type  CalendarDay = {
  date: Date
  day: { startTime: string; endTime: string }[]
  disabled: boolean
}

export type Slotavailability = {
  hour: string,
  availability?: Availability | undefined
}
