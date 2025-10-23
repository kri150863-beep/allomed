import { Component, inject } from '@angular/core'
import { ActivatedRoute } from '@angular/router'
import { User } from '@core/interfaces/User'
import { AuthenticationService } from '@core/services/auth.service'
import { UserService } from '@core/services/user.service'

@Component({
  selector: 'patient-information',
  standalone: true,
  imports: [],
  templateUrl: './patient-information.component.html',
  styles: ``,
})
export class PatientInformationComponent {

  user!: User
  role!: string
  userID!: number

  private route = inject(ActivatedRoute)
  private userService = inject(UserService)
  private authService = inject(AuthenticationService)

  ngOnInit(): void {
    this.role = this.authService.getRole()!

    this.route.paramMap.subscribe((params) => {
      this.userID = +params.get('id')!
    })
    if (this.userID) {
      this.getUser()
    } else {
      this.user = JSON.parse(localStorage.getItem('user') || '{}')
    }
  }

  getUser() {
    this.userService.get(this.userID).subscribe({
      next: (data) => {
        this.user = data
      },
      error: (error) => {
        console.log(error)
      },
    })
  }
}
