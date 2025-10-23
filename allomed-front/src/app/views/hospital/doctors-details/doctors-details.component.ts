import { Component, CUSTOM_ELEMENTS_SCHEMA } from '@angular/core';
import { PageTitleComponent } from "../../../components/page-title.component";
import { PersonalInformationComponent } from "./components/personal-information/personal-information.component";
import { ProfileCardComponent } from "./components/profile-card/profile-card.component";
import { ExperienceComponent } from './components/experience/experience.component';
import { EducationalComponent } from './components/educational/educational.component';
import { AchivementComponent } from './components/achivement/achivement.component';

@Component({
  selector: 'doctors-details',
  standalone: true,
  imports: [
    PageTitleComponent, ProfileCardComponent, PersonalInformationComponent,
    ExperienceComponent, EducationalComponent, AchivementComponent
  ],
  templateUrl: './doctors-details.component.html',
  styles: ``,
  schemas: [CUSTOM_ELEMENTS_SCHEMA]
})
export class DoctorsDetailsComponent {

}
