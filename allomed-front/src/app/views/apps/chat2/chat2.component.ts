import { CommonModule, NgFor, NgIf } from '@angular/common'
import { Component, inject } from '@angular/core'
import { FormBuilder, FormsModule, ReactiveFormsModule } from '@angular/forms'
import { ChatMessage } from '@core/interfaces/ChatMessage'
import { User } from '@core/interfaces/User'
import { Chat2Service } from '@core/services/chat2.service'

@Component({
  selector: 'app-chat2',
  imports: [ReactiveFormsModule, CommonModule, FormsModule, NgFor, NgIf],
  templateUrl: './chat2.component.html',
  styleUrl: './chat2.component.scss',
})
export class Chat2Component {

  user!: User
  title = 'frontend'
  username: string = '' // Stores the username entered by the user
  message: string = '' // Stores the message being typed by the user
  messages: any[] = [] // Stores all the chat messages
  isConnected = false // Tracks whether the user is connected to the WebSocket
  connectingMessage = 'Connecting...' // Message to show while connecting

  private websocketService = inject(Chat2Service)

  ngOnInit(): void {

    this.user = JSON.parse(localStorage.getItem('user') || '{}')
    this.username = this.user.username! // Set the username from the user object

    // Subscribe to messages observable to receive messages from the WebSocket service
    this.websocketService.messages$.subscribe((message) => {
      if (message) {
        this.messages.push(message)
      }
    })

    // Subscribe to connection status observable to monitor connection status
    this.websocketService.userStatus$.subscribe((connected) => {
      this.isConnected = connected // Update the connection status
      if (connected) {
        this.connectingMessage = '' // Clear the connecting message once connected
        console.log('WebSocket connection established')
      }
    })

    this.connect()
  }

  connect() {
    console.log(
      'Attempting to connect to WebSocket at http://localhost:8080/ws with username:',
      this.username
    )
    this.websocketService.connect(this.username) // Call the WebSocket service to connect
  }

  sendMessage() {
    if (this.message) {
      this.websocketService.sendMessage(this.username, this.message) // Send the message via WebSocket service
      this.message = '' // Clear the message input after sending
    }
  }

  getAvatarColor(sender: string): string {
    // Array of colors to choose from
    const colors = [
      '#2196F3',
      '#32c787',
      '#00BCD4',
      '#ff5652',
      '#ffc107',
      '#ff85af',
      '#FF9800',
      '#39bbb0',
    ]
    let hash = 0
    for (let i = 0; i < sender.length; i++) {
      // Generate a hash from the sender's name
      hash = 31 * hash + sender.charCodeAt(i) // Create a hash based on the username
    }
    // Return a color from the array based on the hash value
    return colors[Math.abs(hash % colors.length)]
  }
}
