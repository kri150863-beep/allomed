import { CommonModule, NgClass, NgFor, NgIf } from '@angular/common'
import { Component, inject } from '@angular/core'
import { FormsModule } from '@angular/forms'
import { RouterLink } from '@angular/router'
import { Speciality } from '@core/interfaces/User'
import { AlphabeticalStartPipe } from '@core/pipe/alphabetical-start.pipe'
import { AlphabeticalPipe } from '@core/pipe/alphabetical.pipe'
import { SpecilitySearchPipe } from '@core/pipe/specility-search.pipe'
import { UnderscoreToDashPipe } from '@core/pipe/underscore-to-dash.pipe'
import { RoleService } from '@core/services/role.service'
import { NgbAccordionModule } from '@ng-bootstrap/ng-bootstrap'

@Component({
  selector: 'app-speciality-landing',
  imports: [
    CommonModule,
    NgbAccordionModule,
    NgFor,
    NgClass,
    NgIf,
    FormsModule,
    SpecilitySearchPipe,
    AlphabeticalPipe,
    AlphabeticalStartPipe,
    RouterLink,
    UnderscoreToDashPipe
  ],
  templateUrl: './speciality-landing.component.html',
  styleUrl: './speciality-landing.component.scss',
})
export class SpecialityLandingComponent {
  searchTerm: string = ''
  start: string = ''
  showOverlay = false
  searchText: string = ''
  specialities!: Speciality[]

  public roleService = inject(RoleService)

  ngOnInit(): void {
    this.getSpecialities()
  }

  alphabet: string[] = [
    'A',
    'C',
    'D',
    'E',
    'F',
    'G',
    'H',
    'I',
    'N',
    'O',
    'P',
    'R',
    'S',
    'U',
    'V',
  ]

  onSearchInput(event: any) {
    this.searchTerm = event.target.value
  }

  // Dans ton composant
  handleMouseMove(event: MouseEvent, spe: any) {
    const el = event.currentTarget as HTMLElement
    const rect = el.getBoundingClientRect()
    const x = event.clientX - rect.left
    const y = event.clientY - rect.top

    const w = rect.width
    const h = rect.height

    const topEdge = y
    const bottomEdge = h - y
    const leftEdge = x
    const rightEdge = w - x

    const min = Math.min(topEdge, bottomEdge, leftEdge, rightEdge)

    if (min === topEdge) spe.hoverClass = 'from-top'
    else if (min === bottomEdge) spe.hoverClass = 'from-bottom'
    else if (min === leftEdge) spe.hoverClass = 'from-left'
    else spe.hoverClass = 'from-right'
  }

  handleMouseLeave(spe: any) {
    spe.hoverClass = ''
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

  setStart(letter: string) {
    if (this.start === letter) {
      this.start = ''
    } else {
      this.start = letter
    }
  }
}
