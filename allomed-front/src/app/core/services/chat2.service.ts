import { HttpClient } from '@angular/common/http'
import { inject, Injectable } from '@angular/core'
import { WSUrl } from '@common/constants'
import { ChatMessage } from '@core/interfaces/ChatMessage'
import { Client, IMessage, Message } from '@stomp/stompjs'
import { BehaviorSubject, filter, first, Observable } from 'rxjs'
import SockJS from 'sockjs-client'

@Injectable({
  providedIn: 'root',
})
export class Chat2Service {
  stompClient!: Client // STOMP client instance to handle WebSocket connection
  username!: string

  // Subject to manage the stream of incoming messages
  private messageSubject = new BehaviorSubject<any>(null)
  public messages$ = this.messageSubject.asObservable() // Observable for components to subscribe to messages

  // Subject to track the connection status (connected/disconnected)
  private userStatusSubject = new BehaviorSubject<boolean>(false)
  public userStatus$ = this.userStatusSubject.asObservable() // Observable for components to track connection status
  // Subject to track the username entered by the user
  // pour une meilleur gestion du username dans un cas de rechargement de page et besoin de re-connecter

  private http = inject(HttpClient)

  connect(username: string) {
    this.username = username // Set the username
    const socket = new SockJS(WSUrl) // Initialize the SockJS WebSocket connection to the server

    // Configure the STOMP client with connection details
    this.stompClient = new Client({
      webSocketFactory: () => socket, // Use SockJS as the WebSocket factory
      reconnectDelay: 5000, // Reconnect delay if connection is lost
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
      debug: (str) => console.log(str), // Log STOMP debug messages for troubleshooting
    })

    // On successful connection remove the section in the
    this.stompClient.onConnect = (frame) => {
      console.log('Connected: ' + frame)

      this.userStatusSubject.next(true) // Notify that the connection is successful (connected)

      // do the let sock
      // Subscribe to the '/topic/public' topic to receive public messages
      this.stompClient?.subscribe('/topic/public', (message: Message) => {
        this.messageSubject.next(JSON.parse(message.body)) // Pass the message to subscribers
      })

      // Send a "JOIN" message to notify the server that a user has joined
      this.stompClient?.publish({
        destination: '/app/chat.addUser', // Server endpoint for adding users
        body: JSON.stringify({ sender: username, type: 'JOIN' }), // Send username and join event
      })

      // Announce user is online
      this.sendUserStatus('ONLINE')
    }

    // Handle errors reported by the STOMP broker
    this.stompClient.onStompError = (frame) => {
      console.error('STOMP error:', frame)
    }

    this.stompClient.onWebSocketError = (event) => {
      console.error('WebSocket error:', event)
    }

    this.stompClient?.activate()
  }

  private sendUserStatus(status: string): void {
    this.stompClient.publish({
      destination: '/app/chat.userStatus',
      body: JSON.stringify({
        fromId: this.username,
        status: status,
      }),
    })
  }

  sendMessage(username: string, content: string) {
    if (this.stompClient && this.stompClient.connected) {
      // Create a chat message object
      const chatMessage = { sender: username, content: content, type: 'CHAT' }

      // Log the message being sent and the sender
      console.log(`Message sent by ${username}: ${content}`)

      // Publish (send) the message to the '/app/chat.sendMessage' destination
      this.stompClient.publish({
        destination: '/app/chat.sendMessage',
        body: JSON.stringify(chatMessage), // Convert the message to JSON and send
      })
    } else {
      // Log an error if the WebSocket connection is not active
      console.error('WebSocket is not connected. Unable to send message.')
    }
  }

  disconnect(): void {
    if (this.stompClient) {
      this.sendUserStatus('OFFLINE')
      this.stompClient.deactivate()
    }
  }

  // Add methods to fetch chat history from REST API
  getChatHistory(fromId: string, toId: string): Observable<any[]> {
    return this.http.get<any[]>(`${WSUrl}/history/${fromId}/${toId}`)
  }

  markAsRead(messageId: string): Observable<any> {
    return this.http.post(`${WSUrl}/markAsRead/${messageId}`, {})
  }
}
