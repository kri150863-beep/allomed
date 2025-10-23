export type MenuItemType = {
  key: string
  label: string
  isTitle?: boolean
  icon?: string
  url?: string
  badge?: {
    variant: string
    text: string
  }
  parentKey?: string
  isDisabled?: boolean
  collapsed?: boolean
  children?: MenuItemType[]
}

export type SubMenus = {
  item: MenuItemType
  linkClassName?: string
  subMenuClassName?: string
  activeMenuItems?: Array<string>
  toggleMenu?: (item: MenuItemType, status: boolean) => void
  className?: string
}

export const MENU_ITEMS: MenuItemType[] = [
  {
    key: 'clinic',
    label: 'Clinic',
    icon: 'ti-building-hospital',
    url: '/dashboards/clinic',
  },
  {
    key: 'search',
    label: 'Search',
    icon: 'ti-search',
    url: '/apps/search',
  },
  {
    key: 'search2',
    label: 'Search',
    icon: 'ti-search',
    collapsed: true,
    children: [
      {
        key: 'global-search',
        label: 'Global Search',
        url: '/apps/search',
        parentKey: 'search2',
      },
      {
        key: 'laboratory',
        label: 'Laboratory',
        url: '/apps/laboratory',
        parentKey: 'search2',
      },
      {
        key: 'pharmacy',
        label: 'Pharmacy',
        url: '/apps/pharmacy',
        parentKey: 'search2',
      },
    ],
  },
  {
    key: 'chat',
    label: 'Chat',
    icon: 'ti-message',
    url: '/apps/chat',
  },
  {
    key: 'appointments',
    label: 'Appointments',
    icon: 'ti-calendar',
    collapsed: true,
    children: [
      {
        key: 'appointment',
        label: 'Appointment',
        url: '/hospital/appointments',
        parentKey: 'appointments',
      },
      {
        key: 'calendar',
        label: 'Calendar',
        url: '/apps/calendar',
        parentKey: 'appointments',
      },
    ],
  },
  {
    key: 'file-manager',
    label: 'File Manager',
    icon: 'ti-folder',
    url: '/apps/file-manager/my-files',
  },
  {
    key: 'invoice',
    label: 'Invoice',
    icon: 'ti-file-invoice',
    collapsed: true,
    children: [
      {
        key: 'invoices',
        label: 'Invoice',
        url: '/invoice/invoices',
        parentKey: 'invoice',
      },
      {
        key: 'view-invoice',
        label: 'View Invoice',
        url: '/invoice/view',
        parentKey: 'invoice',
      },
      {
        key: 'create-invoice',
        label: 'Create Invoice',
        url: '/invoice/create',
        parentKey: 'invoice',
      },
    ],
  },
  {
    key: 'account',
    label: 'Account',
    icon: 'ti-user-hexagon',
    collapsed: true,
    children: [
      {
        key: 'account-doc',
        label: 'Account',
        url: '/hospital/doctors-details',
        parentKey: 'account',
      },
      {
        key: 'business',
        label: 'Business Location',
        url: '/hospital/doctors-business',
        parentKey: 'account',
      },
      {
        key: 'secretary',
        label: 'Manage Secretary',
        parentKey: 'account',
        collapsed: true,
        children: [
          {
            key: 'secretaries',
            label: 'All Secretaries',
            url: '/hospital/all-secretaries',
            parentKey: 'secretary',
          },
          {
            key: 'linked-secretaries',
            label: 'Linked Secretaries',
            url: '/hospital/linked-secretaries',
            parentKey: 'secretary',
          },
        ],
      },
    ],
  },
  {
    key: 'manage-doctors',
    label: 'Manage Doctors',
    icon: 'ti-users',
    collapsed: true,
    children: [
      {
        key: 'linked-doctors',
        label: 'Linked Doctors',
        url: '/hospital/linked-doctors',
        parentKey: 'manage-doctors',
      },
    ],
  },
  {
    key: 'users',
    label: 'Users',
    icon: 'ti-users',
    collapsed: true,
    children: [
      {
        key: 'all-users',
        label: 'User List',
        url: '/users/all',
        parentKey: 'users',
      },
      {
        key: 'type-users',
        label: 'Type Users',
        parentKey: 'users',
        collapsed: true,
        children: [
          {
            key: 'doctors',
            label: 'Doctors',
            url: '/users/doctors',
            parentKey: 'type-users',
          },
          {
            key: 'secretaries',
            label: 'Secretaries',
            url: '/users/secretaries',
            parentKey: 'type-users',
          },
          {
            key: 'patients',
            label: 'Patients',
            url: '/users/patients',
            parentKey: 'type-users',
          },
        ],
      },
    ],
  },
]

