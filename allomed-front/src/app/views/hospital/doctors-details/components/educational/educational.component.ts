import { CommonModule, NgClass, NgFor, NgIf } from '@angular/common';
import { Component, CUSTOM_ELEMENTS_SCHEMA, inject, TemplateRef } from '@angular/core';
import { NgbAlertModule, NgbDropdownModule, NgbModal, NgbModalModule, NgbModalOptions, NgbTooltipModule } from '@ng-bootstrap/ng-bootstrap';
import { FormsModule, ReactiveFormsModule, UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { Educational, User } from '@core/interfaces/User';
import { EducationalService } from '@core/services/educational.service';
import { NgxMaskDirective, provideNgxMask } from 'ngx-mask';
import { ActivatedRoute } from '@angular/router';
import { UserService } from '@core/services/user.service';
import { CheckRouteHelper } from '@core/helper/CheckRouteHelper';

@Component({
  selector: 'app-educational',
  imports: [
    NgFor, FormsModule, ReactiveFormsModule, NgClass, NgIf, NgxMaskDirective,
    CommonModule, NgbModalModule, NgbTooltipModule, NgbAlertModule,
    NgbDropdownModule
  ],
  providers: [provideNgxMask()],
  templateUrl: './educational.component.html',
  styleUrl: './educational.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA]
})
export class EducationalComponent {

  show = false
  user!: User
  educational!: Educational

  messageAlert: string = ''
  typeAlert: string = ''
  icon: string = ''
  showAlert: boolean = false;

  educationalForm!: UntypedFormGroup
  loading: boolean = false
  submitted: boolean = false

  educationalFormE!: UntypedFormGroup
  loadingE: boolean = false
  submittedE: boolean = false

  public fb = inject(UntypedFormBuilder)
  private modalService = inject(NgbModal)

  educationals!: Educational[]
  userId!: number
  private route = inject(ActivatedRoute)
  private checkRoute = inject(CheckRouteHelper)
  isRouteValid: boolean = false

  constructor(
    private educationService: EducationalService, private userService: UserService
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

    this.educationalForm = this.fb.group({
      title: ['', [Validators.required]],
      awardedBy: ['', [Validators.required]],
      yearCertified: ['', [Validators.required]],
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
    return this.educationalForm.controls
  }

  get formValuesE() {
    return this.educationalFormE.controls
  }

  successAlert(msg: string = 'Educational added successfully !') {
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

  all() {
    this.educationService.all(this.user.id!).subscribe({
      next: (data) => {
        this.educationals = data
      },
      error: (error) => {
        console.log(error);
      }
    })
  }

  save() {
    this.submitted = true
    if (this.educationalForm.valid) {

      this.loading = true
      this.educational = {
        title: this.formValues['title'].value,
        awardedBy: this.formValues['awardedBy'].value,
        yearCertified: this.formValues['yearCertified'].value,
        remark: this.formValues['remark'].value,
        user: this.user
      }

      this.educationService.add(this.educational).subscribe({
        next: (data) => {
          if (data) {

            this.loading = false
            this.submitted = false
            this.modalService.dismissAll()
            this.successAlert()
            this.all()
            this.educationalForm.reset()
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

    this.educationService.delete(id).subscribe({
      next: (data) => {
        if (data) {
          this.successAlert('Educational deleted successfully !')
          this.modalService.dismissAll()
          this.all()
        }
      },
      error: (error) => {
        this.dangerAert(error)
      }
    })
  }

  _update(educational: Educational) {
    this.educational = educational
    this.educationalFormE = this.fb.group({
      title: [this.educational.title, [Validators.required]],
      awardedBy: [this.educational.awardedBy, [Validators.required]],
      yearCertified: [this.educational.yearCertified, [Validators.required]],
      remark: [this.educational.remark]
    })
  }

  update(id: number) {

    console.log(this.educational);

    this.submittedE = true
    if (this.educationalFormE.valid) {

      this.loadingE = true
      this.educational = {
        title: this.formValuesE['title'].value,
        awardedBy: this.formValuesE['awardedBy'].value,
        yearCertified: this.formValuesE['yearCertified'].value,
        remark: this.formValuesE['remark'].value,
        user: this.user
      }

      this.educational.id = id
      this.educationService.edit(this.educational).subscribe({
        next: (data) => {
          if (data) {

            this.loadingE = false
            this.submittedE = false
            this.modalService.dismissAll()
            this.successAlert("Educational updated successfully !")
            this.all()
            this.educationalFormE.reset()
          }
        },
        error: (error) => {

          this.loadingE = false
          this.submittedE = false
          this.dangerAert(error)
        }
      })
    }
  }
}
