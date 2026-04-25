import { Injectable, inject } from '@angular/core';
import { Client, IMessage } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { environment } from '../../../environments/environment';

interface ReportsRealtimeHandlers {
  onConnected?: () => void;
  onDisconnected?: () => void;
  onDashboard?: (payload: any) => void;
  onByWorkflow?: (payload: any[]) => void;
}

@Injectable({ providedIn: 'root' })
export class ReportsRealtimeService {
  private client: Client | null = null;
  private handlers: ReportsRealtimeHandlers = {};
  private connected = false;

  connect(handlers: ReportsRealtimeHandlers) {
    const token = localStorage.getItem('accessToken');
    if (!token) return;

    this.disconnect();
    this.handlers = handlers;

    this.client = new Client({
      webSocketFactory: () => new SockJS(environment.wsUrl),
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 5000,
      onConnect: () => {
        this.connected = true;
        this.handlers.onConnected?.();
        if (!this.client) return;
        this.client.subscribe('/topic/reports/dashboard', message => this.handleDashboard(message));
        this.client.subscribe('/topic/reports/by-workflow', message => this.handleByWorkflow(message));
      },
      onWebSocketClose: () => {
        this.connected = false;
        this.handlers.onDisconnected?.();
      },
      onStompError: () => {
        this.connected = false;
        this.handlers.onDisconnected?.();
      }
    });

    this.client.activate();
  }

  disconnect() {
    this.client?.deactivate();
    this.client = null;
    this.connected = false;
    this.handlers = {};
  }

  isConnected(): boolean {
    return this.connected && !!this.client?.connected;
  }

  private handleDashboard(message: IMessage) {
    this.handlers.onDashboard?.(JSON.parse(message.body));
  }

  private handleByWorkflow(message: IMessage) {
    this.handlers.onByWorkflow?.(JSON.parse(message.body));
  }
}
