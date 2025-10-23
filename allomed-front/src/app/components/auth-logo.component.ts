import { CommonModule } from "@angular/common";
import { Component } from "@angular/core";
import { RouterLink } from "@angular/router";

@Component({
  selector: 'app-auth-logo',
  standalone: true,
  imports: [RouterLink, CommonModule],
  template: `
   <a routerLink="/" class="auth-brand mb-3">
    <img width="295" height="80" src="assets/images/logo.png" alt="dark logo" class="logo-dark">
    <img src="assets/images/logo.png" alt="logo light" height="24" class="logo-light">
  </a>`,
})

export class AuthLogoComponent {

}
