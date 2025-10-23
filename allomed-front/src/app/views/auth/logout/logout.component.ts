import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { credits, currentYear } from '@common/constants';
import { User } from '@core/interfaces/User';

@Component({
  selector: 'logout',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './logout.component.html',
  styles: ``
})
export class LogoutComponent implements OnInit {
  currentYear = currentYear
  credits = credits

  user!: User

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user') || '{}');
  }
}
