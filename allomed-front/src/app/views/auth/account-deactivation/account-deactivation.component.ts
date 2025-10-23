import { Component, OnInit } from "@angular/core";
import { RouterLink } from '@angular/router';
import { credits, currentYear } from '@common/constants';
import { User } from '@core/interfaces/User';

@Component({
  selector: 'account-deactivation',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './account-deactivation.component.html',
  styles: ``
})
export class AccountDeactivationComponent implements OnInit {
  currentYear = currentYear
  credits = credits

  user!:User

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user') || '{}');
  }

}