export const HORIZONTAL_MENU_ITEM: MenuItemType[] = [
  {
    key: 'clinic',
    label: 'Clinic',
    url: '/dashboards/clinic',
    icon: 'ti-building-hospital',
  },
  {
    key: 'search',
    label: 'Search',
    url: '/apps/search',
    icon: 'ti-search',
  },
  {
    key: 'search2',
    label: 'Search',
    icon: 'ti-search',
    children: [
      {
        key: 'global-search',
        label: 'Global Search',
        url: '/apps/search',
        parentKey: 'search2',
      },
      {
        key: 'laboratory',
        label: 'Laboratory',
        url: '/apps/laboratory',
        parentKey: 'search2',
      },
      {
        key: 'pharmacy',
        label: 'Pharmacy',
        url: '/apps/pharmacy',
        parentKey: 'search2',
      },
    ],
  },
  {
    key: 'chat',
    label: 'Chat',
    icon: 'ti-message',
    url: '/apps/chat',
  },
  {
    key: 'appointments',
    label: 'Appointments',
    icon: 'ti-calendar',
    children: [
      {
        key: 'appointment',
        label: 'Appointment',
        url: '/hospital/appointments',
        parentKey: 'appointments',
      },
      {
        key: 'calendar',
        label: 'Calendar',
        url: '/apps/calendar',
        parentKey: 'appointments',
      },
    ],
  },
  {
    key: 'file-manager',
    label: 'Files',
    icon: 'ti-folder',
    url: '/apps/file-manager/my-files',
  },
  {
    key: 'invoice',
    label: 'Invoice',
    icon: 'ti ti-file-invoice',
    children: [
      {
        key: 'invoices',
        label: 'Invoice',
        url: '/invoice/invoices',
        parentKey: 'invoice',
      },
      {
        key: 'view-invoice',
        label: 'View Invoice',
        url: '/invoice/view',
        parentKey: 'invoice',
      },
      {
        key: 'create-invoice',
        label: 'Create Invoice',
        url: '/invoice/create',
        parentKey: 'invoice',
      },
    ],
  },
  {
    key: 'account',
    label: 'Account',
    icon: 'ti-user-hexagon',
    children: [
      {
        key: 'account-doc',
        label: 'Account',
        url: '/hospital/doctors-details',
        parentKey: 'account',
      },
      {
        key: 'business',
        label: 'Business Location',
        url: '/hospital/doctors-business',
        parentKey: 'account',
      },
      {
        key: 'secretary',
        label: 'Secretary',
        parentKey: 'account',
        collapsed: true,
        children: [
          {
            key: 'secretaries',
            label: 'All Secretaries',
            url: '/hospital/all-secretaries',
            parentKey: 'secretary',
          },
          {
            key: 'linked-secretaries',
            label: 'Linked Secretaries',
            url: '/hospital/linked-secretaries',
            parentKey: 'secretary',
          },
        ],
      },
    ],
  },
  {
    key: 'manage-doctors',
    label: 'Manage Doctors',
    icon: 'ti-users',
    children: [
      {
        key: 'linked-doctors',
        label: 'Linked Doctors',
        url: '/hospital/linked-doctors',
        parentKey: 'manage-doctors',
      },
    ],
  },
  {
    key: 'users',
    label: 'Users',
    icon: 'ti-users',
    children: [
      {
        key: 'all-users',
        label: 'User List',
        url: '/users/all',
        parentKey: 'users',
      },
      {
        key: 'type-users',
        label: 'Type Users',
        parentKey: 'users',
        collapsed: true,
        children: [
          {
            key: 'doctors',
            label: 'Doctors',
            url: '/users/doctors',
            parentKey: 'type-users',
          },
          {
            key: 'secretaries',
            label: 'Secretaries',
            url: '/users/secretaries',
            parentKey: 'type-users',
          },
          {
            key: 'patients',
            label: 'Patients',
            url: '/users/patients',
            parentKey: 'type-users',
          },
        ],
      },
    ],
  },
]
