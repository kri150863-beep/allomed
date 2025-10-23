import type { Route } from "@angular/router";
import { ChatComponent } from "./chat/chat.component";
import { CalendarComponent } from "./calendar/calendar.component";
import { EmailComponent } from "./email/email.component";
import { FileManagerComponent } from "./file-manager/file-manager.component";
import { SearchComponent } from "./search/search.component";
import { AppointmentComponent } from "./appointment/appointment.component";
import { ShareComponent } from "./file-manager/components/share/share.component";
import { StarredComponent } from "./file-manager/components/starred/starred.component";
import { RecentFilesComponent } from "./file-manager/components/recent-files/recent-files.component";
import { MyFilesComponent } from "./file-manager/components/my-files/my-files.component";
import { DeleteFileComponent } from "./file-manager/components/delete-file/delete-file.component";
import { LaboratoryComponent } from "./search/laboratory/laboratory.component";
import { PharmacyComponent } from "./search/pharmacy/pharmacy.component";
import { Chat2Component } from "./chat2/chat2.component";

export const APPS_ROUTES: Route[] = [
  {
    path: 'chat',
    // component: Chat2Component,  // Use the ChatComponent for the old version
    component: ChatComponent,  // Use the ChatComponent for the old version
    data: { title: 'Chat' }
  },
  {
    path: 'calendar',
    component: CalendarComponent,
    data: { title: 'Calendar' }
  },
  {
    path: 'email',
    component: EmailComponent,
    data: { title: 'Email' }
  },
  {
    path: 'file-manager',
    component: FileManagerComponent,
    data: { title: 'File Manager' },
    children: [
      {
        path: '',
        redirectTo: 'my-files',  // Redirect to 'recent' by default
        pathMatch: 'full'
      },
      {
        path: 'my-files',
        component: MyFilesComponent,
        data: { title: 'My Files' }
      },
      {
        path: 'share',
        component: ShareComponent,
        data: { title: 'Share' }
      },
      {
        path: 'recent',
        component: RecentFilesComponent,
        data: { title: 'Recent' }
      },
      {
        path: 'starred',
        component: StarredComponent,
        data: { title: 'Starred' }
      },
      {
        path: 'deleted',
        component: DeleteFileComponent,
        data: { title: 'Deleted' }
      }
    ]
  },
  {
    path: 'search',
    component: SearchComponent,
    data: { title: 'Search' }
  },
  {
    path: 'laboratory',
    component: LaboratoryComponent,
    data: { title: 'Laboratory' }
  },
  {
    path: 'pharmacy',
    component: PharmacyComponent,
    data: { title: 'Pharmacy' }
  },
  {
    path: 'appointments/:id',
    component: AppointmentComponent,
    data: { title: 'Search' }
  },
]
