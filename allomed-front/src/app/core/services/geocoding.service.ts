import { Injectable } from '@angular/core'

declare var google: any

@Injectable({
  providedIn: 'root',
})
export class GeocodingService {
  private geocoder: any

  constructor() {
    this.geocoder = new google.maps.Geocoder()
  }

  getLatLng(address: string): Promise<{ lat: number; lng: number }> {
    return new Promise((resolve, reject) => {
      this.geocoder.geocode({ address }, (results: any, status: any) => {
        if (status === 'OK' && results[0]) {
          const location = results[0].geometry.location
          resolve({ lat: location.lat(), lng: location.lng() })
        } else {
          reject('Geocoding failed: ' + status)
        }
      })
    })
  }

}
