import type { Route } from "@angular/router";
import { doctorNotAccessGuard } from "@core/guards/doctor-not-access.guard";
import { patientNotAccessGuard } from "@core/guards/patient-not-access.guard";
import { secretaryNotAccessGuard } from "@core/guards/secretary-not-access.guard";

export const VIEWS_ROUTES: Route[] = [
  {
    path: 'dashboards',
    loadChildren: () =>
      import('./dashboards/dashboard.route').then((mod) => mod.DASHBOARD_ROUTES),
  },
  {
    path: 'apps',
    loadChildren: () =>
      import('./apps/apps.route').then((mod) => mod.APPS_ROUTES),
  },
  {
    path: 'hospital',
    loadChildren: () =>
      import('./hospital/hospital.route').then((mod) => mod.HOSPITAL_ROUTES),
  },
  {
    path: 'ecommerce',
    loadChildren: () =>
      import('./ecommerce/ecommerce.route').then((mod) => mod.ECOMMERCE_ROUTES),
  },
  {
    path: 'invoice',
    loadChildren: () =>
      import('./invoice/invoice.route').then((mod) => mod.INVOICE_ROUTES),
    canActivate: [patientNotAccessGuard],
  },
  {
    path: 'users',
    loadChildren: () =>
      import('./users/user.route').then((mod) => mod.USER_ROUTES),
    canActivate: [patientNotAccessGuard, secretaryNotAccessGuard, doctorNotAccessGuard],
  },
  {
    path: 'icons',
    loadChildren: () =>
      import('./icons/icons.route').then((mod) => mod.ICONS_ROUTES),
  },

]
