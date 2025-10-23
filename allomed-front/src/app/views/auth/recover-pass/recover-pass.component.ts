import { Component, inject } from '@angular/core';
import { credits, currentYear } from '@common/constants';
import { Router, RouterLink } from '@angular/router';
import { FormsModule, ReactiveFormsModule, UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { NgClass, NgIf } from '@angular/common';
import { AuthenticationService } from '@core/services/auth.service';

@Component({
  selector: 'recover-pass',
  standalone: true,
  imports: [RouterLink, NgClass, NgIf,
    FormsModule, ReactiveFormsModule, RouterLink,
  ],
  templateUrl: './recover-pass.component.html',
  styles: ``
})
export class RecoverPassComponent {
  currentYear = currentYear
  credits = credits

  errorMessage: string = ''
  emailForm!: UntypedFormGroup
  submitted: boolean = false
  email: string = ''
  loading: boolean = false

  public fb = inject(UntypedFormBuilder)

  constructor(
    private authService: AuthenticationService,
    private router: Router,
  ) { }

  ngOnInit(): void {
    this.emailForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]]
    })
  }

  get formValues() {
    return this.emailForm.controls
  }

  sendEmail() {
    this.submitted = true

    if (this.emailForm.valid) {

      this.loading = true
      this.email = this.formValues['email'].value

      this.authService.sendResetPasswordEmail(this.email).subscribe({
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
}
