import {
  Component,
  CUSTOM_ELEMENTS_SCHEMA,
  inject,
  ViewChild,
  type TemplateRef,
} from '@angular/core'
import { PageTitleComponent } from '@components/page-title.component'
import {
  NgbAlertModule,
  NgbDropdownModule,
  NgbModal,
  NgbModalOptions,
  NgbOffcanvas,
  NgbOffcanvasModule,
  NgbProgressbarModule,
} from '@ng-bootstrap/ng-bootstrap'
import { RecentFilesComponent } from './components/recent-files/recent-files.component'
import { SidePanelComponent } from './components/side-panel/side-panel.component'
import { quickAccessData } from './data'
import {
  NavigationEnd,
  Router,
  RouterLink,
  RouterModule,
  RouterOutlet,
} from '@angular/router'
import { NgIf } from '@angular/common'
import { FileUserService } from '@core/services/file-user.service'
import { User } from '@core/interfaces/User'
import { FormsModule } from '@angular/forms'
import {
  getUsagePercentage,
  humanReadableSize,
  removeFirstSegment,
} from '@core/helper/fileHelper'
import { filter } from 'rxjs'

@Component({
  selector: 'file-manager',
  standalone: true,
  imports: [
    RouterModule,
    PageTitleComponent,
    NgbOffcanvasModule,
    SidePanelComponent,
    NgIf,
    NgbDropdownModule,
    NgbProgressbarModule,
    RouterLink,
    RouterModule,
    FormsModule,
    NgIf,
    NgbAlertModule,
  ],
  templateUrl: './file-manager.component.html',
  styleUrl: './file-manager.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class FileManagerComponent {
  allFiles = quickAccessData
  private offcanvasService = inject(NgbOffcanvas)

  openSidebar(content: TemplateRef<any>) {
    this.offcanvasService.open(content, {
      position: 'start',
      backdrop: true,
    })
  }

  file: any = {
    progress: 70,
    variant: 'info',
  }
  user!: User

  messageAlert: string = ''
  typeAlert: string = ''
  icon: string = ''
  showAlert: boolean = true

  @ViewChild('childOutlet') outlet!: RouterOutlet
  folderName: string = ''
  childData: string = ''
  isCurrentRoute: boolean = false

  private offCanvas = inject(NgbOffcanvas)
  private modalService = inject(NgbModal)
  private fileUserService = inject(FileUserService)
  private router = inject(Router)

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user') || '{}')
    this.getTotalSize()
    this.checkIfMyFilesActiveOnNavigation()
  }

  close() {
    this.offCanvas.dismiss()
  }

  private checkIfMyFilesActiveOnNavigation(): void {
    this.isMyFilesActive()
    this.router.events
      .pipe(filter((event) => event instanceof NavigationEnd))
      .subscribe(() => this.isMyFilesActive())
  }

  isMyFilesActive(): boolean {
    if (this.router.url === '/apps/file-manager/my-files') {
      this.isCurrentRoute = true
    } else {
      this.isCurrentRoute = false
    }
    return this.isCurrentRoute
  }

  getTotalSize() {
    this.fileUserService.getTotalSize(this.user.id!).subscribe({
      next: (data) => {
        this.file.progress = this._getUsagePercentage(data.totalSize)
      },
      error: (error) => {
        console.log(error)
      },
    })
  }

  _getUsagePercentage(size: number): number {
    return getUsagePercentage(size, 0.01) // par defaut 10 Go
  }

  async onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement
    if (input.files) {
      const childComponent = this.outlet.component
      if (childComponent && 'initialFolder' in childComponent) {
        this.childData = (childComponent as any).initialFolder
      } else {
        this.childData = 'No data.'
      }
      const path = this.childData + '/' + this.folderName
      const files = Array.from(input.files)
      files.forEach((file) => {
        this.uploadFileUser(file, path, this.user.id!)
      })
    }
  }

  uploadFileUser(file: any, path: string, userId: number) {
    const formData = new FormData()
    formData.append('file', file as File) // the file name
    formData.append('path', removeFirstSegment(path))
    formData.append('userId', userId.toString())

    this.fileUserService.uploadFile(formData).subscribe({
      next: (data) => {
        if (data) {
          this.fileUserService.callChildFunction({ path: this.childData })
          this.successAlert(data.message)
        }
      },
      error: (error) => {
        this.dangerAlert(error)
        // formData = null
      },
    })
  }

  openModal(content: TemplateRef<HTMLElement>, options: NgbModalOptions) {
    this.modalService.open(content, options)
  }

  createFolder(): void {
    const childComponent = this.outlet.component
    if (childComponent && 'initialFolder' in childComponent) {
      this.childData = (childComponent as any).initialFolder
    } else {
      this.childData = 'Child not loaded or no data.'
    }

    const formData = new FormData()
    const path = this.childData + '/' + this.folderName
    formData.append('path', removeFirstSegment(path))
    if (this.user.id !== undefined) {
      formData.append('userId', this.user.id.toString())
    }

    this.fileUserService.createFolder(formData).subscribe({
      next: (data) => {
        this.modalService.dismissAll()
        this.successAlert(data.message)
        this.fileUserService.callChildFunction({ path: this.childData })
        this.folderName = ''
      },
      error: (error) => {
        this.dangerAlert(error)
        this.modalService.dismissAll()
        this.folderName = ''
      },
    })
  }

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

  showChildData(): void {
    const childComponent = this.outlet.component

    if (childComponent && 'initialFolder' in childComponent) {
      this.childData = (childComponent as any).initialFolder
    } else {
      this.childData = 'Child not loaded or no data.'
    }
  }

  triggerChildMethod(path: string): void {
    this.fileUserService.callChildFunction(path)
  }
}
