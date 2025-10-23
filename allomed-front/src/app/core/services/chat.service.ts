import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { Client } from '@stomp/stompjs';
import { ChatMessageType } from '../../views/apps/chat/data';
import { baseUrl } from '@common/constants';
import { HttpClient } from '@angular/common/http';
import SockJS from 'sockjs-client';

@Injectable({
  providedIn: 'root'
})
export class ChatService {

  private stompClient: Client;

  private messagesSubject = new BehaviorSubject<ChatMessageType[]>([]);
  public messages$ = this.messagesSubject.asObservable();

  private userStatusSubject = new BehaviorSubject<{[key: string]: boolean}>({});
  public userStatus$ = this.userStatusSubject.asObservable();
  private currentUserId: string | undefined;

  constructor(private http: HttpClient) {
    this.stompClient = new Client({
      // Make sure this matches your backend WebSocket endpoint
      webSocketFactory: () => new SockJS(`${baseUrl}ws`),
      debug: (str) => {
        console.log('STOMP: ' + str);
      },
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000
    });
  }

  connect(userId: string): void {
    this.currentUserId = userId;

    this.stompClient.onConnect = (frame) => {
      console.log('Connected: ' + frame);

      // Subscribe to private messages
      this.stompClient.subscribe(`/user/${userId}/queue/messages`, (message) => {
        if (message.body) {
          const chatMessage = JSON.parse(message.body);
          const currentMessages = this.messagesSubject.getValue();
          this.messagesSubject.next([...currentMessages, chatMessage]);
        }
      });

      // Subscribe to user status updates
      this.stompClient.subscribe('/topic/status', (statusMsg) => {
        if (statusMsg.body) {
          const status = JSON.parse(statusMsg.body);
          const currentStatus = this.userStatusSubject.getValue();
          this.userStatusSubject.next({
            ...currentStatus,
            [status.fromId]: status.status === 'ONLINE'
          });
        }
      });

      // Announce user is online
      this.sendUserStatus('ONLINE');
    };

    // Add error handling
    this.stompClient.onStompError = (frame) => {
      console.error('STOMP error:', frame);
    };

    this.stompClient.onWebSocketError = (event) => {
      console.error('WebSocket error:', event);
    };

    this.stompClient.activate();
  }

  disconnect(): void {
    if (this.stompClient) {
      this.sendUserStatus('OFFLINE');
      this.stompClient.deactivate();
    }
  }

  sendMessage(message: ChatMessageType): void {
    this.stompClient.publish({
      destination: '/app/chat.sendMessage',
      body: JSON.stringify(message)
    });

    // Add to local messages immediately for sender's UI
    const currentMessages = this.messagesSubject.getValue();
    this.messagesSubject.next([...currentMessages, message]);
  }

  private sendUserStatus(status: string): void {
    this.stompClient.publish({
      destination: '/app/chat.userStatus',
      body: JSON.stringify({
        fromId: this.currentUserId,
        status: status
      })
    });
  }

  // Add methods to fetch chat history from REST API
  getChatHistory(fromId: string, toId: string): Observable<ChatMessageType[]> {
    return this.http.get<ChatMessageType[]>(`${baseUrl}chat/history/${fromId}/${toId}`);
  }

  markAsRead(messageId: string): Observable<any> {
    return this.http.post(`${baseUrl}chat/markAsRead/${messageId}`, {});
  }
}
