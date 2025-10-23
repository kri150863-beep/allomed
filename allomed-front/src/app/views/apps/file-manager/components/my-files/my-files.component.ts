import { Component, inject, TemplateRef } from '@angular/core'
import {
  NgbAlertModule,
  NgbDropdownModule,
  NgbModal,
  NgbModalOptions,
  NgbPaginationModule,
  NgbTooltipModule,
} from '@ng-bootstrap/ng-bootstrap'
import { DatePipe, NgClass, NgFor, NgIf } from '@angular/common'
import { User } from '@core/interfaces/User'
import { FileUserService } from '@core/services/file-user.service'
import {
  getFileIconeByType,
  humanReadableSize,
  splitPathWithNames,
} from '@core/helper/fileHelper'
import Swal from 'sweetalert2'
import { FormsModule } from '@angular/forms'
import { SearchByNamePipe } from '@core/pipe/search-by-name.pipe'
import { SortByIdPipe } from '@core/pipe/sort-by-id.pipe'
import { UploadImageService } from '@core/services/upload-image.service'
import { pagination } from '@common/constants'

@Component({
  selector: 'app-my-files',
  imports: [
    DatePipe,
    NgbPaginationModule,
    NgbDropdownModule,
    NgbTooltipModule,
    NgIf,
    NgFor,
    NgClass,
    NgbAlertModule,
    FormsModule,
    SearchByNamePipe,
    SortByIdPipe,
  ],
  templateUrl: './my-files.component.html',
  styleUrl: './my-files.component.scss',
})
export class MyFilesComponent {
  userId!: number
  user!: User
  files!: any
  lengthF: number = 0
  initialFolder: string = 'allomed'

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
    this.getFiles(this.user.id!, this.initialFolder)

    this.fileUserService.callChildFunction$.subscribe((param) => {
      this.openFolder(param)
    })
  }

  currentPath: string = ''
  getFiles(userId: number, path: string, page: number = this.page - 1) {

    this.currentPath = path
    this.getProfilePicture(this.user.fileProfile!)
    this.fileUserService
      .getFiles(userId, path, page, this.pageSize)
      .subscribe({
        next: (data) => {
          this.files = data.children
          this.lengthF = this.files.length

          // Save pagination metadata
          this.page = data.number + 1 // Convert back to 1-based for UI
          this.pageSize = data.pageSize
          this.collectionSize = data.totalChildren
          this.totalPages = data.totalPages
        },
        error: (error) => {
          console.log(error)
        },
      })
  }

  doNextPage() {
    this.getFiles(this.user.id!, this.currentPath)
  }

  paths: string[] = []
  openFolder(folder: any) {
    this.initialFolder = folder.path
    this.getFiles(this.user.id!, this.initialFolder, 0)
    this.paths = this.getPath(this.initialFolder)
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

  getPath(path: string): any[] {
    return splitPathWithNames(path)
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
        this.getFiles(this.user.id!, this.initialFolder)
        this.successAlert('File deleted successfully')
      },
      error: (error) => {
        this.dangerAlert(error)
      },
    })
  }

  deleFolder(path: string) {
    Swal.fire({
      title: 'Are you sure?',
      text: "You won't be able to revert this!",
      icon: 'warning',
      showCancelButton: true,
      customClass: {
        confirmButton: 'btn btn-primary me-2 mt-2',
        cancelButton: 'btn btn-danger mt-2',
      },
      confirmButtonText: 'Yes, delete it!',
      buttonsStyling: false,
      showCloseButton: true,
    }).then((result) => {
      if (result.isConfirmed) {
        this.fileUserService.deleteFolder(this.user.id!, path).subscribe({
          next: (data) => {
            this.getFiles(this.user.id!, this.initialFolder)
            Swal.fire({
              title: 'Deleted!',
              text: 'Your file has been deleted.',
              icon: 'success',
              customClass: {
                confirmButton: 'btn btn-primary mt-2',
              },
              buttonsStyling: false,
            })
          },
          error: (error) => {
            console.log(error)
          },
        })
      }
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
    const formData = new FormData()
    formData.append('path', path)
    formData.append('newName', this.filenameRename)
    if (this.user.id !== undefined) {
      formData.append('userId', this.user.id.toString())
    }

    this.fileUserService.renameFile(formData).subscribe({
      next: (data) => {
        this.successAlert('File renamed successfully')
        this.getFiles(this.user.id!, this.initialFolder)
        this.modalService.dismissAll()
      },
      error: (error) => {
        this.dangerAlert(error)
        this.modalService.dismissAll()
      },
    })
  }

  renameFolder(path: string) {
    const formData = new FormData()
    formData.append('path', path)
    formData.append('newName', this.filenameRename)
    if (this.user.id !== undefined) {
      formData.append('userId', this.user.id.toString())
    }

    this.fileUserService.renameFolder(formData).subscribe({
      next: (data) => {
        this.successAlert('Folder renamed successfully')
        this.getFiles(this.user.id!, this.initialFolder)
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
        this.getFiles(this.user.id!, this.initialFolder)
      },
      error: (error) => {
        this.dangerAlert(error)
      },
    })
  }
}
