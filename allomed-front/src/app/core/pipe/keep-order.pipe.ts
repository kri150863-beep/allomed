import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'keepOrder'
})
export class KeepOrderPipe implements PipeTransform {

  transform(value: Record<string, boolean>): { key: string; value: boolean }[] {
    const weekOrder = ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday'];

    return Object.entries(value)
      .sort((a, b) => weekOrder.indexOf(this.capitalize(a[0])) - weekOrder.indexOf(this.capitalize(b[0]))) // Sort after capitalizing
      .map(([key, value]) => ({ key: this.capitalize(key), value })); // Ensure correct formatting
  }

  // Helper function to capitalize first letter and lowercase the rest
  private capitalize(str: string): string {
    return str.charAt(0).toUpperCase() + str.slice(1).toLowerCase();
  }

}
