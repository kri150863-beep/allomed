import { User } from "./User"

export type Document = {
  id?: number
  name?: string
  type?: string
  fileData?: any
}

export type FileUser = {
  id?: number
  name?: string
  type?: string
  path?: string
  isDirectory?: boolean
  size?: number
  user?: User
}
