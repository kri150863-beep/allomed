import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { ROLES_ENUM } from '@core/enums/rolesEnum';
import { AuthenticationService } from '@core/services/auth.service';

export const secretaryNotAccessGuard: CanActivateFn = (route, state) => {

  const router = inject(Router);
  const authService = inject(AuthenticationService);

  // Retrieve user role
  const userRole = authService.getRole();

  // If the user is a secretary, redirect to error-403
  if (userRole?.toUpperCase() === ROLES_ENUM.SECRETARY) {
    return router.createUrlTree(['/error-403']); // Redirect unauthorized users
  }

  return true;
};
