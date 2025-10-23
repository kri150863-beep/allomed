import { CommonModule, NgClass, NgFor, NgIf } from "@angular/common";
import { Component, CUSTOM_ELEMENTS_SCHEMA, inject, OnInit, TemplateRef } from "@angular/core";
import { FormControl, FormsModule, ReactiveFormsModule, UntypedFormBuilder, UntypedFormGroup, Validators } from "@angular/forms";
import { ActivatedRoute } from "@angular/router";
import { CheckRouteHelper } from "@core/helper/CheckRouteHelper";
import { formatExperience, formatDate } from '@core/helper/utils';
import { Experience, User } from "@core/interfaces/User";
import { ExperienceService } from "@core/services/experience.service";
import { UserService } from "@core/services/user.service";
import { NgbAlertModule, NgbDropdownModule, NgbModal, NgbModalModule, NgbModalOptions, NgbTooltipModule } from "@ng-bootstrap/ng-bootstrap";
import { NgxMaskDirective, provideNgxMask } from "ngx-mask";

@Component({
  selector: 'app-experience',
  imports: [
    NgFor, FormsModule, ReactiveFormsModule, NgClass, NgIf, NgxMaskDirective,
    CommonModule, NgbModalModule, NgbTooltipModule, NgbAlertModule,
    NgbDropdownModule
  ],
  providers: [provideNgxMask()],
  templateUrl: './experience.component.html',
  styleUrl: './experience.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA]
})
export class ExperienceComponent {

  experiences!: Experience[]
  show = false
  user!: User
  experience!: Experience

  messageAlert: string = ''
  typeAlert: string = ''
  icon: string = ''
  showAlert: boolean = false

  experienceForm!: UntypedFormGroup
  loading: boolean = false
  submitted: boolean = false

  experienceFormE!: UntypedFormGroup
  loadingE: boolean = false
  submittedE: boolean = false

  public fb = inject(UntypedFormBuilder)
  private modalService = inject(NgbModal)
  userId!: number
  private route = inject(ActivatedRoute)
  private checkRoute = inject(CheckRouteHelper)
  isRouteValid: boolean = false

  constructor(
    private experienceService: ExperienceService, private userService: UserService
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

    this.experienceForm = this.fb.group({
      title: ['', [Validators.required]],
      organisation: ['', [Validators.required]],
      fromDate: ['', [Validators.required]],
      tillDate: ['', [Validators.required]],
      remark: [''],
      // img: [''],
      isChecked: new FormControl(false)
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
    return this.experienceForm.controls
  }

  get formValuesE() {
    return this.experienceFormE.controls
  }

  all() {
    this.experienceService.all(this.user.id!).subscribe({
      next: (data) => {
        this.experiences = data
      },
      error: (error) => {
        console.log(error);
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

  onCheckboxChange(event: Event) {
    const checkbox = event.target as HTMLInputElement;
    if (checkbox.checked) {
      // If checkbox is checked, remove validation
      this.formValues['tillDate']?.setValue("");
      this.formValues['tillDate']?.clearValidators();
      this.formValues['tillDate']?.updateValueAndValidity();
    } else {
      // If checkbox is unchecked, add required validation
      this.formValues['tillDate']?.setValidators(Validators.required);
      this.formValues['tillDate']?.updateValueAndValidity();
    }
  }

  onCheckboxChangeE(event: Event) {
    const checkbox = event.target as HTMLInputElement;
    if (checkbox.checked) {
      // If checkbox is checked, remove validation
      this.formValuesE['tillDate']?.setValue("");
      this.formValuesE['tillDate']?.clearValidators();
      this.formValuesE['tillDate']?.updateValueAndValidity();
    } else {
      // If checkbox is unchecked, add required validation
      this.formValuesE['tillDate']?.setValidators(Validators.required);
      this.formValuesE['tillDate']?.updateValueAndValidity();
    }
  }

  save() {

    this.submitted = true
    if (this.experienceForm.valid) {

      this.loading = true
      this.experience = {
        title: this.formValues['title'].value,
        organisation: this.formValues['organisation'].value,
        fromDate: formatDate(this.formValues['fromDate'].value),
        tillDate: this.formValues['isChecked'].value ? 'now' : formatDate(this.formValues['tillDate'].value),
        remark: this.formValues['remark'].value,
        user: this.user
      }

      this.experienceService.add(this.experience).subscribe({
        next: (data) => {
          if (data) {

            this.loading = false
            this.submitted = false
            this.modalService.dismissAll()
            this.successAlert("Experience added successfully !")
            this.all()
            this.experienceForm.reset()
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
    this.experienceService.delete(id).subscribe({
      next: (data) => {
        if (data) {
          this.successAlert('Experience deleted successfully !')
          this.modalService.dismissAll()
          this.all()
        }
      },
      error: (error) => {
        this.dangerAert(error)
      }
    })
  }

  _formatExperience(fromDate: string, tillDate: string) {
    return formatExperience(fromDate, tillDate)
  }

  _update(experience: Experience) {
    this.experience = experience
    this.experienceFormE = this.fb.group({
      title: [this.experience.title, [Validators.required]],
      organisation: [this.experience.organisation, [Validators.required]],
      fromDate: [this.experience.fromDate, [Validators.required]],
      tillDate: [this.experience.tillDate, [Validators.required]],
      remark: [this.experience.remark],
      // img: [this.experience.img]
      isChecked: (this.experience.tillDate === 'now') ? new FormControl(true) : new FormControl(false)
    })
  }

  update(id: number) {

    this.submittedE = true
    if (this.experienceFormE.valid) {

      this.loadingE = true
      this.experience = {
        title: this.formValuesE['title'].value,
        organisation: this.formValuesE['organisation'].value,
        fromDate: formatDate(this.formValuesE['fromDate'].value),
        tillDate: this.formValuesE['isChecked'].value ? 'now' : formatDate(this.formValuesE['tillDate'].value),
        remark: this.formValuesE['remark'].value,
        // img: [this.experience.img]
        user: this.user
      }

      this.experience.id = id
      this.experienceService.edit(this.experience).subscribe({
        next: (data) => {
          if (data) {

            this.loadingE = false
            this.submittedE = false
            this.modalService.dismissAll()
            this.successAlert("experience updated successfully !")
            this.all()
            this.experienceFormE.reset()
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
