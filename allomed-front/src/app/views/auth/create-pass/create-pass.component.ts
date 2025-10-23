import { Component, inject } from '@angular/core';
import { ThirdPartyLoginComponent } from "@components/third-party-login.components";
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { credits, currentYear } from '@common/constants';
import { FormsModule, ReactiveFormsModule, UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { AuthenticationService } from '@core/services/auth.service';
import { NgClass, NgIf } from '@angular/common';
import { ResetPasswordRequest } from '@core/interfaces/User';

@Component({
  selector: 'create-pass',
  standalone: true,
  imports: [ThirdPartyLoginComponent, RouterLink, ReactiveFormsModule,
    NgClass, NgIf, FormsModule,],
  templateUrl: './create-pass.component.html',
  styles: ``
})

export class CreatePassComponent {
  currentYear = currentYear
  credits = credits

  errorMessage: string = ''
  passwordForm!: UntypedFormGroup
  submitted: boolean = false
  loading: boolean = false
  isDisabled: boolean = true
  resetPasswordRequest: ResetPasswordRequest = {
    password: '',
    token: ''
  }

  token: string = ''

  public fb = inject(UntypedFormBuilder)

  constructor(
    private authService: AuthenticationService,
    private router: Router, private route: ActivatedRoute
  ) { }

  ngOnInit(): void {

    this.token = this.route.snapshot.queryParamMap.get('token')!
    this.passwordForm = this.fb.group({
      password: ['', [
        Validators.required,
        Validators.minLength(8),
        Validators.pattern(/^(?=.*[A-Z])(?=.*[a-z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{6,}$/)
      ]],
      confirmPassword: ['', [Validators.required]],
    })
  }

  get formValues() {
    return this.passwordForm.controls
  }

  createNewPassword() {
    this.submitted = true
    this.loading = true

    if (this.passwordForm.valid) {

      if (this.formValues['password'].value !== this.formValues['confirmPassword'].value) {
        this.errorMessage = 'Passwords do not match';
        this.loading = false
        setTimeout(() => {
          this.errorMessage = '';
        }, 3000);
        return;
      }

      this.resetPasswordRequest.token = this.token
      this.resetPasswordRequest.password = this.formValues['password'].value
      this.authService.resetPassword(this.resetPasswordRequest).subscribe({
        next: (res) => {
          this.loading = false
          this.router.navigate(['/auth/login'])
        },

        error: (error) => {
          this.errorMessage = error;
          this.loading = false
          setTimeout(() => {
            this.errorMessage = '';
          }, 3000);
          this.router.navigate(['/auth/login'])
        }
      })
    }

  }
}
