import { Appointment } from "./Appointment"
import { Document } from "./Document"

export type Consultation = {
  id?: number

  medicalHistory?: string
  allergies?: string
  ongoingTreatments?: string
  consultationDate?: Date
  symptoms?: string
  performedExaminations?: string
  diagnosis?: string
  medicalPrescription?: string
  recommendations?: string
  nextAppointmentDate?: Date
  consultationSummary?: string
  paymentStatus?: string

  documents?: Document[]
  appointment?: Appointment

}
