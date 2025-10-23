import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { credits, currentYear } from '@common/constants';
import { ThirdPartyLoginComponent } from "../../../components/third-party-login.components";
import { User } from '@core/interfaces/User';

@Component({
  selector: 'lock-screen',
  standalone: true,
  imports: [RouterLink, ThirdPartyLoginComponent],
  templateUrl: './lock-screen.component.html',
  styles: ``
})
export class LockScreenComponent implements OnInit {
  currentYear = currentYear
  credits = credits

  user!:User

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user') || '{}');
  }
}
