import { NgClass, NgFor, NgIf } from '@angular/common';
import { Component, CUSTOM_ELEMENTS_SCHEMA, inject } from '@angular/core';
import { FormsModule, ReactiveFormsModule, UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { Country } from '@core/interfaces/Country';
import { User } from '@core/interfaces/User';
import { AuthenticationService } from '@core/services/auth.service';
import { CountryService } from '@core/services/country.service';
import { UserService } from '@core/services/user.service';
import { NgbAlertModule } from '@ng-bootstrap/ng-bootstrap';

@Component({
  selector: 'app-edit-billing-address',
  standalone: true,
  providers: [],
  imports: [
    FormsModule, ReactiveFormsModule, NgClass, NgIf, NgbAlertModule, NgFor
  ],
  templateUrl: './edit-billing-address.component.html',
  styleUrl: './edit-billing-address.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA]
})
export class EditBillingAddressComponent {

  show = false
  user!: User
  countries: Country[] = []
  selectedCountry!: string

  messageAlert: string = 'Save Successsfuly!'
  typeAlert: string = 'success'
  icon: string = 'solar:check-read-line-duotone'
  showAlert: boolean = false;

  billingForm!: UntypedFormGroup
  loading: boolean = false
  submitted: boolean = false
  public fb = inject(UntypedFormBuilder)
  userService = inject(UserService)
  countryService = inject(CountryService)

  constructor(
    private authService: AuthenticationService
  ) { }

  ngOnInit(): void {

    this.user = JSON.parse(localStorage.getItem('user') || '{}')
    this._countries()
    this.billingForm = this.fb.group({
      address: [this.user.address, [Validators.required]],
      area: [this.user.area, [Validators.required]],
      city: [this.user.city, [Validators.required]],
      state: [this.user.state],
      phone: [this.user.phone],
      postcode: [this.user.postcode, [Validators.required]],
      country: [this.user.country],
    })
  }

  get formValues() {
    return this.billingForm.controls
  }

  saveChange() {
    this.submitted = true
    if (this.billingForm.valid) {

      this.loading = true
      this.user.address = this.formValues['address'].value
      this.user.area = this.formValues['area'].value
      this.user.city = this.formValues['city'].value
      this.user.state = this.formValues['state'].value
      this.user.phone = this.formValues['phone'].value
      this.user.postcode = this.formValues['postcode'].value
      this.user.country = this.formValues['country'].value

      this.userService.editUser(this.user).subscribe({
        next: (data) => {
          if (data) {

            this.loading = false
            this.updateUserStorage(this.user)
            this.messageAlert = 'Profile updated successfully !'
            this.icon = 'solar:check-read-line-duotone'
            this.showAlert = true

            setTimeout(() => {
              this.showAlert = false
            }, 3000);
          }
        },
        error: (error) => {

          this.loading = false
          this.messageAlert = error.error.message;
          this.typeAlert = 'danger'
          this.icon = "solar:danger-triangle-bold-duotone"
          this.showAlert = true
          setTimeout(() => {
            this.showAlert = false
          }, 3000);
        }
      })
    }
  }

  updateUserStorage(user: User) {
    this.authService.saveUser(user)
  }

  _countries() {
    this.countryService.all().subscribe({
      next: (data) => {
        this.countries = Array.isArray(data) ? data : [data];
      },
      error: (err) => console.error("Error loading countries:", err)
    })
  }
}
