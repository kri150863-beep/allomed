import { Component, inject } from '@angular/core'
import { abilitiesData, experienceData } from '../../data'
import { NgbProgressbarModule } from '@ng-bootstrap/ng-bootstrap'
import { AuthenticationService } from '@core/services/auth.service'
import { User } from '@core/interfaces/User'
import { CapitalizeFirstPipe } from '@core/pipe/capitalize-first.pipe'
import { DatePipe, NgIf } from '@angular/common'
import { UserService } from '@core/services/user.service'
import { ActivatedRoute } from '@angular/router'
import { CheckRouteHelper } from '@core/helper/CheckRouteHelper'

@Component({
  selector: 'personal-information',
  standalone: true,
  imports: [NgbProgressbarModule, CapitalizeFirstPipe, NgIf, DatePipe],
  templateUrl: './personal-information.component.html',
  styles: ``,
})
export class PersonalInformationComponent {
  abilities = abilitiesData

  experienceData = experienceData

  user!: User
  role!: string
  userId!: number
  private route = inject(ActivatedRoute)
  private checkRoute = inject(CheckRouteHelper)
  isRouteValid: boolean = false

  ngOnInit(): void {
    this.route.paramMap.subscribe((params) => {
      this.userId = +params.get('id')!
    })
    if (this.userId) {
      this.getUser()
    } else {
      this.role = this.authService.getRole()!
      this.user = JSON.parse(localStorage.getItem('user') || '{}')
    }

    this.isRouteValid = this.checkRoute.isRouteValid
  }

  constructor(
    private authService: AuthenticationService,
    private userService: UserService
  ) {}

  getUser() {
    this.userService.get(this.userId).subscribe({
      next: (data) => {
        this.user = data
        this.role = this.user?.role?.name
      },
      error: (error) => {
        console.log(error)
      },
    })
  }
}
