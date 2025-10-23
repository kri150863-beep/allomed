import { NgIf } from '@angular/common'
import {
  Component,
  CUSTOM_ELEMENTS_SCHEMA,
  inject,
  TemplateRef,
  ViewChild,
} from '@angular/core'
import { FormsModule } from '@angular/forms'
import { RouterLink, RouterModule, RouterOutlet } from '@angular/router'
import { User } from '@core/interfaces/User'
import { FileUserService } from '@core/services/file-user.service'
import {
  NgbAlertModule,
  NgbDropdownModule,
  NgbModal,
  NgbModalOptions,
  NgbOffcanvas,
  NgbProgressbarModule,
} from '@ng-bootstrap/ng-bootstrap'

@Component({
  selector: 'side-panel',
  standalone: true,
  imports: [
    NgbDropdownModule,
    NgbProgressbarModule,
    // RouterLink,
    RouterModule,
    FormsModule,
    // NgIf,
    NgbAlertModule,
  ],
  templateUrl: './side-panel.component.html',
  styleUrl: './side-panel.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class SidePanelComponent {
  file: any = {
    progress: 70,
    variant: 'info',
  }
  user!: User

  private offCanvas = inject(NgbOffcanvas)
  private modalService = inject(NgbModal)
  private fileUserService = inject(FileUserService)

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user') || '{}')
  }

  close() {
    this.offCanvas.dismiss()
  }

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement
    if (input.files) {
      const files = Array.from(input.files)
      files.forEach((file) => {
        console.log('Selected file:', file.name)
        // Example: this.fileService.upload(file).subscribe(...)
      })
    }
  }

  openModal(content: TemplateRef<HTMLElement>, options: NgbModalOptions) {
    this.modalService.open(content, options)
  }

  folderName: string = ''
  createFolder(): void {
    const formData = new FormData()
    formData.append('path', this.folderName)
    if (this.user.id !== undefined) {
      formData.append('userId', this.user.id.toString())
    }

    // console.log(this.folderName);
    console.log(formData.get('path'))
    console.log(formData.get('userId'))
    // return

    this.fileUserService.createFolder(formData).subscribe({
      next: (data) => {
        this.modalService.dismissAll()
        this.successAlert(data.message)
        this.folderName = ''
      },
      error: (error) => {
        console.log(error)
        this.dangerAlert(error)
        this.modalService.dismissAll()
        this.folderName = ''
      },
    })
  }

  messageAlert: string = ''
  typeAlert: string = ''
  icon: string = ''
  showAlert: boolean = true

  successAlert(msg: string = '') {
    this.messageAlert = msg
    this.icon = 'solar:check-read-line-duotone'
    this.typeAlert = 'success'
    this.showAlert = true
    setTimeout(() => {
      this.showAlert = false
    }, 3000)
  }

  dangerAlert(error: string) {
    this.messageAlert = error
    this.typeAlert = 'danger'
    this.icon = 'solar:danger-triangle-bold-duotone'
    this.showAlert = true
    setTimeout(() => {
      this.showAlert = false
    }, 3000)
  }

  warningAlert(error: string) {
    this.messageAlert = error
    this.typeAlert = 'arning'
    this.icon = 'solar:warning-triangle-bold-duotone'
    this.showAlert = true
    setTimeout(() => {
      this.showAlert = false
    }, 3000)
  }
}
