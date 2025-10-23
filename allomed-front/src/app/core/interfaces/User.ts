import { Role } from './Role'

export type User = {
  id?: number
  firstName?: string
  lastName?: string
  gender?: string
  birthdate?: string

  email?: string
  username?: string
  password?: string

  enabled?: boolean
  phone?: string
  bio?: string

  address?: string
  area?: string
  city?: string
  country?: string
  state?: string
  postcode?: string

  createdAt?: string
  updatedAt?: string

  role?: any
  speciality?: any
  fileProfile?: any[]

  token?: string
}

export type Doctor = {
  id?: number
  firstName?: string
  lastName?: string
  gender?: string
  username?: string

  email?: string
  phone?: string
  bio?: string

  address?: string
  area?: string
  city?: string
  country?: string
  state?: string
  postcode?: string

  speciality?: Speciality
  fileProfile?: any[]
}

export type DoctorDocument = {
  id?: string
  originalId?: string
  firstName?: string
  lastName?: string
  gender?: string
  username?: string

  email?: string
  phone?: string
  bio?: string

  address?: string
  area?: string
  city?: string
  country?: string
  state?: string
  postcode?: string

  roleDocument?: Role
  specialityDocument?: Speciality
  fileProfileDocuments?: any[]
}

export type ResetPasswordRequest = {
  token?: string
  password?: string
}

export type Expertise = {
  id?: number
  name?: string
  description?: string
  user?: User
}

export type Educational = {
  id?: number
  title?: string
  awardedBy?: string
  yearCertified?: string
  remark?: string
  user?: User
}

export type Archivement = {
  id?: number
  title?: string
  awardedBy?: string
  yearArchivement?: string
  remark?: string
  user?: User
}

export type Experience = {
  id?: number
  title?: string
  organisation?: string
  img?: string
  fromDate?: string
  tillDate?: string
  remark?: string
  user?: User
}

export type Medical = {
  id?: number
  firstName?: string
  lastName?: string
  gender?: string
  email?: string
  phone?: string
  bio?: string
  address?: string
  area?: string
  city?: string
  country?: string
  state?: string
  postcode?: string
  role?: Role
}

export type ImageUpload = {
  id?: number
  media?: string
  user?: User
  file?: File
}

export type Speciality = {
  id?: number
  name?: string
  description?: string
  displayName?: string
}

export function convertDoctorToUser(doc: DoctorDocument): User {
  if (!doc) return {}

  const user: User = {
    id: doc.originalId ? Number(doc.originalId) : undefined, // or just keep as string if needed
    firstName: doc.firstName,
    lastName: doc.lastName,
    gender: doc.gender,
    username: doc.username,
    email: doc.email,
    phone: doc.phone,
    bio: doc.bio,
    address: doc.address,
    area: doc.area,
    city: doc.city,
    country: doc.country,
    state: doc.state,
    postcode: doc.postcode,
    speciality: doc.specialityDocument,
    role: doc.roleDocument,
  }

  return user
}
