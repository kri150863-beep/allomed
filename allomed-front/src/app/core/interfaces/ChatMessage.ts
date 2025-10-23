export interface ChatMessage {
  id?: number;
  content: string;
  sender: string;
  type: 'CHAT' | 'JOIN' | 'LEAVE';
  timestamp?: Date;
}
