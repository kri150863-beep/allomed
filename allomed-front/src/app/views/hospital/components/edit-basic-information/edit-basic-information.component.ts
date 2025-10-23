import { DatePipe, NgClass, NgIf } from '@angular/common'
import { Component, CUSTOM_ELEMENTS_SCHEMA, inject } from '@angular/core'
import {
  FormsModule,
  ReactiveFormsModule,
  UntypedFormBuilder,
  UntypedFormGroup,
  Validators,
} from '@angular/forms'
import { FlatpickrDirective } from '@core/directive/flatpickr.directive'
import { User } from '@core/interfaces/User'
import { AuthenticationService } from '@core/services/auth.service'
import { UserService } from '@core/services/user.service'
import { NgbAlertModule } from '@ng-bootstrap/ng-bootstrap'

@Component({
  selector: 'app-edit-basic-information',
  standalone: true,
  providers: [DatePipe],
  imports: [
    FlatpickrDirective,
    FormsModule,
    ReactiveFormsModule,
    NgClass,
    NgIf,
    NgbAlertModule,
  ],
  templateUrl: './edit-basic-information.component.html',
  styleUrl: './edit-basic-information.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class EditBasicInformationComponent {
  show = false
  user!: User

  messageAlert: string = ''
  typeAlert: string = ''
  icon: string = ''
  showAlert: boolean = false

  basicInformForm!: UntypedFormGroup
  loadingbi: boolean = false
  submittedbi: boolean = false
  public fbbi = inject(UntypedFormBuilder)
  userService = inject(UserService)

  constructor(
    private authService: AuthenticationService,
    private datePipe: DatePipe
  ) {}

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user') || '{}')
    // Ensure birthdate is a valid Date
    let birthdate: Date | null = null
    if (this.user?.birthdate) {
      const parsedDate = new Date(this.user.birthdate)
      birthdate = isNaN(parsedDate.getTime()) ? null : parsedDate
    }

    this.basicInformForm = this.fbbi.group({
      firstName: [this.user.firstName, [Validators.required]],
      lastName: [this.user.lastName, [Validators.required]],
      gender: [this.user.gender, [Validators.required]],
      birthdate: [birthdate, [Validators.required]],
      bio: [this.user.bio, [Validators.required]],
    })
  }

  get formValuesbi() {
    return this.basicInformForm.controls
  }

  saveChangebi() {
    this.submittedbi = true
    if (this.basicInformForm.valid) {
      this.loadingbi = true
      this.user.firstName = this.formValuesbi['firstName'].value
      this.user.lastName = this.formValuesbi['lastName'].value
      this.user.gender = this.formValuesbi['gender'].value
      const birthdate = this.formValuesbi['birthdate'].value
      const formattedDate = this.datePipe.transform(birthdate, 'yyyy-MM-dd')
      if (formattedDate) {
        this.user.birthdate = formattedDate
      }
      this.user.bio = this.formValuesbi['bio'].value

      this.userService.editUser(this.user).subscribe({
        next: (data) => {
          if (data) {
            this.loadingbi = false
            this.updateUserStorage(this.user)

            this.messageAlert = 'Profile updated successfully !'
            this.icon = 'solar:check-read-line-duotone'
            this.showAlert = true
            setTimeout(() => {
              this.showAlert = false
            }, 3000)
          }
        },
        error: (error) => {
          this.loadingbi = false

          this.messageAlert = error.error.message
          this.typeAlert = 'danger'
          this.icon = 'solar:danger-triangle-bold-duotone'
          this.showAlert = true
          setTimeout(() => {
            this.showAlert = false
          }, 3000)
        },
      })
    }
  }

  updateUserStorage(user: User) {
    this.authService.saveUser(user)
  }
}
