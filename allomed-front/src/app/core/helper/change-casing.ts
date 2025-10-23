import { APPOINTMENT_TYPE } from '@core/enums/availabilityEnums'

export const snakeToTitleCase = (value: string) => {
  return value
    .split('_')
    .filter((x) => x.length > 0)
    .map((x) => x.charAt(0).toUpperCase() + x.slice(1))
    .join(' ')
}

export const kebabToTitleCase = (value: string) => {
  return value
    .split('-')
    .filter((x) => x.length > 0)
    .map((x) => x.charAt(0).toUpperCase() + x.slice(1))
    .join(' ')
}

export const toSentenceCase = (value: string) => {
  return value.charAt(0).toUpperCase() + value.slice(1)
}

export const formatTypeAppointment = (type: string): string => {
  switch (type) {
    case 'PHYSICAL':
      return APPOINTMENT_TYPE.PHYSICAL
    case 'VIRTUAL':
      return APPOINTMENT_TYPE.VIRTUAL
    case 'PHYSICAL_AND_VIRTUAL':
      return APPOINTMENT_TYPE.PHYSICAL_VIRTUAL
    case 'VISIT':
      return APPOINTMENT_TYPE.VISIT
    default:
      return type
  }
}

export const getClassNames = (statusAppointment: string): string => {
  let className = ''
  switch (statusAppointment) {
    case 'ACCEPTED':
      className = 'bg-success'
      break
    case 'PENDING':
      className = 'bg-warning'
      break
    case 'REJECTED':
    case 'CANCELED':
      className = 'bg-danger'
      break
    case 'PROGRESS':
      className = 'bg-info'
      break
    default:
      className = 'bg-info'
      break
  }
  return className
}
