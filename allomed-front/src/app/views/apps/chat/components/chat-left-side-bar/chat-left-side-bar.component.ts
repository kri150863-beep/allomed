import { CommonModule, DatePipe, DecimalPipe } from '@angular/common'
import {
  Component,
  CUSTOM_ELEMENTS_SCHEMA,
  EventEmitter,
  inject,
  Input,
  Output,
  type OnInit,
} from '@angular/core'
import { FirstTwoLettersPipe } from '@core/first-two-letters.pipe'
import {
  NgbCollapseModule,
  NgbDropdownModule,
  NgbOffcanvas,
  NgbOffcanvasModule,
} from '@ng-bootstrap/ng-bootstrap'
import { SimplebarAngularModule } from 'simplebar-angular'
import { userData, type UserType } from '../../data'
import { ToggleService } from '@core/services/toggle.service'
import { User } from '@core/interfaces/User'
import { ChatService } from '@core/services/chat.service'

@Component({
  selector: 'chat-left-side-bar',
  standalone: true,
  imports: [
    SimplebarAngularModule,
    NgbDropdownModule,
    CommonModule,
    DatePipe,
    NgbCollapseModule,
    NgbOffcanvasModule,
  ],
  templateUrl: './chat-left-side-bar.component.html',
  styles: ``,
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class ChatLeftSideBarComponent implements OnInit {
  users = userData
  selectedUser = userData[0]

  @Output() profileDetail = new EventEmitter<UserType>()

  private offCanvas = inject(NgbOffcanvas)

  close() {
    this.offCanvas.dismiss()
  }

  isCollapsed!: boolean
  user!: User
  userID!: number

  constructor(
    private toggleService: ToggleService,
    private chatService: ChatService
  ) {}

  ngOnInit(): void {
    // Fetch Data
    const data = this.users[0]
    this.profileDetail.emit(data)

    this.toggleService.toggleState$.subscribe((state) => {
      this.isCollapsed = state
    })

    // get user from local storage
    this.user = JSON.parse(localStorage.getItem('user') || '{}')
    // this.userID = this.user.id!

    // // console.log('data: ', data);
    // // console.log('users: ', this.users);
    // console.log('userID: ', this.userID)
    // this.chatService.connect(this.userID.toString())
  }

  getDetail(user: UserType) {
    const data = user
    this.profileDetail.emit(data)
  }
}
