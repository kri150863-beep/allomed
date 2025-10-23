import { CommonModule, NgClass, NgFor, NgIf } from '@angular/common';
import { Component, CUSTOM_ELEMENTS_SCHEMA, inject, TemplateRef } from '@angular/core';
import { FormsModule, ReactiveFormsModule, UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { CheckRouteHelper } from '@core/helper/CheckRouteHelper';
import { Archivement, User } from '@core/interfaces/User';
import { ArchivementService } from '@core/services/archivement.service';
import { UserService } from '@core/services/user.service';
import { NgbAlertModule, NgbDropdownModule, NgbModal, NgbModalModule, NgbModalOptions, NgbTooltipModule } from '@ng-bootstrap/ng-bootstrap';
import { NgxMaskDirective, provideNgxMask } from 'ngx-mask';

@Component({
  selector: 'app-achivement',
  imports: [
    NgbDropdownModule, FormsModule, ReactiveFormsModule,
    CommonModule, NgbModalModule, NgbTooltipModule, NgbAlertModule,
    NgbDropdownModule, NgClass, NgIf, NgxMaskDirective,
  ],
  providers: [provideNgxMask()],
  templateUrl: './achivement.component.html',
  styleUrl: './achivement.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA]
})
export class AchivementComponent {

  show = false
  user!: User
  archivement!: Archivement

  messageAlert: string = ''
  typeAlert: string = ''
  icon: string = ''
  showAlert: boolean = false

  archivementForm!: UntypedFormGroup
  loading: boolean = false
  submitted: boolean = false

  archivementFormA!: UntypedFormGroup
  loadingA: boolean = false
  submittedA: boolean = false

  public fb = inject(UntypedFormBuilder)
  private modalService = inject(NgbModal)
  private route = inject(ActivatedRoute)
  private checkRoute = inject(CheckRouteHelper)

  archivements!: Archivement[]
  userId!: number
  isRouteValid: boolean = false

  constructor(
    private archivementService: ArchivementService,
    private userService: UserService
  ) { }

  ngOnInit(): void {

    this.route.paramMap.subscribe(params => {
      this.userId = +params.get('id')!
    })
    if (this.userId) {
      this.getUser()
    } else {
      this.user = JSON.parse(localStorage.getItem('user') || '{}')
      this.all()
    }
    this.isRouteValid = this.checkRoute.isRouteValid;

    this.archivementForm = this.fb.group({
      title: ['', [Validators.required]],
      awardedBy: ['', [Validators.required]],
      yearArchivement: ['', [Validators.required]],
      remark: ['']
    })
  }

  getUser() {
    this.userService.get(this.userId).subscribe({
      next: (data) => {
        this.user = data
        this.all()
      },
      error: (error) => {
        console.log(error)
      }
    })
  }

  openModal(content: TemplateRef<HTMLElement>, options: NgbModalOptions) {
    this.modalService.open(content, options)
  }

  get formValues() {
    return this.archivementForm.controls
  }

  all() {
    this.archivementService.all(this.user.id!).subscribe({
      next: (data) => {
        this.archivements = data
      },
      error: (error) => {
        console.log(error);
      }
    })
  }

  get formValuesA() {
    return this.archivementFormA.controls
  }

  successAlert(msg: string = '') {
    this.messageAlert = msg
    this.icon = 'solar:check-read-line-duotone'
    this.typeAlert = 'success'
    this.showAlert = true

    setTimeout(() => {
      this.showAlert = false
    }, 3000);
  }

  dangerAert(error: any) {
    this.messageAlert = error?.error?.message;
    this.typeAlert = 'danger'
    this.icon = "solar:danger-triangle-bold-duotone"
    this.showAlert = true
    setTimeout(() => {
      this.showAlert = false
    }, 3000);
  }

  save() {
    this.submitted = true
    if (this.archivementForm.valid) {

      this.loading = true
      this.archivement = {
        title: this.formValues['title'].value,
        awardedBy: this.formValues['awardedBy'].value,
        yearArchivement: this.formValues['yearArchivement'].value,
        remark: this.formValues['remark'].value,
        user: this.user
      }

      this.archivementService.add(this.archivement).subscribe({
        next: (data) => {
          if (data) {

            this.loading = false
            this.submitted = false
            this.modalService.dismissAll()
            this.successAlert("Archivement added successfully !")
            this.all()
            this.archivementForm.reset()
          }
        },
        error: (error) => {

          this.loading = false
          this.submitted = false
          this.dangerAert(error)
        }
      })
    }
  }

  delete(id: number) {

    this.archivementService.delete(id).subscribe({
      next: (data) => {
        if (data) {
          this.successAlert('Archivement deleted successfully !')
          this.modalService.dismissAll()
          this.all()
        }
      },
      error: (error) => {
        this.dangerAert(error)
      }
    })
  }

  _update(archivement: Archivement) {

    this.archivement = archivement
    this.archivementFormA = this.fb.group({
      title: [this.archivement.title, [Validators.required]],
      awardedBy: [this.archivement.awardedBy, [Validators.required]],
      yearArchivement: [this.archivement.yearArchivement, [Validators.required]],
      remark: [this.archivement.remark]
    })
  }

  update(id: number) {

    this.submittedA = true
    if (this.archivementFormA.valid) {

      this.loadingA = true
      this.archivement = {
        title: this.formValuesA['title'].value,
        awardedBy: this.formValuesA['awardedBy'].value,
        yearArchivement: this.formValuesA['yearArchivement'].value,
        remark: this.formValuesA['remark'].value,
        user: this.user
      }

      this.archivement.id = id
      this.archivementService.edit(this.archivement).subscribe({
        next: (data) => {
          if (data) {

            this.loadingA = false
            this.submittedA = false
            this.modalService.dismissAll()
            this.successAlert("archivement updated successfully !")
            this.all()
            this.archivementFormA.reset()
          }
        },
        error: (error) => {
          this.loadingA = false
          this.submittedA = false
          this.dangerAert(error)
        }
      })
    }
  }
}
