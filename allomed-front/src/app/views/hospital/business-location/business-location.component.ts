import { Component, CUSTOM_ELEMENTS_SCHEMA } from '@angular/core';
import { PageTitleComponent } from '@components/page-title.component';
import { ProfileCardComponent } from '../doctors-details/components/profile-card/profile-card.component';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-business-location',
  standalone: true,
  imports: [
    PageTitleComponent, ProfileCardComponent, RouterModule
  ],
  templateUrl: './business-location.component.html',
  styleUrl: './business-location.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA]
})
export class BusinessLocationComponent {

}
