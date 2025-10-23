import { environmentDEV } from "../environments/environment.development"

type CurrencyType = '₹' | '$' | '€'

export const currency: CurrencyType = '$'

export const currentYear = new Date().getFullYear()

export const credits = {
  website: 'www.allomed.com/',
  name: 'Bolzano ',
  buyLink: '',
}

export const basePath: string = '/'

export const baseUrl: string = environmentDEV.URL
export const WSUrl: string = environmentDEV.WS
// export const baseUrl: string = environment.URL // Use this for production environment

export const pagination = {
  page: 1,
  pageSize: 8,
  collectionSize: 0,
}
