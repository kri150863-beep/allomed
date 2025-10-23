import { CommonModule, NgClass, NgFor, NgIf } from '@angular/common'
import {
  Component,
  CUSTOM_ELEMENTS_SCHEMA,
  inject,
  OnInit,
  TemplateRef,
} from '@angular/core'
import {
  FormsModule,
  ReactiveFormsModule,
  UntypedFormBuilder,
  UntypedFormGroup,
  Validators,
} from '@angular/forms'
import { RouterLink } from '@angular/router'
import { Country } from '@core/interfaces/Country'
import { Location } from '@core/interfaces/Location'
import { User } from '@core/interfaces/User'
import { CapitalizeFirstPipe } from '@core/pipe/capitalize-first.pipe'
import { KeepOrderPipe } from '@core/pipe/keep-order.pipe'
import { CountryService } from '@core/services/country.service'
import { LocationService } from '@core/services/location.service'
import {
  NgbAlertModule,
  NgbDropdownModule,
  NgbModal,
  NgbModalModule,
  NgbModalOptions,
  NgbTooltipModule,
} from '@ng-bootstrap/ng-bootstrap'
import { NgxMaskDirective, provideNgxMask } from 'ngx-mask'

@Component({
  selector: 'app-locations',
  imports: [
    FormsModule,
    ReactiveFormsModule,
    NgClass,
    NgIf,
    CommonModule,
    NgbModalModule,
    NgbTooltipModule,
    NgbAlertModule,
    NgbDropdownModule,
    KeepOrderPipe,
    CapitalizeFirstPipe,
    RouterLink,
  ],
  providers: [provideNgxMask()],
  templateUrl: './locations.component.html',
  styleUrl: './locations.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class LocationsComponent implements OnInit {
  location!: Location
  locations!: Location[]
  countries: Country[] = []

  show = false
  user!: User

  messageAlert: string = ''
  typeAlert: string = ''
  icon: string = ''
  showAlert: boolean = false

  locationForm!: UntypedFormGroup
  loading: boolean = false
  submitted: boolean = false

  locationFormE!: UntypedFormGroup
  loadingE: boolean = false
  submittedE: boolean = false

  public fb = inject(UntypedFormBuilder)
  private modalService = inject(NgbModal)
  private countryService = inject(CountryService)
  private locationService = inject(LocationService)

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user') || '{}')
    this._countries()
    this.all()

    this.locationForm = this.fb.group({
      name: ['', [Validators.required]],
      houseNum: ['', [Validators.required]],
      area: ['', [Validators.required]],
      district: ['', [Validators.required]],
      state: [''],
      postCode: ['', [Validators.required]],
      country: [''],
    })
  }

  all() {
    this.locationService.all(this.user.id!).subscribe({
      next: (data) => {
        this.locations = data
      },
      error: (error) => {
        console.log(error)
      },
    })
  }

  openModal(content: TemplateRef<HTMLElement>, options: NgbModalOptions) {
    this.modalService.open(content, options)
  }

  _countries() {
    this.countryService.all().subscribe({
      next: (data) => {
        this.countries = Array.isArray(data) ? data : [data]
        if (this.countries.length > 0) {
          this.formValues['country'].setValue(this.countries[0].name)
        }
      },
      error: (err) => console.error('Error loading countries:', err),
    })
  }

  successAlert(msg: string = '') {
    this.messageAlert = msg
    this.icon = 'solar:check-read-line-duotone'
    this.typeAlert = 'success'
    this.showAlert = true

    setTimeout(() => {
      this.showAlert = false
    }, 3000)
  }

  dangerAert(error: any) {
    this.messageAlert = error?.error?.message
    this.typeAlert = 'danger'
    this.icon = 'solar:danger-triangle-bold-duotone'
    this.showAlert = true
    setTimeout(() => {
      this.showAlert = false
    }, 3000)
  }

  delete(id: number) {
    this.locationService.delete(id).subscribe({
      next: (data) => {
        if (data) {
          this.successAlert('Location deleted successfully !')
          this.modalService.dismissAll()
          this.all()
        }
      },
      error: (error) => {
        this.dangerAert(error)
      },
    })
  }

  get formValues() {
    return this.locationForm.controls
  }

  get formValuesE() {
    return this.locationFormE.controls
  }

  save() {
    this.submitted = true
    if (this.locationForm.valid) {
      this.loading = true
      this.location = {
        name: this.formValues['name'].value,
        area: this.formValues['area'].value,
        houseNum: this.formValues['houseNum'].value,
        state: this.formValues['state'].value,
        district: this.formValues['district'].value,
        postCode: this.formValues['postCode'].value,
        country: this.formValues['country'].value,
        user: this.user,
        days: null,
      }
      this.locationService.add(this.location).subscribe({
        next: (data) => {
          if (data) {
            this.loading = false
            this.submitted = false
            this.modalService.dismissAll()
            this.successAlert('location added successfully !')
            this.all()
            this.locationForm.reset()
          }
        },
        error: (error) => {
          this.loading = false
          this.submitted = false
          this.dangerAert(error)
        },
      })
    }
  }

  _update(location: Location) {
    this.locationFormE = this.fb.group({
      name: [location.name, [Validators.required]],
      houseNum: [location.houseNum, [Validators.required]],
      area: [location.area, [Validators.required]],
      district: [location.district, [Validators.required]],
      state: [location.state],
      postCode: [location.postCode, [Validators.required]],
      country: [location.country, [Validators.required]],
    })
  }

  update(id: number) {
    this.submittedE = true
    if (this.locationFormE.valid) {
      this.loadingE = true
      this.location = {
        name: this.formValuesE['name'].value,
        houseNum: this.formValuesE['houseNum'].value,
        area: this.formValuesE['area'].value,
        district: this.formValuesE['district'].value,
        state: this.formValuesE['state'].value,
        postCode: this.formValuesE['postCode'].value,
        country: this.formValuesE['country'].value,
        user: this.user,
        days: null,
      }

      this.location.id = id
      this.locationService.edit(this.location).subscribe({
        next: (data) => {
          if (data) {
            this.loadingE = false
            this.submittedE = false
            this.modalService.dismissAll()
            this.successAlert('location updated successfully !')
            this.all()
            this.locationFormE.reset()
          }
        },
        error: (error) => {
          this.loadingE = false
          this.submittedE = false
          this.dangerAert(error)
        },
      })
    }
  }
}
