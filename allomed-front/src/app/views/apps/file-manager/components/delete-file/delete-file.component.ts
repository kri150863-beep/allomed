import { DatePipe, NgFor, NgIf } from '@angular/common'
import { Component, inject } from '@angular/core'
import { FormsModule } from '@angular/forms'
import { pagination } from '@common/constants'
import { getFileIconeByType, humanReadableSize } from '@core/helper/fileHelper'
import { User } from '@core/interfaces/User'
import { SearchByNamePipe } from '@core/pipe/search-by-name.pipe'
import { SortByIdPipe } from '@core/pipe/sort-by-id.pipe'
import { FileUserService } from '@core/services/file-user.service'
import { UploadImageService } from '@core/services/upload-image.service'
import {
  NgbAlertModule,
  NgbDropdownModule,
  NgbModal,
  NgbPaginationModule,
  NgbTooltipModule,
} from '@ng-bootstrap/ng-bootstrap'
import Swal from 'sweetalert2'

@Component({
  selector: 'app-delete-file',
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
  templateUrl: './delete-file.component.html',
  styleUrl: './delete-file.component.scss',
})
export class DeleteFileComponent {
  userId!: number
  user!: User
  files!: any

  messageAlert: string = ''
  typeAlert: string = ''
  icon: string = ''
  showAlert: boolean = true

  searchText: string = ''
  page = pagination.page
  pageSize = pagination.pageSize
  collectionSize = pagination.collectionSize
  totalPages: number = 0

  private fileUserService = inject(FileUserService)
  private uploadImageService = inject(UploadImageService)

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user') || '{}')
    this.getFiles()
    this.getProfilePicture(this.user.fileProfile!)
  }

  getFiles(): void {

    this.fileUserService.getTrashFiles(this.user.id!, this.page - 1, this.pageSize).subscribe((data) => {
      this.files = data.content
      this.page = data.number + 1
      this.pageSize = data.size
      this.collectionSize = data.totalElements
      this.totalPages = data.totalPages
    })
  }

  getFileIcone(type: string): string {
    return getFileIconeByType(type)
  }

  getSize(size: number): string {
    return humanReadableSize(size)
  }

  deleteFile(path: string) {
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
        this.fileUserService.deleteFile(this.user.id!, path).subscribe({
          next: (data) => {
            this.getFiles()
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
            this.dangerAlert(error)
          },
        })
      }
    })
  }

  restoreFile(fileId: number) {
    this.fileUserService.restoreFile(fileId).subscribe({
      next: (data) => {
        this.getFiles()
        this.successAlert('File restored successfully')
      },
      error: (error) => {
        console.log(error)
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
            this.getFiles()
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
            this.dangerAlert(error)
          },
        })
      }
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
}
