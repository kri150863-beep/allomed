import { NgClass, NgIf } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormsModule, ReactiveFormsModule, UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { AuthenticationService } from '@core/services/auth.service';
import { NgbAlertModule } from '@ng-bootstrap/ng-bootstrap';

@Component({
  selector: 'app-change-password',
  imports: [
    FormsModule, ReactiveFormsModule, NgClass, NgIf, NgbAlertModule
  ],
  templateUrl: './change-password.component.html',
  styleUrl: './change-password.component.scss',
})
export class ChangePasswordComponent {

  show = false
  errorMessage: string = ''

  messageAlert: string = 'Save Successsfuly!'
  typeAlert: string = 'success'
  icon: string = 'solar:check-read-line-duotone'
  showAlert: boolean = false;

  passwordform!: UntypedFormGroup
  loading: boolean = false
  submitted: boolean = false
  public fb = inject(UntypedFormBuilder)

  constructor(
    private authService: AuthenticationService
  ) { }

  ngOnInit(): void {

    this.passwordform = this.fb.group({
      oldPassword: ['', [Validators.required]],
      newPassword: ['', [
        Validators.required,
        Validators.minLength(8),
        Validators.pattern(/^(?=.*[A-Z])(?=.*[a-z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{6,}$/)]],
      confirmPassword: ['', [Validators.required]],
    })
  }

  get formValues() {
    return this.passwordform.controls
  }

  changePassword() {

    this.formValues['oldPassword'].value

    this.submitted = true
    if (this.passwordform.valid) {
    this.loading = true

      if (this.formValues['newPassword'].value !== this.formValues['confirmPassword'].value) {
        this.loading = false
        this.messageAlert = 'Passwords don\'t match';
        this.typeAlert = 'danger'
        this.icon = "solar:danger-triangle-bold-duotone"
        this.showAlert = true

        setTimeout(() => {
          this.showAlert = false
          this.messageAlert = '';
        }, 3000);
        return;
      }

      this.authService.changePassword(this.formValues['oldPassword'].value, this.formValues['newPassword'].value).subscribe({
        next: (data) => {

          if (data.statut = 200) {
            this.loading = false
            this.messageAlert = 'Password updated successfully !'
            this.typeAlert = 'success'
            this.icon = 'solar:check-read-line-duotone'
            this.showAlert = true

            this.passwordform.reset()
            this.submitted = false

            setTimeout(() => {
              this.showAlert = false
            }, 3000);
          }
        },

        error: (error: any) => {

          this.loading = false
          this.messageAlert = error ?? 'An error occurred'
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
}
