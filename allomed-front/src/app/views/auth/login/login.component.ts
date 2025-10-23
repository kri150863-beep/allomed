import { Component, inject } from '@angular/core';
import { FormsModule, ReactiveFormsModule, UntypedFormBuilder, Validators, type UntypedFormGroup } from '@angular/forms';
import { AuthenticationService } from '@core/services/auth.service';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { currentYear } from '@common/constants';
import { NgClass, NgIf } from "@angular/common";
import { User } from '@core/interfaces/User';
import { UserService } from '@core/services/user.service';

@Component({
  selector: 'login',
  standalone: true,
  imports: [FormsModule, ReactiveFormsModule, RouterLink, NgClass, NgIf],
  templateUrl: './login.component.html',
  styles: ``
})
export class LoginComponent {

  currentYear = currentYear
  signInForm!: UntypedFormGroup
  submitted: boolean = false
  loading: boolean = false

  user: User = {}
  errorMessage: string = ''

  public fb = inject(UntypedFormBuilder)
  public authService = inject(AuthenticationService)
  public router = inject(Router)
  public route = inject(ActivatedRoute)
  public userService = inject(UserService)

  ngOnInit(): void {
    this.signInForm = this.fb.group({
      username: ['', [Validators.required]],
      password: ['', [Validators.required]],
    })
  }

  get formValues() {
    return this.signInForm.controls
  }

  login() {
    this.submitted = true

    if (this.signInForm.valid) {
      this.loading = true
      const username = this.formValues['username'].value // Get the username from the form
      const password = this.formValues['password'].value // Get the password from the form

      this.authService.login(username, password).subscribe({
        next: (data) => {

          let jwToken = data.headers.get('Authorization')!
          if (jwToken) {

            this.authService.saveSession(jwToken);
            // get the user
            this.userService.getByUsername(username).subscribe((usr) => {
              this.loading = false
              this.user = usr
              this.authService.saveUser(this.user);

              const returnUrl = this.route.snapshot.queryParams['returnUrl'] || '/'
              this.router.navigateByUrl(returnUrl)
            });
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
