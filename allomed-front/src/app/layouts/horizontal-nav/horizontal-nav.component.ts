import { CommonModule } from '@angular/common'
import { Component, inject, type OnInit } from '@angular/core'
import { NavigationEnd, RouterModule, Router } from '@angular/router'
import {
  HORIZONTAL_MENU_ITEM,
  MENU_ITEMS,
  type MenuItemType,
} from '@common/menu-meta'
import { findAllParent, findMenuItem } from '@core/helper/utils'
import { AuthenticationService } from '@core/services/auth.service'
import { NgbDropdownModule } from '@ng-bootstrap/ng-bootstrap'

@Component({
  selector: 'horizontal-nav',
  standalone: true,
  imports: [CommonModule, RouterModule, NgbDropdownModule],
  templateUrl: './horizontal-nav.component.html',
  styles: ``,
})
export class HorizontalNavComponent implements OnInit {
  menuItems: MenuItemType[] = []
  activeMenuItems: string[] = []

  authService = inject(AuthenticationService)

  constructor(router: Router) {
    router.events.forEach((event) => {
      if (event instanceof NavigationEnd) {
        this._activateMenu()
      }
    })
  }

  // les menus et les conditions !
  ngOnInit(): void {
    const role = this.authService.getRole()
    // Start with the full menu
    this.menuItems = HORIZONTAL_MENU_ITEM
    const AdminMenu = ['clinic', 'chat', 'users']
    const DoctorMenu = [
      'clinic',
      'search',
      'chat',
      'appointments',
      'file-manager',
      'account',
    ]
    const SecretaryMenu = [
      'clinic',
      'search2',
      'chat',
      'appointments',
      'file-manager',
      'invoice',
      'manage-doctors'
    ]
    const PatientMenu = [
      'clinic',
      'search',
      'chat',
      'appointments',
      'file-manager',
    ]

    // Filter items based on the role
    if (role === 'ADMIN') {
      this.menuItems = this.menuItems.filter((item) =>
        AdminMenu.includes(item.key)
      )
      this.menuLabel('admin')
    }
    if (role === 'DOCTOR') {
      this.menuItems = this.menuItems.filter((item) =>
        DoctorMenu.includes(item.key)
      )
      this.menuLabel('Doctor')
    }
    if (role === 'SECRETARY') {
      this.menuItems = this.menuItems.filter((item) =>
        SecretaryMenu.includes(item.key)
      )
      this.menuLabel('Secretary')
    }
    if (role === 'PATIENT') {
      this.menuItems = this.menuItems.filter((item) =>
        PatientMenu.includes(item.key)
      )
      this.menuLabel('Patient')
    }
  }

  menuLabel(menu: string) {
    this.menuItems.forEach((item) => {
      if (item.key === 'clinic') {
        item.label = 'Dashboard ' + menu
      }
    })
  }

  ngAfterViewInit() {
    setTimeout(() => {
      this._activateMenu()
    })
  }

  _activateMenu(): void {
    const div = document.getElementById('topnav-menu-content')
    let matchingMenuItem = null
    if (div) {
      let items: HTMLCollectionOf<HTMLAnchorElement> =
        div.getElementsByClassName(
          'nav-link-ref'
        ) as HTMLCollectionOf<HTMLAnchorElement>
      for (let i = 0; i < items.length; ++i) {
        if (window.location.pathname === items[i].pathname) {
          matchingMenuItem = items[i]
          break
        }
      }

      if (matchingMenuItem) {
        const mid = matchingMenuItem.getAttribute('data-menu-key')
        const activeMt = findMenuItem(this.menuItems, mid!)
        if (activeMt) {
          this.activeMenuItems = [
            activeMt['key']!,
            ...findAllParent(this.menuItems, activeMt),
          ]
        }
      }
    }
  }

  hasSubmenu(menu: MenuItemType): boolean {
    return menu.children ? true : false
  }
}
