import { Component, inject } from '@angular/core'
import { Router, RouterLink } from '@angular/router'
import { currentYear } from '@common/constants'
import { ThirdPartyLoginComponent } from '../../../components/third-party-login.components'
import {
  FormsModule,
  ReactiveFormsModule,
  UntypedFormBuilder,
  UntypedFormGroup,
  Validators,
} from '@angular/forms'
import { User } from '@core/interfaces/User'
import { AuthenticationService } from '@core/services/auth.service'
import { DatePipe, NgClass, NgIf } from '@angular/common'
import { Role } from '@core/interfaces/Role'
import { RoleService } from '@core/services/role.service'
import { FlatpickrDirective } from '@core/directive/flatpickr.directive'
import { Speciality } from '@core/interfaces/Speciality'

@Component({
  selector: 'register',
  standalone: true,
  imports: [
    RouterLink,
    FormsModule,
    ReactiveFormsModule,
    RouterLink,
    NgClass,
    NgIf,
    FlatpickrDirective,
  ],
  providers: [DatePipe],
  templateUrl: './register.component.html',
  styles: ``,
})
export class RegisterComponent {
  currentYear = currentYear
  signUpForm!: UntypedFormGroup
  submitted: boolean = false

  user: User = {}
  errorMessage: string = ''

  roles!: Role[]
  specialities!: Speciality[]

  isChecked = false
  loading: boolean = false

  public fb = inject(UntypedFormBuilder)
  public roleService = inject(RoleService)
  public authService = inject(AuthenticationService)
  public router = inject(Router)
  public datePipe = inject(DatePipe)

  ngOnInit(): void {
    this.getRoles()
    this.getSpecialities()

    this.signUpForm = this.fb.group({
      username: ['', [Validators.required]],
      email: ['', [Validators.required, Validators.email]],
      firstName: ['', [Validators.required]],
      lastName: ['', [Validators.required]],
      password: ['', [Validators.required]],
      gender: ['male', [Validators.required]],
      birthdate: ['01/01/2000', [Validators.required]],
      role: ['PATIENT', [Validators.required]],
      speciality: ['GENERAL_PRACTICE'],
    })
  }

  toggleButton(event: Event) {
    this.isChecked = (event.target as HTMLInputElement).checked
  }

  get formValues() {
    return this.signUpForm.controls
  }

  register() {
    this.submitted = true

    if (this.signUpForm.valid) {
      this.loading = true

      this.user.email = this.formValues['email'].value
      this.user.username = this.formValues['username'].value
      this.user.password = this.formValues['password'].value
      this.user.firstName = this.formValues['firstName'].value
      this.user.lastName = this.formValues['lastName'].value
      this.user.gender = this.formValues['gender'].value

      const birthdate = this.formValues['birthdate'].value
      const formattedDate = this.datePipe.transform(birthdate, 'yyyy-MM-dd')
      if (formattedDate) {
        this.user.birthdate = formattedDate
      }
      this.user.role = this.formValues['role'].value

      this.user.speciality =
        this.formValues['role'].value === 'DOCTOR'
          ? this.formValues['speciality'].value
          : null

      this.authService.register(this.user).subscribe({
        next: (data) => {
          if (data) {
            this.loading = false
            this.router.navigate(['/auth/confirm-mail'], {
              queryParams: { email: this.user.email },
            })
          }
        },
        error: (error) => {
          this.loading = false
          this.errorMessage = error
          setTimeout(() => {
            this.errorMessage = ''
          }, 3000)
        },
      })
    }
  }

  getRoles() {
    this.roleService.all().subscribe({
      next: (data) => {
        this.roles = data
      },
      error: (error) => {
        console.log(error)
      },
    })
  }

  getSpecialities() {
    this.roleService.allSpeciality().subscribe({
      next: (data) => {
        this.specialities = data
      },
      error: (error) => {
        console.log(error)
      },
    })
  }
}
