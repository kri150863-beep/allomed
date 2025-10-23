import { Component } from '@angular/core'
import { filesData } from '../../data'
import { DatePipe } from '@angular/common'
import { NgbDropdownModule, NgbTooltipModule } from '@ng-bootstrap/ng-bootstrap'

@Component({
  selector: 'recent-files',
  standalone: true,
  imports: [NgbDropdownModule, NgbTooltipModule],
  templateUrl: './recent-files.component.html',
  styleUrl: './recent-files.component.scss',
})
export class RecentFilesComponent {
  files = filesData
}
