import { Component, inject } from '@angular/core';
import { ThirdPartyLoginComponent } from "@components/third-party-login.components";
import { credits, currentYear } from '@common/constants';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthenticationService } from '@core/services/auth.service';
import { FormsModule, ReactiveFormsModule, UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { NgClass, NgIf } from '@angular/common';

@Component({
  selector: 'confirm-mail',
  standalone: true,
  imports: [
    RouterLink, RouterLink, FormsModule,
    ReactiveFormsModule, RouterLink, NgClass, NgIf,
  ],
  templateUrl: './confirm-mail.component.html',
  styles: ``
})
export class ConfirmMailComponent {

  currentYear = currentYear
  credits = credits
  errorMessage: string = ''
  successMessage: string = ''
  codeForm!: UntypedFormGroup
  submitted: boolean = false
  code: string = ''
  emailUser!: string
  loading: boolean = false
  loading_resend_code: boolean = false
  new_message: string = ''

  public fb = inject(UntypedFormBuilder)

  constructor(
    private authService: AuthenticationService,
    private router: Router, private route: ActivatedRoute
  ) { }

  ngOnInit(): void {

    this.emailUser = this.route.snapshot.queryParamMap.get('email')!
    this.codeForm = this.fb.group({
      code: ['', [Validators.required, Validators.pattern(/^\d{6}$/)]]
    })
  }

  get formValues() {
    return this.codeForm.controls
  }

  sendCode() {
    this.submitted = true
    if (this.codeForm.valid) {
      this.loading = true
      this.code = this.formValues['code'].value

      this.authService.validedCode(this.code).subscribe({
        next: (data) => {
          if (data) {
            this.loading = false
            this.router.navigate(['/auth/login'])
          }
        },
        error: (error) => {
          this.errorMessage = error;
          this.loading = false
          setTimeout(() => {
            this.errorMessage = '';
          }, 3000);
        }
      })
    }
  }

  resendCode() {

    this.loading_resend_code = true
    this.authService.resendCode(this.emailUser).subscribe({
      next: (data) => {
        if (data) {
          this.loading_resend_code = false
          this.successMessage = data.message
          this.formValues['code'].setValue('')
          setTimeout(() => {
            this.successMessage = '';
          }, 3000);
        }
      },
      error: (error) => {
        this.errorMessage = error;
        this.loading_resend_code = false
        setTimeout(() => {
          this.errorMessage = '';
        }, 3000);
      }
    })
  }
}
