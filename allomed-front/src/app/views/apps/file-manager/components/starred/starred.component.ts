import { DatePipe, NgFor, NgIf } from '@angular/common'
import { Component, inject, TemplateRef } from '@angular/core'
import { FormsModule } from '@angular/forms'
import { pagination } from '@common/constants'
import {
  getFileIconeByType,
  humanReadableSize,
  splitPathWithNames,
} from '@core/helper/fileHelper'
import { User } from '@core/interfaces/User'
import { SearchByNamePipe } from '@core/pipe/search-by-name.pipe'
import { SortByIdPipe } from '@core/pipe/sort-by-id.pipe'
import { FileUserService } from '@core/services/file-user.service'
import { UploadImageService } from '@core/services/upload-image.service'
import {
  NgbAlertModule,
  NgbDropdownModule,
  NgbModal,
  NgbModalOptions,
  NgbPaginationModule,
  NgbTooltipModule,
} from '@ng-bootstrap/ng-bootstrap'

@Component({
  selector: 'app-starred',
  imports: [
    DatePipe,
    NgbDropdownModule,
    NgbTooltipModule,
    NgbPaginationModule,
    NgIf,
    NgFor,
    NgbAlertModule,
    FormsModule,
    SearchByNamePipe,
    SortByIdPipe,
  ],
  templateUrl: './starred.component.html',
  styleUrl: './starred.component.scss',
})
export class StarredComponent {
  userId!: number
  user!: User
  files!: any

  messageAlert: string = ''
  typeAlert: string = ''
  icon: string = ''
  showAlert: boolean = true

  filenameRename: string = ''
  searchText: string = ''

  page = pagination.page
  pageSize = pagination.pageSize
  collectionSize = pagination.collectionSize
  totalPages: number = 0

  private fileUserService = inject(FileUserService)
  private modalService = inject(NgbModal)
  private uploadImageService = inject(UploadImageService)

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user') || '{}')
    this.getFiles()
  }

  getFiles() {
    this.getProfilePicture(this.user.fileProfile!)
    this.fileUserService
      .getStarredFiles(this.user.id!, this.page - 1, this.pageSize)
      .subscribe((data) => {
        this.files = data.content
        this.page = data.number + 1
        this.pageSize = data.size
        this.collectionSize = data.totalElements
        this.totalPages = data.totalPages
      })
  }

  imageUrl: string | ArrayBuffer | null = null
  fileProfiles: any[] = []
  getProfilePicture(fileProfiles: any[]) {
    this.fileProfiles = fileProfiles!
    if (this.fileProfiles.length !== 0) {
      this.fileProfiles.forEach((file: any) => {
        if (file.media === 'PROFILE_PICTURE') {
          this.getImageFromPath(file.path).then((result) => {
            this.imageUrl = result
          })
        }
      })
    }
  }

  getImageFromPath(path: string): Promise<string | ArrayBuffer | null> {
    return new Promise((resolve, reject) => {
      this.uploadImageService._getFile(path).subscribe({
        next: (data: Blob) => {
          const reader = new FileReader()
          reader.onload = () => {
            resolve(reader.result)
          }
          reader.onerror = (err) => reject(err)
          reader.readAsDataURL(data)
        },
        error: (error) => {
          reject(error)
        },
      })
    })
  }

  getFileIcone(type: string): string {
    return getFileIconeByType(type)
  }

  getSize(size: number): string {
    return humanReadableSize(size)
  }

  getPath(path: string): any[] {
    return splitPathWithNames(path)
  }

  openModal(
    content: TemplateRef<HTMLElement>,
    options: NgbModalOptions,
    rename: string
  ) {
    this.modalService.open(content, options)
    this.filenameRename = this.getBaseName(rename)
  }

  getBaseName(name: string): string {
    const dotIndex = name.lastIndexOf('.')
    return dotIndex !== -1 ? name.substring(0, dotIndex) : name
  }

  downloadFile(path: string) {
    this.fileUserService.downloadFile(path).subscribe({
      next: (data) => {
        const blob = new Blob([data], { type: data.type })
        const url = window.URL.createObjectURL(blob)
        const a = document.createElement('a')
        a.href = url
        a.download = path.split('/').pop() || 'file'
        a.click()
        window.URL.revokeObjectURL(url)
      },
      error: (error) => {
        console.log(error)
      },
    })
  }

  deleteFile(fileId: number) {
    this.fileUserService.softDeleteFile(fileId).subscribe({
      next: (data) => {
        this.getFiles()
        this.successAlert('File deleted successfully')
      },
      error: (error) => {
        this.dangerAlert(error)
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

  renameFile(path: string) {
    console.log(path)

    const formData = new FormData()
    formData.append('path', path)
    formData.append('newName', this.filenameRename)
    if (this.user.id !== undefined) {
      formData.append('userId', this.user.id.toString())
    }

    this.fileUserService.renameFile(formData).subscribe({
      next: (data) => {
        this.successAlert('File renamed successfully')
        this.getFiles()
        this.modalService.dismissAll()
      },
      error: (error) => {
        this.dangerAlert(error)
        this.modalService.dismissAll()
      },
    })
  }

  starredUnstarredFile(id: number) {
    this.fileUserService.setStarred(id).subscribe({
      next: (data) => {
        this.getFiles()
      },
      error: (error) => {
        this.dangerAlert(error)
      },
    })
  }
}
