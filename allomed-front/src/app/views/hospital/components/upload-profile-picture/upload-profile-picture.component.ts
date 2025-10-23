import { Component, Input } from '@angular/core'
import {
  DROPZONE_CONFIG,
  DropzoneConfigInterface,
  DropzoneModule,
} from 'ngx-dropzone-wrapper'

type UploadedFile = {
  name: string
  size: number
  type: string
  dataURL?: string
}

const DEFAULT_DROPZONE_CONFIG: DropzoneConfigInterface = {
  // Change this to your upload POST address:
  url: 'https://httpbin.org/post',
  maxFilesize: 50,
  acceptedFiles: 'image/*',
}

@Component({
  selector: 'app-upload-profile-picture',
  imports: [DropzoneModule],
  templateUrl: './upload-profile-picture.component.html',
  styleUrl: './upload-profile-picture.component.scss',
  providers: [
    {
      provide: DROPZONE_CONFIG,
      useValue: DEFAULT_DROPZONE_CONFIG,
    },
  ],
})
export class UploadProfilePictureComponent {
  showPreview: boolean = false
  uploadedFiles: UploadedFile[] = []

  dropzoneConfig: DropzoneConfigInterface = {
    url: 'https://httpbin.org/post', // Endpoint where files will be uploaded
    maxFilesize: 1, // Maximum file size allowed in MB (default: 1MB)
    acceptedFiles: 'image/*', // Allowed file types
    clickable: true, // Allows clicking anywhere in the dropzone to open the file picker
    addRemoveLinks: true, // Adds a "Remove" button next to uploaded files
    maxFiles: 1, // Allows only one file to be uploaded at a time
    autoProcessQueue: false, // Automatically uploads the file after selection (without needing a manual trigger)
    dictFileTooBig: "File is too large! Max size: 1MB"
  }


  dropzone = `<div class="dz-message needsclick">
      <i class="h1 ti ti-cloud-upload mb-4"></i>
       <h4>Drop files here or click to upload.</h4>
      <span class="text-muted fs-13">(This is just a demo dropzone. Selected files are <strong>not</strong>
                  actually uploaded.)</span>
    </div>`

  ngOnInit(): void {
    if (this.showPreview == true) {
      this.dropzoneConfig.previewsContainer = false
    }
  }
  // File Upload
  imageURL: string = ''
  onUploadSuccess(event: UploadedFile[]) {
    setTimeout(() => {
      this.uploadedFiles = [event[0]]
    }, 0)
  }

  // File Remove
  removeFile(index: number) {
    this.uploadedFiles = []
  }
}
