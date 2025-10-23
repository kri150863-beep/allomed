import type { MenuItemType } from '@common/menu-meta'
import { APPOINTMENT_TYPE, WEEK_DAYS } from '@core/enums/availabilityEnums'


export const findAllParent = (menuItems: MenuItemType[], menuItem: any): any => {
  let parents = []
  const parent = findMenuItem(menuItems, menuItem['parentKey'])

  if (parent) {
    parents.push(parent['key'])
    if (parent['parentKey'])
      parents = [...parents, ...findAllParent(menuItems, parent)]
  }
  return parents
}

export const findMenuItem = (
  menuItems: MenuItemType[],
  menuItemKey: string
): any => {
  if (menuItems && menuItemKey) {
    for (var i = 0; i < menuItems.length; i++) {
      if (menuItems[i].key === menuItemKey) {
        return menuItems[i]
      }
      var found = findMenuItem(menuItems[i].children!, menuItemKey)
      if (found) return found
    }
  }
  return null
}


type AddOrSubtractFromDate = (days: number, add?: boolean, startingDate?: Date) => Date

export const addOrSubtractDaysFromDate: AddOrSubtractFromDate = (days, add, startingDate = new Date()) => {
  if (add) return new Date(new Date().setDate(startingDate.getDate() + days))
  else return new Date(new Date().setDate(startingDate.getDate() - days))
}

export const addOrSubtractMinutesFromDate: AddOrSubtractFromDate = (minutes, add, startingDate = new Date()) => {
  if (add) return new Date(new Date().setMinutes(startingDate.getMinutes() + minutes))
  else return new Date(new Date().setMinutes(startingDate.getMinutes() - minutes))
}

const eventDate = new Date('Dec 17, 2024 12:00:01')

export const calculateTimeToEvent = () => {
  const currentDate = new Date()

  const timeRemaining = eventDate.getTime() - currentDate.getTime()

  const days = Math.floor(timeRemaining / (1000 * 60 * 60 * 24))
  const hours = Math.floor(
    (timeRemaining % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60)
  )
  const minutes = Math.floor((timeRemaining % (1000 * 60 * 60)) / (1000 * 60))
  const seconds = Math.floor((timeRemaining % (1000 * 60)) / 1000)

  return { days, hours, minutes, seconds }
}


export const splitArray = (array: Array<any>, chunkSize: number) => {
  const chunks = Array(Math.ceil(array.length / chunkSize))
    .fill(1)
    .map((_, index) => index * chunkSize)
    .map((begin) => array.slice(begin, begin + chunkSize));
  return chunks;
};

export function formatExperience(fromDate: string, tillDate: string): string {
  // Convert input strings to numbers
  const [fromMonth, fromYear] = fromDate.split('/').map(Number);

  // Handle 'now' case
  let till: Date;
  if (tillDate.toLowerCase() === 'now') {
      till = new Date();
  } else {
      const [tillMonth, tillYear] = tillDate.split('/').map(Number);
      till = new Date(tillYear, tillMonth - 1);
  }

  // Create Date object for 'from' date
  const from = new Date(fromYear, fromMonth - 1); // Month is 0-based

  // Define month names
  const months = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];

  // Format the start and end date
  const formattedFrom = `${months[from.getMonth()]} ${from.getFullYear()}`;
  const formattedTill = tillDate.toLowerCase() === 'now' ? 'Present' : `${months[till.getMonth()]} ${till.getFullYear()}`;

  // Calculate the difference in years and months
  let years = till.getFullYear() - from.getFullYear();
  let monthsDiff = till.getMonth() - from.getMonth();

  if (monthsDiff < 0) {
      years -= 1;
      monthsDiff += 12;
  }

  // Construct the result string based on conditions

  let duration = `${years} ${years > 1 ? 'yrs' : 'yr'}`;
  if (monthsDiff > 0) {
      duration += ` ${monthsDiff} mos`;
  }

  return `${formattedFrom} - ${formattedTill}, ${duration}`;
}

export function formatDate(input: string): string {
  if (input.length !== 6) {
    return input; // Return the input as is if it doesn't match the expected format
  }

  const month = input.slice(0, 2);
  const year = input.slice(2);

  return `${month}/${year}`;
}

export function getDayId(day: string): number {
  return WEEK_DAYS[day.toUpperCase() as keyof typeof WEEK_DAYS]
}

export function getNextDayDate(dayName: string): string {
  const daysOfWeek: { [key: string]: number } = {
    "SUNDAY": 0,
    "MONDAY": 1,
    "TUESDAY": 2,
    "WEDNESDAY": 3,
    "THURSDAY": 4,
    "FRIDAY": 5,
    "SATURDAY": 6
  };

  // Vérifier si le jour est valide
  if (!(dayName in daysOfWeek)) {
    throw new Error("Invalid day name. Use a valid day (e.g., 'Monday').");
  }

  const today = new Date();
  const todayIndex = today.getDay(); // Numéro du jour actuel (0 = Dimanche, 1 = Lundi, ...)
  const targetIndex = daysOfWeek[dayName]; // Numéro du jour demandé

  // Calcul du nombre de jours à ajouter
  let daysToAdd = targetIndex - todayIndex;
  if (daysToAdd <= 0) {
    daysToAdd += 7; // Aller à la semaine suivante si le jour est déjà passé cette semaine
  }

  // Ajouter le nombre de jours à la date actuelle
  today.setDate(today.getDate() + daysToAdd);

  // Retourner la date formatée
  return today.toLocaleDateString("en-GB", { day: "2-digit", month: "long", year: "numeric" });
}

export function parseDateTime(dateStr: string, timeStr: string): Date {
  const date = new Date(dateStr); // Convert the date string to a Date object

  if (isNaN(date.getTime())) {
      throw new Error("Invalid date format");
  }

  const [hours, minutes, seconds] = timeStr.split(":").map(Number);

  date.setHours(hours, minutes, seconds, 0); // Set the time

  return date;
}

export function _appointmentTypes(): { label: APPOINTMENT_TYPE; value: string; }[] {
    return [
      { label: APPOINTMENT_TYPE.PHYSICAL, value: 'PHYSICAL' },
      { label: APPOINTMENT_TYPE.VIRTUAL, value: 'VIRTUAL' },
      { label: APPOINTMENT_TYPE.PHYSICAL_VIRTUAL, value: 'PHYSICAL_AND_VIRTUAL' },
      { label: APPOINTMENT_TYPE.VISIT, value: 'VISIT' },
    ]
}

export function _appointmentStatus(): { label: string; value: string; }[] {
    return [
    { label: 'PENDING', value: 'PENDING' },
    { label: 'PROGRESS', value: 'PROGRESS' },
    { label: 'ACCEPTED', value: 'ACCEPTED' },
    { label: 'REJECTED', value: 'REJECTED' },
    { label: 'CANCELED', value: 'CANCELED' },
    { label: 'COMPLETED', value: 'COMPLETED' },
  ]
}

export function formatNumber(n: number): string {
  if (n < 10) {
    return '0' + n;
  } else if (n >= 1_000_000) {
    return (n / 1_000_000).toFixed(n % 1_000_000 === 0 ? 0 : 1) + 'M';
  } else if (n >= 1_000) {
    return (n / 1_000).toFixed(n % 1_000 === 0 ? 0 : 1) + 'K';
  } else {
    return n.toString();
  }
}
