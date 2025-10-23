import { Component, OnInit } from '@angular/core';
import { User } from '@core/interfaces/User';

@Component({
  selector: 'order-shipment',
  standalone: true,
  imports: [],
  templateUrl: './order-shipment.component.html',
  styles: ``
})
export class OrderShipmentComponent implements OnInit {

  user!: User

  ngOnInit(): void {
    this.user = JSON.parse(localStorage.getItem('user') || '{}');
  }
}
