import { User } from "./User"

export type Location = {
  id?: number
  name?: string
  houseNum?: string
  area?: string
  district?: string
  state?: string
  postCode?: string
  country?: string
  user?: User

  // juste pour le verification:
  days?: any
  _days?: any
}
